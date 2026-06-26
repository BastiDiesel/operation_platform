package com.opsplatform.backend.dto.alert;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

// DTO for creating a new alert configuration

@Data
public class CreateAlertRequest {
    
    
    // Id from monitoring data source
    // requiredfield - every alert must be linked to a data source to evaluate against
    @NotNull(message = "DataSourceID must be not zero")
        private Long dataSourceId;


    // Metric name to evaluate, e.g. "temperature", "pressure", etc.
    // required field - defines which metric from the data source to evaluate
    @NotBlank(message = "Metric name must not be blank")
    @Size(max = 255, message = "Metric name must be at most 255 characters")
    private String metricName;

    // Threshold value for triggering the alert
    // required field - defines the border for alert triggering
    @NotNull(message = "Threshold value must not be null")
    private Double thresholdValue;


    // Comparison operator for threshold evaluation, e.g. "GREATER_THAN", "LESS_THAN", "GREATER_EQUAL", "LESS_EQUAL"
    // required field - defines how to compare the metric value against the threshold
    @NotBlank(message = "Comparison operator must not be blank")
    @Size(max = 50, message = "Comparison operator must be at most 50 characters")
    private String comparisonOperator;


    // type to perform automatic action by rule violation
    // required field; define what reaction  is triggered
    @NotBlank(message = "Action type must not be blank")
    @Size(max = 100, message = "Action type must be at most 100 characters")
    private String actionType;


    // Template for action-description with placeholders
    // Optional -- if not provided, a default description will be generated
    @Size(max = 500, message = "Action description template must be at most 500 characters")
    private String actionDescriptionTemplate;


    // Flag to activate the alert rule
    // Optional -- Default is true
    private Boolean isActive;

}
