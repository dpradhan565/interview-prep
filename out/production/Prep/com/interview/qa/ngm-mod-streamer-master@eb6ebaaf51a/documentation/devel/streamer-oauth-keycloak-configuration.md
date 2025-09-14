# Support OAuth in Streamer towards OAuth Protected Broker [KeyCloak as IDP] (with Plain Schema Registry connection)
## Overview
This markdown page comprises the steps for the streamer to authenticate towards OAuth protected Kafka-Broker in internal Strimzi installation with KeyCloak (as IDP).

## References
1. REQUEST-12596 - Supporting OAuth for ANDF
2. OAuth refinement recordings: Please refer ODF-7028
3. Strimzi Kafka OAuth setup: https://strimzi.io/blog/2019/10/25/kafka-authentication-using-oauth-2.0/

## Setting up internal Strimzi and KeyCloak (as IDP).

1. Setting up KeyCloak as Identity Provider (IDP)
2. Deploy Strimzi Operator.
3. Deploy Kafka-Broker with OAuth Authentication 
4. Deploy Schema-registry using plain connection. 
5. Deploy Kafka topics.
6. Deploy Streamer with OAuth Authentication.

## Setting up KeyCloak as Identity Provider (IDP)
In our example we have use Keycloak as Identity Provider(IDP). Customer can use alternative IDPs. eg. Azure AD. See full documentation here :

Keycloak will handle token validation for OAuth authentication. 
To setup Keycloak, firstly, create the required keys and certificates.
```
# Keycloak Example
# create CA key
openssl genrsa -out ca.key 2048

# create CA certificate
openssl req -x509 -new -nodes -sha256 -days 3650 -subj "/CN=example.com" \
  -key ca.key -out ca.crt

# create keycloak server private key
openssl genrsa -out keycloak.key 2048

# prepare certificate configuration 
# On your system the location of the file may be elsewhere.
# You may try:
#     /etc/pki/tls/openssl.cnf
#     /usr/local/ssl/openssl.cnf
#     
cp /etc/ssl/openssl.cnf ssl.cnf
cat >> ssl.cnf << EOF
 [ SAN ]
 basicConstraints = CA:FALSE
 keyUsage = digitalSignature, keyEncipherment
 subjectAltName = DNS:keycloak.keycloak, DNS:keycloak.example.com
EOF

# create certificate-signing request
openssl req -new -sha256 \
  -key keycloak.key \
  -subj "/CN=keycloak" \
  -reqexts SAN \
  -config ssl.cnf \
  -out keycloak.csr

# Generate the final keycloak certificate, signed by CA
openssl x509 -req -extfile ssl.cnf -extensions SAN -in keycloak.csr -CA ca.crt \
  -CAkey ca.key -CAcreateserial -out keycloak.crt -days 365 -sha256
```
Then, create the namespace and secret based on certificates and keys previously generated.

```
kubectl create ns keycloak
kubectl create secret tls tls-keys -n keycloak --cert=./keycloak.crt --key=./keycloak.key
```
Deploy Keycloak by using the following yaml file.

**keycloak.yaml**
```
apiVersion: v1
kind: Service
metadata:
  name: keycloak
  labels:
    app: keycloak
spec:
  ports:
  - name: http
    port: 8080
    targetPort: 8080
  - name: https
    port: 8443
    targetPort: 8443
  selector:
    app: keycloak
  type: LoadBalancer
---
apiVersion: apps/v1
kind: Deployment
metadata:
  name: keycloak
spec:
  replicas: 1
  selector:
    matchLabels:
      app: keycloak
  template:
    metadata:
      labels:
        app: keycloak
    spec:
      containers:
      - name: keycloak
        image: jboss/keycloak
        env:
        - name: KEYCLOAK_USER
          value: "admin"
        - name: KEYCLOAK_PASSWORD
          value: "admin"
        - name: PROXY_ADDRESS_FORWARDING
          value: "true"
        ports:
        - name: http
          containerPort: 8080
        - name: https
          containerPort: 8443
        readinessProbe:
          httpGet:
            path: /auth/realms/master
            port: 8080
        volumeMounts:
        - name: tls-keys
          mountPath: "/etc/x509/https"
          readOnly: true
      volumes:
        - name: tls-keys
          secret:
            secretName: tls-keys
```
```
kubectl apply -f keycloak.yaml -n keycloak
```
Once Keycloak is up and running, take note of the port that 8443 is open to. Also check the node IP where Keycloak is running.

