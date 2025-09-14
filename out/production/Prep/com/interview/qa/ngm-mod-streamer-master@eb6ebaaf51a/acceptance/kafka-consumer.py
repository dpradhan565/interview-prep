from kafka import KafkaConsumer

# consume earliest available messages, don't commit offsets, for testing # StopIteration if no message after 1sec
consumer = KafkaConsumer('streams-plaintext-output'
                         , group_id='my-group'
                         , bootstrap_servers=['10.0.150.12:9092']
                         , auto_offset_reset='earliest', enable_auto_commit=False 
                         , consumer_timeout_ms=10000)
count=0
for message in consumer:
    count=count+1
    # message value and key are raw bytes -- decode if necessary!
    # e.g., for unicode: `message.value.decode('utf-8')`
    print ("%s:%d:%d: key=%s value=%s" % (message.topic, message.partition,
                                          message.offset, message.key,
                                          message.value))

print("Total records: %d" % (count))

