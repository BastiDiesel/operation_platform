
import sys
import signal
import time
import json
import logging
import pika
from config import Config
from message_handler import MessageHandler

# Configure logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s',
    handlers=[
        logging.StreamHandler(sys.stdout)
    ]
)

logger = logging.getLogger(__name__)

# Python-Worker to handle analysis jobs from RabbitMQ
class RabbitMQWorker:
    # Initialize the worker with RabbitMQ connection and queues
    def __init__(self):
        self.connection = None
        self.channel = None
        self.is_running = False
        self.message_handler = MessageHandler()

        logger.info(f"Worker '{Config.WORKER_NAME}' initializing...")
        Config.print_config()
    
    def connect(self, max_retries=10, retry_delay=3):
        # Establish connection to RabbitMQ

        for attempt in range(1, max_retries + 1):
            try:
                logger.info(f"Connection attempt {attempt}/{max_retries} to RabbitMQ: {Config.RABBITMQ_HOST}:{Config.RABBITMQ_PORT}")

                # Create connection parameters
                credentials = pika.PlainCredentials(
                    Config.RABBITMQ_USER,
                    Config.RABBITMQ_PASSWORD
                )
                parameters = pika.ConnectionParameters(
                    host=Config.RABBITMQ_HOST,
                    port=Config.RABBITMQ_PORT,
                    credentials=credentials,
                    heartbeat=600, # heartbeat interval 10 minutes
                    blocked_connection_timeout=300 # blocked connection timeout 5 minutes
                )

                # Establish connection
                self.connection = pika.BlockingConnection(parameters)
                self.channel = self.connection.channel()

                # Declare queues -> create, if not exists
                self.channel.queue_declare(queue=Config.QUEUE_ANALYSIS_JOBS, durable=True)
                self.channel.queue_declare(queue=Config.QUEUE_ANALYSIS_RESULTS, durable=True)

                # Qualitsy of Service: process one message at a time
                self.channel.basic_qos(prefetch_count=1)

                logger.info("Connected to RabbitMQ successfully.")
                return True
        
            except Exception as e:
                logger.error(f"Failed to connect to RabbitMQ: {e}")
                return False
        
    def on_message(self, channel, method, properties, body):
            # Callback function to process received messages
            try:
                # parse message to JSON
                message_str = body.decode('utf-8')
                logger.info(f"Received message: {message_str}")

                job_data = json.loads(message_str)

                # Job-ID for logging extraction
                job_id = job_data.get('jobId', 'unknown')
                job_type = job_data.get('jobType', 'unknown')

                logger.info(f"Processing job_id: {job_id}, job_type: {job_type}")

                # For now: Simulate job processing (replace with actual logic)
                # Later comes the message-handler call
                result = self.message_handler.handle_message(job_data)
                

                # Send result back to results queue
                self.send_result(result)

                # Acknowledge message processing completion
                channel.basic_ack(delivery_tag=method.delivery_tag)

                logger.info(f"Job {job_id} processed and acknowledged.")
            
            except json.JSONDecodeError as e:
                logger.error(f"Failed to decode message: {e}")
                channel.basic_nack(delivery_tag=method.delivery_tag, requeue=False)

            except ValueError as e:
                logger.error(f"Validation error: {e}")
                channel.basic_nack(delivery_tag=method.delivery_tag, requeue=False)

            except Exception as e:
                logger.error(f"Unexpected error: {e}", exc_info=True)
                channel.basic_nack(delivery_tag=method.delivery_tag, requeue=True)

    def send_result(self, result):
            # Send the result message to the results queue
            try:
                result_json = json.dumps(result)

                self.channel.basic_publish(
                    exchange='',
                    routing_key=Config.QUEUE_ANALYSIS_RESULTS,
                    body=result_json,
                    properties=pika.BasicProperties(
                        delivery_mode=2,  # make message persistent
                        content_type='application/json'
                    )
                )

                logger.info(f"Sent result for job_id: {result['job_id']}")
            
            except Exception as e:
                 logger.error(f"Failed to send result message: {e}")
    
    def start(self):
        # Start worker and listen for incoming messages
        try:
            if not self.connect():
                logger.error("Could not connect to RabbitMQ. Exiting.")
                return
            
            self.is_running = True
            
            # consumer registration
            # RabbitMQ says: when a message arrives in QUEUE_ANALYSIS_JOBS, call on_message
            self.channel.basic_consume(
                queue=Config.QUEUE_ANALYSIS_JOBS,
                on_message_callback=self.on_message,
                auto_ack=False # we will manually ack after processing
            )

            self.channel.start_consuming()

        except KeyboardInterrupt:
            logger.info("\n Worker interrupted by user. Shutting down...")
            self.stop()
    
        except Exception as e:
            logger.error(f"Unexpected error: {e}")
            self.stop()



    def stop(self):
        # Stop the worker gracefully
        if self.is_running: False

        try:
            if self.channel and self.channel.is_open:
                self.channel.stop_consuming()
                logger.info("Stopped consuming messages.")
            
            if self.connection and self.connection.is_open:
                self.connection.close()
                logger.info("Worker stopped gracefully.")


        except Exception as e:
            logger.error(f"Error during shutdown: {e}")
    


def signal_handler(signum, frame):
    # Handle termination signals for graceful shutdown
    logger.info(f"Signal {signum} received. Shutting down worker...")
    sys.exit(0)
    
def main():
    # Main entry point for the worker, get called when script called directly
    signal.signal(signal.SIGINT, signal_handler)
    signal.signal(signal.SIGTERM, signal_handler)

    logger.info("=" * 60)
    logger.info("Python Worker for Operation Platform")
    logger.info("=" * 60)

    # create worker and start it
    worker = RabbitMQWorker()
    worker.start()

if __name__ == "__main__":
        main()




