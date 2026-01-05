package com.opsplatform.backend.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

//Entity representing an Alert in the system.

@Entity
@Table(name = "alerts")
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //  Link to the monitored DataSource

    @NotNull(message = "DataSource ID must be provided")
    @Column(name = "data_source_id", nullable = false)
    private Long dataSourceId;

    // Rule defining the alert criteria

    // name from metric that observed threshold breach
    @NotBlank(message = "Metric-name must be provided")
    @Size(max = 100, message = "Metric-name must not exceed 100 characters")
    @Column(name = "metric_name", nullable = false, length = 100)
    private String metricName;

    // Threshold value that triggers the alert
    @NotNull(message = "Threshold value must be provided")
    @Column(name = "threshold_value", nullable = false)
    private Double thresholdValue;

    // Comparison operator used for threshold evaluation (e.g., "GREATER_THAN", "LESS_THAN", "EQUALS")
    @NotBlank(message = "Comparison Operator must be provided")
    @Size(max = 20, message = "Comparison Operator must not exceed 20 characters")
    @Column(name = "comparison_operator", nullable = false, length = 20)
    private String comparisonOperator;


    // Action Definition and Metadata

    // Type of action to be taken when the alert is triggered
    @NotBlank(message = "Action Type must be provided")
    @Size(max = 100, message = "Action Type must not exceed 100 characters")
    @Column(name = "action_type", nullable = false, length = 100)
    private String actionType;

    // Template for generating action descriptions when the alert is triggered
    @Column(name = "action_description_template", columnDefinition = "TEXT")
    private String actionDescriptionTemplate;

    // Activate and Audit Fields

    // Indicates whether the alert is currently active
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    // Timestamp of the last evaluation of the alert
    @Column(name = "last_evaluated_at")
    private LocalDateTime lastEvaluatedAt;

    // Count of how many times the alert has been triggered
    @Column(name = "triggered_count")
    private Integer triggeredCount = 0;

    // Timestamp when the alert was created
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Timestamp when the alert was last updated
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    

    // Lifecycle Callbacks

    // Set creation and update timestamps
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isActive == null) {
            isActive = true;
        }
        if (triggeredCount == null) {
            triggeredCount = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Constructors, Getters, and Setters

    public Alert() {
    }

    // Constructor for new Alert with required fields
    public Alert(Long dataSourceId, String metricName, Double thresholdValue, String comparisonOperator, String actionType) {
        this.dataSourceId = dataSourceId;
        this.metricName = metricName;
        this.thresholdValue = thresholdValue;
        this.comparisonOperator = comparisonOperator;
        this.actionType = actionType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDataSourceId() {
        return dataSourceId;
    }

    public void setDataSourceId(Long dataSourceId) {
        this.dataSourceId = dataSourceId;
    }

    public String getMetricName() {
        return metricName;
    }

    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }

    public Double getThresholdValue() {
        return thresholdValue;
    }

    public void setThresholdValue(Double thresholdValue) {
        this.thresholdValue = thresholdValue;
    }

    public String getComparisonOperator() {
        return comparisonOperator;
    }

    public void setComparisonOperator(String comparisonOperator) {
        this.comparisonOperator = comparisonOperator;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getActionDescriptionTemplate() {
        return actionDescriptionTemplate;
    }

    public void setActionDescriptionTemplate(String actionDescriptionTemplate) {
        this.actionDescriptionTemplate = actionDescriptionTemplate;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getLastEvaluatedAt() {
        return lastEvaluatedAt;
    }

    public void setLastEvaluatedAt(LocalDateTime lastEvaluatedAt) {
        this.lastEvaluatedAt = lastEvaluatedAt;
    }

    public Integer getTriggeredCount() {
        return triggeredCount;
    }

    public void setTriggeredCount(Integer triggeredCount) {
        this.triggeredCount = triggeredCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    

    


}
