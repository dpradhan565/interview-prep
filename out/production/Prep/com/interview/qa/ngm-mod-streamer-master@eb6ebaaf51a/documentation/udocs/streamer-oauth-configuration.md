# Support OAuth in Streamer towards OAuth Protected Broker (with PLAIN Schema Registry connection)

# Overview
This markdown page comprises the steps for the streamer to authenticate towards OAuth protected Kafka-Broker in Confluent Cloud.

# Assumptions are follows
- A connection to external Confluent Cloud system which pre-installed.
- Assume Confluent Cloud system is using IDP such as Azure AD also externally configured.
- These components are deployed in Confluent Cloud :
  - Deploy Strimzi Operator.
  - Deploy Kafka-Broker with OAuth Authentication.
  - Deploy Schema-registry using plain connection. 

## Prerequisite for Streamer OAuth deployment
1. Obtain certificates from Confluent Cloud
2. Obtain certificates from Azure AD

Please refer below for alternative IDPs. eg. Azure AD
References: https://docs.confluent.io/cloud/current/access-management/authenticate/oauth/identity-providers.html

## Deploy Streamer with OAuth Authentication.
Before deploying the streamer, it needs a truststore with trusted certificates for the IDP (Azure AD) and Kafka Broker (Confluent Cloud).
This truststore will have the IDP (Azure AD) Certificate and also with CA certificate from Kafka cluster (Confluent Cloud).

### Create Truststore and Truststore Password File based on IDP (Azure AD).
Create the truststore, importing the IDP (Azure AD) and Kafka Broker (Confluent Cloud) certificates.
```
   export PASSWORD=<truststore_password>

# adding IDP (Azure AD) certificate into <truststore_filename>.p12  
keytool -keystore <truststore_filename>.p12 -storetype PKCS12 -alias ca \
  -storepass $PASSWORD -keypass $PASSWORD -import -file <IDP_(Azure AD)_Certificate> -noprompt

# adding Kafka broker certificate into <truststore_filename>.p12  
keytool -keystore <truststore_filename>.p12 -storetype PKCS12 -alias kafka \
  -storepass $PASSWORD -keypass $PASSWORD -import -file <Kafka_(Confluent Cloud)_Certificate> -noprompt

# create the truststore as secret  
kubectl create secret generic streamer-truststore -n cgf \
  --from-file=./<truststore_filename>.p12
  
# create truststore password file
cat > <truststore_password_filename> << EOF
<truststore_password>
EOF

kubectl create secret generic streamer-truststore-password -n cgf \
  --from-file=./<truststore_password_filename>
```
**Note** The truststore will be persisted in the kubernetes environment secret.
If you remove the deployment namespace, then you have to re-add the truststore file as secret.

### Streamer OAuth Configuration
To configure OAuth authentication for streamer, these configurations needs to be set in the streamer configs :

| Config                          | Description                                                                                                                                                                                                        | 
|---------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| securityProtocol                | The security protocol used to communicate with the Kafka brokers.                                                                                                                                                  |
| saslMechanism                   | The SASL mechanism is used for client connections when `securityProtocol` is "SASL_PLAINTEXT" or "SASL_SSL".                                                                                                       |
| sslTruststoreLocation           | The location of the mounted trust store file.                                                                                                                                                                      |
| sslTruststorePassword           | The password for the mounted trust store file. If a password is not set, trust store file configured will still be used, but integrity checking is disabled. Trust store password is not supported for PEM format. |
| sslTruststoreType               | The file format of the trust store file. The values currently supported by the default `ssl.engine.factory.class` are [JKS, PKCS12, PEM].                                                                          |
| saslOauthbearerTokenEndpointURL | The URL for the OAuth 2.0 issuer token endpoint.                                                                                                                                                                   |
| saslLoginCallbackHandlerClass   | The class to handle a login callback which create and obtain the OAuthBearer token.                                                                                                                                |
| saslJaasConfig                  | SASL configuration using Java Authentication and Authorization Service (JAAS).                                                                                                                                     |
| clientId                        | The public identifier for an application used to support the OAuth client credentials grant type. Note that this is not the Kafka client identifier.                                                               |  
| clientSecret                    | The secret, known only to an application and an authorization server, associated with the `clientID` and used to support the OAuth client credentials grant.                                                       |
| scope                           | (optional) The scope to reference in the call to the OAuth server.                                                                                                                                                 |
| extension_logicalCluster                                | (optional) Extension for logical cluster.                                                                                                                                                                          |
| extension_identityPoolId                                | (optional) Extension for identity pool.                                                                                                                                                                            |

