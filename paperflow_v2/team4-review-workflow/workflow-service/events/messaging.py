import pika
import json

def get_rabbitmq_connection():
    # In production, use environment variables
    connection = pika.BlockingConnection(pika.ConnectionParameters('localhost'))
    return connection

def publish_workflow_event(routing_key, event_data):
    connection = get_rabbitmq_connection()
    channel = connection.channel()
    
    channel.exchange_declare(exchange='workflow.exchange', exchange_type='topic')
    
    channel.basic_publish(
        exchange='workflow.exchange',
        routing_key=routing_key,
        body=json.dumps(event_data)
    )
    
    print(f" [x] Sent {routing_key}:{event_data}")
    connection.close()

def callback(ch, method, properties, body):
    print(f" [x] Received {method.routing_key}:{body.decode()}")
    # Implement event handling logic here

def start_consuming():
    connection = get_rabbitmq_connection()
    channel = connection.channel()
    
    channel.exchange_declare(exchange='review.exchange', exchange_type='topic')
    result = channel.queue_declare(queue='', exclusive=True)
    queue_name = result.method.queue
    
    channel.queue_bind(exchange='review.exchange', queue=queue_name, routing_key='review.submitted')
    
    channel.basic_consume(queue=queue_name, on_message_callback=callback, auto_ack=True)
    
    print(' [*] Waiting for messages. To exit press CTRL+C')
    channel.start_consuming()
