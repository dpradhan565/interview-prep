from kafka import KafkaProducer
from kafka.errors import KafkaError

producer = KafkaProducer(bootstrap_servers=['10.0.150.12:9092'])

def on_send_success(record_metadata):
    print(record_metadata.topic)
    print(record_metadata.partition)
    print(record_metadata.offset)

def on_send_error(excp):
    log.error('I am an errback', exc_info=excp)
    # handle exception

# produce asynchronously
for _ in range(100):
    # produce asynchronously with callbacks
    producer.send('streams-plaintext-input', b'raw_bytes').add_callback(on_send_success).add_errback(on_send_error)
    # producer.send('my-topic', b'msg')
    # produce keyed messages to enable hashed partitioning
    # producer.send('my-topic', key=b'foo', value=b'bar')

# block until all async messages are sent
producer.flush()
