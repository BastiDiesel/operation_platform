import logging
from typing import Optional, Dict, Any, Callable
from analysis import anomaly_detection

# logger setup
logger = logging.getLogger(__name__)

class MessageHandler:
    """ Handles incoming messages for analysis tasks.
    """

    def __init__(self):
        logger.info("MessageHandler initialisiert")

        # Strategy Map: jobType to handler function
        self.strategy_map: Dict[str, Callable] = {
            'ANOMALY_DETECTION': self._handle_anomaly_detection
            # 'TREND_ANALYSIS': self._handle_trend_analysis,
        }

        logger.info(f"Registered Analysis-Types: {list(self.strategy_map.keys())}")
        logger.info("MessageHandler ready")
        

    def handle_message(self, job_data: Dict[str, Any]) -> Dict[str, Any]:
        """ Process the incoming message and perform analysis.
        """
        try:
            # Step 1: Validate the message
            validation_error = self._validate_message(job_data)
            if validation_error:
                return self._create_error_result(
                    job_id=job_data.get('jobId', 'unknown'),
                    error_message=validation_error
                )
            
            # Step 2: Extract important fields
            job_id = job_data['jobId']
            job_type = job_data['jobType']

            logger.info(f"Processing job {job_id} of type {job_type}")

            #Step 3: Rout to appropriate analysis function
            if job_type not in self.strategy_map:
                return self._create_error_result(
                    job_id=job_id,
                    error_message=f"No handler function for jobType: {job_type}"
                )
            
            # get the handler function from dictionary
            handler_function = self.strategy_map[job_type]

            logger.debug(f"Call handler.function: {handler_function.__name__}")

            # Step 4: Strategy-pattern: Call the appropriate analysis function
            analysis_result = handler_function(job_data)

            # Step 5: package the result
            return self._create_success_result(job_id, analysis_result)
        
        except NotImplementedError as e:
            logger.warning(f"Analysis-Type not implemented: {e}")
            return self._create_error_result(
                job_id=job_data.get('jobId', 'unknown'),
                error_message=f"Type not implemented: {str(e)}"
            )
        
        except Exception as e:
            # Irgendein unerwarteter Fehler
            logger.error(f"Unerwarteter Fehler bei Job-Verarbeitung: {e}", exc_info=True)
            return self._create_error_result(
                job_id=job_data.get('jobId', 'unknown'),
                error_message=f"Unerwarteter Fehler: {str(e)}"
            )
        
    def _validate_message(self, job_data: Dict[str, Any]) -> Optional[str]:
        """ Validate the incoming message structure and content.
        Returns an error message string if validation fails, otherwise None.
        """
        required_fields = ['jobId', 'jobType', 'dataSourceId']

        for field in required_fields:
            if field not in job_data:
                return f"Missing required field: {field}"
            
        # check jobType in strategy map
        job_type = job_data['jobType']
        if job_type not in self.strategy_map:
            available_types = list(self.strategy_map.keys())
            return (f"Unsupported jobType: {job_type}. "
                    f"Available types: {available_types}")
        
        # Check machineDataIds presence
        if 'machineDataIds' in job_data:
            machine_data_ids = job_data['machineDataIds']

            if not isinstance(machine_data_ids, list):
                return "machineDataIds must be a list."
            
            if len(machine_data_ids) == 0:
                return "machineDataIds must be a non-empty list if provided."
        
        # All validations passed
        return None
            

    def _handle_anomaly_detection(self, job_data: Dict[str, Any]) -> Dict[str, Any]:
        """ Handle anomaly detection analysis.
        """

        # Step 1: Extract necessary parameters
        data_source_id = job_data['dataSourceId']
        machine_data_ids = job_data.get('machineDataIds', [])
        input_params = job_data.get('inputParameters', {})

        # Extract specific parameters for anomaly detection
        threshold = input_params.get('threshold', 3.0) # Default: 3 standard deviations
        method = input_params.get('method', 'z_score') # Default: z_score method

        logger.info(f"Führe Anomalie-Erkennung durch:")
        logger.info(f"  - DataSource: {data_source_id}")
        logger.info(f"  - Datapoints: {len(machine_data_ids)} IDs")
        logger.info(f"  - Threshold: {threshold}")
        logger.info(f"  - Method: {method}")
        

        # Step 2: Mock-Data for demonstration purposes
        mock_data = [23.5, 24.1, 23.8, 24.2, 35.7, 23.9, 24.3, 23.7, 24.0, 23.6]

        logger.debug(f"Mock-Daten for Analysis: {mock_data}")

        # Step 3:Call the Analysis function
        result = anomaly_detection.detect_anomalies(
            data=mock_data,
            threshold=threshold,
            method=method
        )

        # Step 4: Put more Context into the result
        result['dataSourceId'] = data_source_id
        result['analyzedDataPoints'] = len(machine_data_ids)
        result['parameters'] = {
            'threshold': threshold,
            'method': method
        }

        logger.info(f"Anomaly Detection completed." 
                    f"{result.get('anomaliesFound', 0)} anomalies found.")

        # Step 5: Return the result
        return result
        

    def _create_success_result(self, job_id: str, analysis_result: Dict[str, Any]) -> Dict[str, Any]:
        """ Create a success result message.
        """
        return {
            'jobId': job_id,
            'status': 'COMPLETED',
            'message': f'Job {job_id} completed successfully.',
            'results': analysis_result
        }
    
    def _create_error_result(self, job_id: Any, error_message: str) -> Dict[str, Any]:
        """ Create an error result message.
        """
        return {
            'jobId': job_id,
            'status': 'FAILED',
            'message': f'Job {job_id} failed',
            'results': None,
            'error': error_message
        }







