import os
from dotenv import load_dotenv

basdir = os.path.abspath(os.path.dirname(__file__))
env_path = os.path.join(os.path.dirname(basdir), '.env')
load_dotenv(dotenv_path=env_path)

class Config:

    # RabbitMQ connection settings
    RABBITMQ_HOST = os.getenv('RABBITMQ_HOST', 'localhost')
    RABBITMQ_PORT = int(os.getenv('RABBITMQ_PORT', 5672))
    RABBITMQ_USER = os.getenv('RABBITMQ_USER', 'guest')
    RABBITMQ_PASSWORD = os.getenv('RABBITMQ_PASSWORD', 'guest')

    # Queue name for communication with Java service
    QUEUE_ANALYSIS_JOBS = os.getenv('QUEUE_ANALYSIS_JOBS', 'analysis_jobs')
    QUEUE_ANALYSIS_RESULTS = os.getenv('QUEUE_ANALYSIS_RESULTS', 'analysis_results')

    # Worker settings
    LOG_LEVEL = os.getenv('LOG_LEVEL', 'INFO')
    WORKER_NAME = os.getenv('WORKER_NAME', 'python-worker-default')


    @classmethod
    def validate(cls):
        # Ensure all required configurations are set
        required_configs = [
            ('RABBIT_HOST', cls.RABBITMQ_HOST),
            ('RABBIT_PORT', cls.RABBITMQ_PORT),
            ('RABBIT_USER', cls.RABBITMQ_USER),
            ('RABBIT_PASSWORD', cls.RABBITMQ_PASSWORD),
        ]

        for config_name, config_value in required_configs:
            if not config_value:
                raise ValueError(f"Configuration '{config_name}' is required but not set.")
            
        return True
    
    @classmethod
    def get_rabbitmq_url(cls):
        # returns the RabbitMQ connection URL
        return f"amqp://{cls.RABBITMQ_USER}:{cls.RABBITMQ_PASSWORD}@{cls.RABBITMQ_HOST}:{cls.RABBITMQ_PORT}/"


    @classmethod
    def print_config(cls):
        # returns actual configuration values for logging/debugging
        print("=" * 50)
        print("Python Worker Configuration")
        print("=" * 50)
        print(f"Worker name: {cls.WORKER_NAME}")
        print(f"RabbitMQ Host: {cls.RABBITMQ_HOST}")
        print(f"RabbitMQ Port: {cls.RABBITMQ_PORT}")
        print(f"RabbitMQ User: {cls.RABBITMQ_USER}")
        print(f"RabbitMQ Password: {'*' * len(cls.RABBITMQ_PASSWORD)}")
        print(f"Jobs Queue: {cls.QUEUE_ANALYSIS_JOBS}")
        print(f"Results Queue: {cls.QUEUE_ANALYSIS_RESULTS}")
        print(f"Log Level: {cls.LOG_LEVEL}")
        print("=" * 50)


if __name__ == "__main__":
    Config.validate()
    Config.print_config()

# TEST-CODE - nur zum Testen der Konfiguration
if __name__ == '__main__':
    print("\nTeste die Konfiguration...\n")
    Config.validate()
    Config.print_config()
    print(f"\nRabbitMQ URL: {Config.get_rabbitmq_url()}\n")
    print("✅ Alle Konfigurationswerte sind valide!")