**Example**
```
streamerConfig:
  securityProtocol: SASL_SSL
  saslMechanism: OAUTHBEARER
  sslTruststoreLocation: <truststore_mounted_path>
  sslTruststorePassword: <truststore_password_file_mounted_path>
  sslTruststoreType: PKCS12
  saslOauthbearerTokenEndpointURL: <endpoint_for_confluent_cloud_idp_url>
  saslLoginCallbackHandlerClass: org.apache.kafka.common.security.oauthbearer.secured.OAuthBearerLoginCallbackHandler
  saslJaasConfig:
    module: org.apache.kafka.common.security.oauthbearer.OAuthBearerLoginModule
    clientId: <the_client_id_configured_in_the_idp>
    clientSecret: <the_secret_generated_from_the_idp>
    scope: <requested_scope>
    extension_logicalCluster: <cluster_id>
    extension_identityPoolId: <pool_id>
```

In order for OAuthBearerLoginModule to find the required truststore certificates, additional JVM parameters needs to be added in the environment variable, as follows :
```
env:
  - name : EXTRA_JAVA_OPTS
    value : "-Djavax.net.ssl.trustStore=<truststore_mounted_path> -Djavax.net.ssl.trustStorePassword=<truststore_password>"
```
Mount the secrets created previously into the streamer pod with these settings :

```
volumeMounts:
  - name: truststore
    mountPath: <truststore_mounted_path>
    readOnly: true
  - name: trustore-password
    mountPath: <truststore_password_file_mounted_path>
    readOnly: true

# Ensure the `secretName` as created from the truststore file creation section.   
volumes:
- name: truststore
  secret:
    secretName: streamer-truststore   
- name: trustore-password
  secret:
    secretName: streamer-truststore-password 
```
Deploy the streamer with the following command :
```
helm upgrade -i andf-streamer --version=<ANDF_STREAMER_CHART_VERSION> openet-helm/odf-streamer -n cgf -f ./<streamer_config_yaml_file>
```

## Verification on OAuth Connectivity
### Observe the streamer log for OAuth connectivity messages.

```
2023-12-14 04:09:21,688 [main] INFO  o.a.k.clients.producer.KafkaProducer -  - [Producer clientId=ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-StreamThread-1-producer] Instantiated an idempotent producer.
2023-12-14 04:09:21,688 [kafka-admin-client-thread | ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] DEBUG o.a.k.c.s.a.SaslClientAuthenticator -  - [AdminClient clientId=ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] Set SASL client state to RECEIVE_APIVERSIONS_RESPONSE
2023-12-14 04:09:21,703 [kafka-admin-client-thread | ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] DEBUG o.a.k.c.s.a.SaslClientAuthenticator -  - [AdminClient clientId=ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] Set SASL client state to SEND_HANDSHAKE_REQUEST
2023-12-14 04:09:21,703 [kafka-admin-client-thread | ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] DEBUG o.a.k.c.s.a.SaslClientAuthenticator -  - [AdminClient clientId=ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] Set SASL client state to RECEIVE_HANDSHAKE_RESPONSE
2023-12-14 04:09:21,704 [kafka-admin-client-thread | ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] DEBUG o.a.k.c.s.a.SaslClientAuthenticator -  - [AdminClient clientId=ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] Set SASL client state to INITIAL
2023-12-14 04:09:21,705 [kafka-admin-client-thread | ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] DEBUG o.a.k.c.s.o.i.OAuthBearerSaslClient -  - Setting SASL/OAUTHBEARER client state to RECEIVE_SERVER_FIRST_MESSAGE
2023-12-14 04:09:21,706 [kafka-admin-client-thread | ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] DEBUG o.a.k.c.s.a.SaslClientAuthenticator -  - [AdminClient clientId=ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] Set SASL client state to INTERMEDIATE
2023-12-14 04:09:21,707 [kafka-admin-client-thread | ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] DEBUG o.a.k.c.s.o.i.OAuthBearerSaslClient -  - Successfully authenticated as 5375e278-1451-4ecf-8418-bf71fc041bf2
2023-12-14 04:09:21,707 [kafka-admin-client-thread | ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] DEBUG o.a.k.c.s.o.i.OAuthBearerSaslClient -  - Setting SASL/OAUTHBEARER client state to COMPLETE
2023-12-14 04:09:21,707 [kafka-admin-client-thread | ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] DEBUG o.a.k.c.s.a.SaslClientAuthenticator -  - [AdminClient clientId=ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] Set SASL client state to COMPLETE
2023-12-14 04:09:21,707 [kafka-admin-client-thread | ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] DEBUG o.a.k.c.s.a.SaslClientAuthenticator -  - [AdminClient clientId=ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] Finished authentication with session expiration in 21599294 ms and session re-authentication on or after 18415711 ms
2023-12-14 04:09:21,707 [kafka-admin-client-thread | ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] DEBUG o.a.kafka.common.network.Selector -  - [AdminClient clientId=ngm_streamer_APP-6bfb3f1b-c7ee-421a-8cf8-04cb266a32d6-admin] Successfully authenticated with odf-cluster-kafka-bootstrap/10.43.178.108
```

### Ensure passthrough streamer able to consume records the input topic and produce into the output topic.
Ingest records into the input topic and verify the same records produced in the output topic.