```
kubectl get svc -n keycloak
kubectl get node -o wide
```
Access KeyCloak Administration Console by using the following link in browser :
```
https://<node_ip>:<port>/auth
```
Login into Keycloak Administration Console using `admin:admin`. Once logged in, create client following these steps :
1. In the left main navigation, click on `Clients` and then click the `Create` button at the right top corner
2. In the form that opens set `Client ID` to kafka-broker and click `Save`.
3. The `Settings` view will opens up : 
   1. Change `Access Type` to `Confidential`
   2. Turn `Standard Flow` Enabled to `OFF`
   3. Turn `Service Accounts` Enabled to `ON`
   4. Scroll down to `Advanced Settings`, set `Access Token Lifespan` to at least 10 minutes.
4. Save the configuration by clicking `Save`.
5. Switch to another tab called `Credentials` :
   1. Set `Client Authenticator` to `Client Id and Secret`
   2. Take note of the `Secret`.
6. Follow the same steps 1-5 to create another client.

## Deploy Strimzi Operator
Create cgf namespace 
```
kubectl create ns cgf
```
Deploy Strimzi Operator following the sequence below. Replace the version accordingly.
```
helm upgrade -i strimzi-kafka-operator-crds --version=<STRIMZI_OPERATOR_CHART_VERSION> openet-helm/strimzi-kafka-operator-crds -n cgf
helm upgrade -i strimzi-kafka-operator-rbac --version=<STRIMZI_OPERATOR_CHART_VERSION> openet-helm/strimzi-kafka-operator-rbac -n cgf
helm upgrade -i strimzi-kafka-operator --version=<STRIMZI_OPERATOR_CHART_VERSION> openet-helm/strimzi-kafka-operator -n cgf
```

## Deploy Kafka-Broker with OAuth Authentication.
Create Kafka Broker secret using the secret generated for Kafka client id from Keycloak.
```
kubectl create secret generic broker-oauth-secret -n cgf --from-literal=secret=<Keycloak_Kafka_Secret>
```
Create a truststore as secret to store the keycloak certificate created in the beginning.
```
kubectl create secret generic ca-truststore --from-file=./ca.crt -n cgf
```
Deploy Kafka-Broker using the following yaml file. Replace the kafka chart version accordingly.

**kafka.yaml**
```
cert_manager:
  enabled: true
  config:
  - name: plain
    port: 9092
    type: internal
    tls: false
  - name: tls
    port: 9093
    type: internal
    tls: true
    authentication:
      type: oauth
      clientId: kafka-broker
      clientSecret:
        key: secret
        secretName: broker-oauth-secret
      validIssuerUri: https://keycloak.keycloak:8443/auth/realms/master
      jwksEndpointUri: https://keycloak.keycloak:8443/auth/realms/master/protocol/openid-connect/certs
      userNameClaim: preferred_username
      tlsTrustedCertificates:
      - secretName: ca-truststore
        certificate: ca.crt

kafka:
  replicas: 1
  config:
    offsets.topic.replication.factor: 1
    transaction.state.log.replication.factor: 1
    transaction.state.log.min.isr: 1
        
zookeeper:
  replicas: 1
```
```
helm upgrade --install andf-kafka --version="KAFKA_ZOOKEEPER_CHART_VERSION" openet-helm/strimzi-kafka -f -n cgf kafka.yaml
```

## Deploy Schema-registry using plain connection
Deploy schema-registry following the sequence below. Replace the schema-registry chart version accordingly.

**schema_registry.yaml**
```
replicaCount: 1
```
```
helm upgrade -i andf-schema-registry --version=<SCHEMA_REGISTRY_CHART_VERSION> openet-helm/schema-registry-helm -n cgf -f ./schema_registry.yaml
```

## Deploy Kafka topics
Deploy Kafka topics by using the following command.

**andf-topics.yaml**
```
kafkatopics:
 - name: streams-input
   partitions: 1
   replicas: 1
 - name: streams-output
   partitions: 1
   replicas: 1
```
```
helm upgrade -i andf-test-topics --version=$KAFKA_TOPICS_CHART_VERSION openet-helm/strimzi-kafkatopics -n cgf -f ./andf-topics.yaml
```
## Deploy Streamer with OAuth Authentication.
Before deploying the streamer, it needs a truststore with trusted certificates for the IDP (in this example, Keycloak) and Kafka Broker. 
This truststore will have the previously created ca.crt(Keycloak) and also adding new CA certificate from Kafka cluster.

