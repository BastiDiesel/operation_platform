import logging
import numpy as np
from typing import List, Dict, Any

# logger setup
logger = logging.getLogger(__name__)

def detect_anomalies(data: List[float], threshold: float = 3.0, method: str = 'z_score') -> Dict[str, Any]:
    """
    Detect anomalies in a list of numerical data points.

    Main entry point for anomaly detection analysis.
    """

    # Step 1: validate input data
    logger.debug(f"Starting anomaly detection with method: {len(data)} data points"
                 f", threshold: {threshold}, method: {method}"
                 )
    
    validation_error = _validate_input(data, threshold, method)
    if validation_error:
        logger.error(f"Input validation failed: {validation_error}")
        raise ValueError(validation_error)
    
    # step 2: choose recognition method
    if method == 'z_score':
        result = _detect_anomalies_zscore(data, threshold)
    else:
        # these case shold not occur due to prior validation
        raise ValueError(f"Unsupported method: {method}")
    
    logger.info(f"Anomaly detection completed: "
                f"{result['anomaly_count']} found anomalies from "
                f"{result['total_data_points']} data points."
                )
    
    if result['anomaly_count'] > 0:
        logger.debug(f"Anomalies detected at indices: {result['anomalies']}")

    return result

def _validate_input(data: List[float], threshold: float, method: str) -> str:
    """ Validate input parameters for anomaly detection.
    Returns an error message string if validation fails, else None.
    """

    # check if data is available
    if not data or len(data) == 0:
        return "Data list is empty."
    
    # Check if enough data points are provided
    # Minimum 3 data points are required for z-score calculation
    if len(data) < 3:
        return f"To few data points provided: {len(data)}. Minimum 3 required."
    
    # Check if all values in data are numeric
    try:
        # Convert data to numpy array to check for numeric values
        np.array(data, dtype=float)
    except (ValueError, TypeError) as e:
        return f"Data contains non-numeric values: {e}"
    
    # Check if method is appropriate
    if threshold <= 0:
        return f"Threshold must be positive. Given: {threshold}"
    
    if threshold > 10:
        logger.warning(f"Unusually high threshold value: {threshold}"
                       f"Typically, thresholds between 2.0 and 4.0 are used.")
        
    # check if method is supported
    supported_methods = ['z_score']
    if method not in supported_methods:
        return f"Unsupported method: {method}. Supported methods: {supported_methods}"
    
    
    return ""  # No errors

def _detect_anomalies_zscore(data: List[float], threshold: float) -> Dict[str, Any]:
    """
    Detect anomalies using the Z-score method.
    """

    # Step 1: Convert data to numpy array for numerical operations
    data_array = np.array(data, dtype=float)

    logger.debug(f"Data as NumPy Array: shape={data_array.shape}, dtype={data_array.dtype}")

    # Step 2: Calculate mean and standard deviation
    mean = np.mean(data_array)

    # np.std() calculates population standard deviation by default (ddof=0)
    std = np.std(data_array)

    # np.min() and np.max() to find min and max values
    min_value = np.min(data_array)
    max_value = np.max(data_array)

    logger.debug(f"Calculated statistics - Mean: {mean: .2f}, Std Dev: {std: .2f}, Min: {min_value: .2f}, Max: {max_value: .2f}")

    # Step 3: Calculate Z-scores for all data points
    # NumPy broadcasting allows us to compute Z-scores in a vectorized manner
    z_scores = (data_array - mean) / std

    logger.debug(f"Z-scores calculated: {z_scores}")

    # Step 4: Identify anomalies based on the threshold
    abs_Z_scores = np.abs(z_scores)

    # np.where finding indices where condition is met
    anomaly_indices = np.where(abs_Z_scores > threshold)[0]

    logger.debug(f"Anomaly indices identified: {anomaly_indices}")

    # Step 5: Build list of anomalies with details
    anomalies = []

    for idx in anomaly_indices:
        # konvert numpy types to native python types for JSON serialization
        index = int(idx)
        value = float(data_array[idx])
        z_score = float(z_scores[idx])

        # Determine if anomaly is high or low
        deviation = 'high' if z_score > 0 else 'low'

        anomaly_detail = {
            'index': index,
            'value': value,
            'z_score': z_score,
            'deviation': deviation
        }

        anomalies.append(anomaly_detail)

        logger.debug(f"Anomalie #{index}: Value={value: .2f}, Z-score={z_score: .2f}, Deviation={deviation}")

    # Step 6: Build result dictionary; gets from message_handler and send to Java worker
    result = {
        'method_used': 'z_score',
        'total_data_points': len(data),
        'anomaly_count': len(anomalies),
        'anomalies': anomalies,
        'statistics': {
            'mean': float(mean),
            'std': float(std),
            'min': float(min_value),
            'max': float(max_value),
            'threshold_used': threshold
        }
    }

    return result

def calculate_zscore(value: float, mean: float, std: float) -> float:
    """
    Helper-Function to calculate Z-score for a single value.
    Not part of main anomaly detection flow.
    """
    if std == 0:
        raise ValueError("Standard deviation cannot be zero for Z-score calculation.")
    
    
    return (value - mean) / std










