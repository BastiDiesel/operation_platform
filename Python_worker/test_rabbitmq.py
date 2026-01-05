import pika
import json
import time
import sys
from src.config import Config

def send_test_job():
    # send test-message to analysis_jobs queue
    # This function simulate, the future Java-Backend: Analysis Job as JSON written to RabbitMQ queue
    try:
        print("\n" + "="*60)
        print("RabbitMQ Test: Sending test job to analysis_jobs queue")
        print("="*60)
        print(f"Connecting to RabbitMQ: {Config.RABBITMQ_HOST}:{Config.RABBITMQ_PORT}")

        credentials = pika.PlainCredentials(
            Config.RABBITMQ_USER,
            Config.RABBITMQ_PASSWORD
        )
        parameters = pika.ConnectionParameters(
            host=Config.RABBITMQ_HOST,
            port=Config.RABBITMQ_PORT,
            credentials=credentials,
            
        )

        connection = pika.BlockingConnection(parameters)
        channel = connection.channel()

        print("Connected to RabbitMQ")

        # create Test-message
        test_message = {
            'jobId': 1,
            'jobType': 'ANOMALY_DETECTION',
            'dataSourceId': 1,
            'machineDataIds': [1, 2, 3, 4, 5],
            'inputParameters': {
                'threshold': 3.0,
                'method': 'z_score'
            },
            'queuedAt': '2025-11-11:13:28:23'
        }

        print("Test-Message")
        print(json.dumps(test_message, indent=2))

        # serialize message to JSON and send to RabbitMQ queue
        message_json = json.dumps(test_message)

        channel.basic_publish(
            exchange='', # default exchange
            routing_key=Config.QUEUE_ANALYSIS_JOBS, # target queue
            body=message_json,
            properties=pika.BasicProperties(
                delivery_mode=2,  # make message persistent
                content_type='application/json'
            )
        )

        print(f"Test job sent to queue '{Config.QUEUE_ANALYSIS_JOBS}'")

        # close connection
        connection.close()
        print("Connection closed")

        return True

    except Exception as e:
        print(f"Error sending test job: {e}")
        return False
    
def wait_for_result(timeout=10):
    """ wait for result message from analysis_results queue
        Args: timeout (int): Maximun wait time in seconds
        returns: dict or none: result message as dict or None on timeout 
    """
    try:
        print("\n" + "="*60)
        print("RabbitMQ Test: Waiting for result from analysis_results queue")
        print("="*60)
        print(f"Connecting to RabbitMQ: {Config.RABBITMQ_HOST}:{Config.RABBITMQ_PORT}")

        credentials = pika.PlainCredentials(
            Config.RABBITMQ_USER,
            Config.RABBITMQ_PASSWORD
        )
        parameters = pika.ConnectionParameters(
            host=Config.RABBITMQ_HOST,
            port=Config.RABBITMQ_PORT,
            credentials=credentials,
            
        )

        connection = pika.BlockingConnection(parameters)
        channel = connection.channel()

        # Queue dekclaration, if not exists
        channel.queue_declare(queue=Config.QUEUE_ANALYSIS_RESULTS, durable=True)

        start_time = time.time()
        result = None

        while True:
            # Check for timeout
            elapsed = time.time() - start_time

            if elapsed >= timeout:
                print(f"Timeout after {timeout} seconds, no result received")
                break

            # Try to get a message from the queue
            method, properties, body = channel.basic_get(queue=Config.QUEUE_ANALYSIS_RESULTS, auto_ack=False)

            if method:
                try:
                    result_json = body.decode('utf-8')
                    result = json.loads(result_json)

                    print("Result message received:")
                    print(json.dumps(result, indent=2))

                    # Acknowledge the message
                    channel.basic_ack(delivery_tag=method.delivery_tag)
                    break  # Exit the loop after receiving the message

                except Exception as e:
                    print(f"Error by parseing result message: {e}")
                    # Acknowledge the message to remove it from the queue
                    channel.basic_nack(delivery_tag=method.delivery_tag, requeue=True)
                    break

            # found no message, wait a bit before retrying
            time.sleep(1)

            # show  all 3 seconds a waiting status
            if int(elapsed) % 3 == 0 and elapsed > 0:
                print(f"Waiting for result... {int(elapsed)}s / {timeout}s")
            

        # close connection
        connection.close()

        if result:
            print("\n Test result received successfully")
        else:
            print(f"\n Timeout after {timeout} seconds, no result received")
            print("Worker might not be running or processing the job")

        return result
    
    except Exception as e:
        print(f"Error waiting for result: {e}")
        import traceback
        traceback.print_exc() # return complete Stacktrace
        return None

        print(f"Listen to queue '{Config.QUEUE_ANALYSIS_RESULTS}'")
        print(f"Timeout: {timeout} seconds\n")

        

        def on_result(channel, method, properties, body):
            """ Callback function when a message is received
                This inner function modifies the result variable in the outer scope
            """

            nonlocal result # to modify the outer scope variable

            try:
                result_json = json.decode('utf-8')
                result = json.loads(result_json)

                print("Result message received:")
                print(json.dumps(result, indent=2))

                # recive the message and stop consuming
                channel.basic_ack(delivery_tag=method.delivery_tag)

                # Stop consuming after receiving the message
                channel.stop_consuming()

            except Exception as e:
                print(f"Error by parseing result message: {e}")


        # Register Consumer
        channel.basic_consume(
            queue=Config.QUEUE_ANALYSIS_RESULTS,
            on_message_callback=on_result,
            auto_ack=False
        )


        # Start consuming with timeout
        # find a way, to stop consuming after timeout
        connection.add_timeout(timeout, lambda: channel.stop_consuming())

        # Start event-loop to wait for messages
        channel.start_consuming()

        # close connection
        connection.close()

        if result:
            print("Result received successfully")
        else:
            print(f"Timeout after {timeout} seconds, no result received")
            print("Worker might not be running or processing the job")

        return result
    
    except Exception as e:
        print(f"Error waiting for result: {e}")
        return None
    

def main():
    """ Main function to run the RabbitMQ test """
    print("\n" + "="*30)
    print("RabbitMQ Test Script")
    print("="*30)

    # Step 1: Send test job
    if not send_test_job():
        print("Failed to send test job. Exiting.")
        sys.exit(1)

    # Step 2: short break for reaction of worker
    print("\nWaiting 5 seconds for worker to process the job...\n")
    time.sleep(2)

    # Step 3: Wait for result
    result = wait_for_result(timeout=10)

    if result:
        print("\n" + "😁"*30)
        print("Test completed successfully")
        print("🎉"*30)
        print("\nWas ist passiert:")
        print("1. ✅ Test-Nachricht wurde in die Jobs-Queue gesendet")
        print("2. ✅ Python-Worker hat die Nachricht empfangen")
        print("3. ✅ Worker hat die Nachricht verarbeitet (Mock)")
        print("4. ✅ Worker hat Ergebnis in Results-Queue gesendet")
        print("5. ✅ Test-Skript hat Ergebnis empfangen")
        print("\n👏 Die RabbitMQ-Integration funktioniert perfekt!")
    else:
        print("\n" + "😞"*30)
        print("Test failed: No result received")
        print("Please check if the Python worker is running and processing jobs.")
        print("😓"*30)
        
if __name__ == "__main__":
    main()