Firstly, create the certificate for Kafka cluster.
```
kubectl get secret odf-cluster-cluster-ca-cert -n cgf -o yaml | grep ca.crt | awk '{print $2}' | base64 --decode > kafka.crt
```
Create the truststore, importing Keycloak and Kafka Broker certificates.
```
   export PASSWORD=truststorepassword

# adding Keycloak IDP certificate into truststore.p12   
keytool -keystore truststore.p12 -storetype PKCS12 -alias ca \
  -storepass $PASSWORD -keypass $PASSWORD -import -file ca.crt -noprompt

# adding Kafka broker certificate into truststore.p12   
keytool -keystore truststore.p12 -storetype PKCS12 -alias kafka \
  -storepass $PASSWORD -keypass $PASSWORD -import -file kafka.crt -noprompt

# create the truststore as secret  
kubectl create secret generic streamer-truststore -n cgf \
  --from-file=./truststore.p12
  
# create truststore password file
cat > ssl_truststore_password << EOF
truststorepassword
EOF

kubectl create secret generic streamer-truststore-password -n cgf \
  --from-file=./ssl_truststore_password
```

To configure OAuth authentication for streamer, these configurations needs to be set in the streamer configs :
```
  securityProtocol: SASL_SSL
  saslMechanism: OAUTHBEARER
  sslTruststoreLocation: <truststore_path>
  sslTruststorePassword: <truststore_password_path>
  sslTruststoreType: PKCS12
  saslOauthbearerTokenEndpointURL: https://keycloak.keycloak:8443/auth/realms/master/protocol/openid-connect/token
  saslLoginCallbackHandlerClass: org.apache.kafka.common.security.oauthbearer.secured.OAuthBearerLoginCallbackHandler
  saslJaasConfig:
    module: org.apache.kafka.common.security.oauthbearer.OAuthBearerLoginModule
    clientId: <the_client_id_configured_in_the_IDP>
    clientSecret: <the_secret_generated_from_the_IDP>
```

In order for OAuthBearerLoginModule to find the required truststore certificates, additional JVM parameters needs to be added in the environment variable, as follows :
```
env:
  - name : EXTRA_JAVA_OPTS
    value : "-Djavax.net.ssl.trustStore=/oauthsecrets/truststore.p12 -Djavax.net.ssl.trustStorePassword=truststorepassword"
```
Mount the secrets created previously into the streamer pod with these settings :
```
volumeMounts:
  - name: truststore
    mountPath: "/oauthsecrets"
    readOnly: true
  - name: trustore-password
    mountPath: "/oauthsecrets/streamer"
    readOnly: true=
  
volumes:
- name: truststore
  secret:
    secretName: streamer-truststore
- name: trustore-password
  secret:
    secretName: streamer-truststore-password
```

Here is the sample of full configuration for a passthrough streamer with OAuth Authentication.

**streamer.yaml**
```
cert_manager:
  enabled: true
  certificate:
    duration: 8760h # 1 year
    renewBefore: 360h # 15d
    issuer: openet-ca
    dnsNames: []
    ipAddresses: []

replicaCount: 1
image:
  repository: artifactory.openet.com:5000/odf/odf-streamer
  pullPolicy: Always  
fullnameOverride: passthrough-streamer
streamerConfig:
  securityProtocol: SASL_SSL
  saslMechanism: OAUTHBEARER
  sslTruststoreLocation: /oauthsecrets/truststore.p12
  sslTruststorePassword: /oauthsecrets/streamer/ssl_truststore_password
  sslTruststoreType: PKCS12
  saslOauthbearerTokenEndpointURL: https://keycloak.keycloak:8443/auth/realms/master/protocol/openid-connect/token
  saslLoginCallbackHandlerClass: org.apache.kafka.common.security.oauthbearer.secured.OAuthBearerLoginCallbackHandler
  saslJaasConfig:
    module: org.apache.kafka.common.security.oauthbearer.OAuthBearerLoginModule
    clientId: streamer
    clientSecret: em2WJl73c358UsHR6jFJnuTW9BOqyiWl
  schemaRegistryUrl: http://odf-cluster-schema-registry:8081  
  inputTopics:
    - streams-input
  outputTopic: streams-output
  numStreamThreads: 1
  inputPayload: json

env:
  - name : EXTRA_JAVA_OPTS
    value : "-Djavax.net.ssl.trustStore=/oauthsecrets/truststore.p12 -Djavax.net.ssl.trustStorePassword=truststorepassword"

volumeMounts:
  - name: truststore
    mountPath: "/oauthsecrets"
    readOnly: true
  - name: trustore-password
    mountPath: "/oauthsecrets/streamer"
    readOnly: true
  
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
helm upgrade -i andf-streamer --version=<ANDF_STREAMER_CHART_VERSION> openet-helm/odf-streamer -n cgf -f ./streamer.yaml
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
