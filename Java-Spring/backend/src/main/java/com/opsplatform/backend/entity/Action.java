package com.opsplatform.backend.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.opsplatform.backend.entity.enums.ActionCategory;
import com.opsplatform.backend.entity.enums.ActionPriority;
import com.opsplatform.backend.entity.enums.ActionStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "actions")
public class Action {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Action Classification

    // Category of the action (tech, organizational, combined)
    @NotNull(message = "Action category must be provided")
    @Enumerated(EnumType.STRING)
    @Column(name = "action_category", nullable = false, length = 20)
    private ActionCategory actionCategory;

    //specific type of action (e.g., "RESTART_MACHINE", "SCHEDULE_MAINTENANCE")
    @NotBlank(message = "Action type must be provided")
    @Size(max = 100, message = "Action type must not exceed 100 characters")
    @Column(name = "action_type", nullable = false, length = 100)
    private String actionType;

    // aktual status of the action (e.g., "PROPOSED", "APPROVED", "EXECUTED", "FAILED")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ActionStatus status;

    // Priority of the action (e.g., "LOW", "MEDIUM", "HIGH")
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private ActionPriority priority;


    // Description and Metadata

    //human readable description of the action. Explains what the action entails.
    @NotBlank(message = "Description must be provided")
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    //Actin specific parameters as flexible JSON-Object. Structure varies based on action type.
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "parameters", columnDefinition = "jsonb")
    private Map<String, Object> parameters;


    // Context and related Entities    // Identifier of the related incident or event that triggered this action.
    
    //  Optional ID of the data source that triggered this action.
    @Column(name = "related_data_source_id")
    private Long relatedDataSourceId;

    //  IDs of the MachineData entries that led to the action. Stored as JSON array for flexibility.
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "related_machine_data_ids", columnDefinition = "jsonb")
    private List<Long> relatedMachineDataIds;


    // Optional: ID of another action that this action depends on. For action chains where one action can only be executed after a previous one is completed.
    @Column(name = "relateted_action_id")
    private Long relatedActionId;


    // Optional: ID of the alert that triggered this action,  Set when action is automatically created by alert.
    @Column(name = "triggered_by_alert_id")
    private Long triggeredByAlertId;

    // Workflow and Audit Information

    // Timestamp when the action was proposed/created.
    @Column(name = "proposed_at", nullable = false, updatable = false)
    private LocalDateTime proposedAt;

    // Reason or justification provided for proposing the action.
    @Column(name = "proposed_reason", columnDefinition = "TEXT")
    private String proposedReason;

    // ID of the user/system that proposed the action, Null if auto-generated.
    @Column(name = "proposed_by")
    private Long proposedBy;

    // Timestamp when the action was approved. 
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    // ID of the user/system that approved the action or not approved it.
    @Column(name = "approved_by")
    private Long approvedBy;

    // Timestamp when the action was executed.
    @Column(name = "executed_at")
    private LocalDateTime executedAt;

    //details or results from the execution of the action. Flexible JSON structure to accommodate various result types.
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "execution_result", columnDefinition = "jsonb")
    private Map<String, Object> executionResult;

    // If the action failed, this field captures the reason for failure.
    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    // Timestamp when the action record was created in the system.
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;


    // Lifecycle Management

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (proposedAt == null) {
            proposedAt = LocalDateTime.now();
        }
        if (status == null) {
            status = ActionStatus.PROPOSED;
        }
        if (priority == null) {
            priority = ActionPriority.MEDIUM;
        }
    }


    // ------ Constructors, Getters, and Setters ------ (not KI-generated for brevity ;-))

    public Action() {
    }

    // Constructor with mandatory fields
    public Action(ActionCategory actionCategory, String actionType, String description) {
        this.actionCategory = actionCategory;
        this.actionType = actionType;
        this.description = description;
    }


    // === Getter und Setter ===
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public ActionCategory getActionCategory() {
        return actionCategory;
    }
    
    public void setActionCategory(ActionCategory actionCategory) {
        this.actionCategory = actionCategory;
    }
    
    public String getActionType() {
        return actionType;
    }
    
    public void setActionType(String actionType) {
        this.actionType = actionType;
    }
    
    public ActionStatus getStatus() {
        return status;
    }
    
    public void setStatus(ActionStatus status) {
        this.status = status;
    }
    
    public ActionPriority getPriority() {
        return priority;
    }
    
    public void setPriority(ActionPriority priority) {
        this.priority = priority;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Map<String, Object> getParameters() {
        return parameters;
    }
    
    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }
    
    public Long getRelatedDataSourceId() {
        return relatedDataSourceId;
    }

    public void setRelatedDataSourceId(Long relatedDataSourceId) {
        this.relatedDataSourceId = relatedDataSourceId; 
    }

    public List<Long> getRelatedMachineDataIds() {
        return relatedMachineDataIds;
    }

    public void setRelatedMachineDataIds(List<Long> relatedMachineDataIds) {
        this.relatedMachineDataIds = relatedMachineDataIds;
    }

    public Long getRelatedActionId() {
        return relatedActionId;
    }

    public void setRelatedActionId(Long relatedActionId) {
        this.relatedActionId = relatedActionId;
    }

    public Long getTriggeredByAlertId() {
        return triggeredByAlertId;
    }

    public void setTriggeredByAlertId(Long triggeredByAlertId) {
        this.triggeredByAlertId = triggeredByAlertId;
    }

    public LocalDateTime getProposedAt() {
        return proposedAt;
    }

    public void setProposedAt(LocalDateTime proposedAt) {
        this.proposedAt = proposedAt;
    }

    public String getProposedReason() {
        return proposedReason;
    }

    public void setProposedReason(String proposedReason) {
        this.proposedReason = proposedReason;
    }

    public Long getProposedBy() {
        return proposedBy;
    }

    public void setProposedBy(Long proposedBy) {
        this.proposedBy = proposedBy;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public Long getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(Long approvedBy) {
        this.approvedBy = approvedBy;
    }

    public LocalDateTime getExecutedAt() {
        return executedAt;
    }

    public void setExecutedAt(LocalDateTime executedAt) {
        this.executedAt = executedAt;
    }

    public Map<String, Object> getExecutionResult() {
        return executionResult;
    }       

    public void setExecutionResult(Map<String, Object> executionResult) {
        this.executionResult = executionResult;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }



}
