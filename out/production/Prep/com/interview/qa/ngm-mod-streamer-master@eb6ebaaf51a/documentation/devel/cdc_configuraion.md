# Configuring CDC with Debezium for ANDF-Streamer Application

The following section describes the process of configuring the Change Data Capture (CDC) feature for the ANDF-Streamer application using Debezium. 
The goal is to ensure that the CDC feature works correctly with both Oracle and Debezium connectors, including support for composite keys. 

This section will also describe the configuration used for the Debezium connector and the key features implemented.

## CDC Support in ANDF-Streamer

The ANDF-Streamer application uses CDC to capture the changes in the source database and update its `CqEngine` cache accordingly. When a change event is received, the application checks the key value. 
If the key value is null, a tombstone record is sent and the corresponding record is deleted from the cache. Otherwise, the record is updated in the cache.

## Configuring Debezium

The Debezium connector is configured to work with the PostgreSQL database. The configuration includes the following key features:

1. **Composite Key Support**—The `message.key.columns` configuration is used to specify the columns that form the composite key for each table. In the following example, the composite key for the `public.subscribers` table includes the `id`, `imsi`, `msisdn`, `enabler_zone`, `sub_market`, `local_market`, and `flag` columns.
   ```
   "message.key.columns": "public.subscribers:id,imsi,msisdn,enabler_zone,sub_market,local_market,flag"
   ```   
2. **Key Converter**—The `key.converter` is set to "org.apache.kafka.connect.storage.StringConverter" which converts the key to a String format. This allows for easy comparison of keys using equal String.
   ```
    "key.converter": "org.apache.kafka.connect.storage.StringConverter"
    ```    
3. **Transformations**—The `transforms` configuration is set to "unwrap" which uses the `io.debezium.transforms.ExtractNewRecordState` transformation. This transformation removes some non-useful information from the change events.
   ```
   "transforms": "unwrap",
   "transforms.unwrap.type": "io.debezium.transforms.ExtractNewRecordState"
   ```   
4. **Handling Deletes**—The `transforms.unwrap.delete.handling.mode` is set to "drop". This means that the delete events will not be propagated. Instead, the application will rely on the key value being null to send the tombstone records and delete the records from the cache.
   ```
   "transforms.unwrap.delete.handling.mode": "drop"
   ```   
5. **Additional Fields**—The `transforms.unwrap.add.fields` configuration is set to "op,ts_ms" which adds the operation type and timestamp fields to the change events.
   ```
   "transforms.unwrap.add.fields": "op,ts_ms"
   ```   

**Configuring Debezium Example**

```json
{
  "name": "debezium-connector",
  "config": {
    "connector.class": "io.debezium.connector.postgresql.PostgresConnector",
    "database.hostname": "postgres",
    "database.port": "5432",
    "database.user": "postgres",
    "snapshot.mode": "initial",
    "database.password": "postgres",
    "database.dbname": "test",
    "database.server.name": "dbserver1",
    "table.include.list": "public.subscribers,public.offers,public.offersRange",
    "plugin.name": "pgoutput",
    "key.converter": "org.apache.kafka.connect.storage.StringConverter",
    "key.converter.schema.registry.url": "http://schema-registry:8081",
    "value.converter": "io.confluent.connect.avro.AvroConverter",
    "value.converter.schema.registry.url": "http://schema-registry:8081",
    "include.schema.changes": "true",
    "transforms": "unwrap",
    "message.key.columns": "public.subscribers:id,imsi,msisdn,enabler_zone,sub_market,local_market,flag",
    "transforms.unwrap.type": "io.debezium.transforms.ExtractNewRecordState",
    "transforms.unwrap.drop.tombstones": "false",
    "transforms.unwrap.delete.handling.mode": "drop",
    "transforms.unwrap.add.fields": "op,ts_ms"
  }
}
```

**Note:** The ANDF-Streamer application has been tested with both the Oracle and Debezium connectors for CDC support, including the composite key handling. The Debezium configuration has been tailored to meet the requirements of the application, ensuring that the CDC feature works as expected.
