package com.opsplatform.backend.dto.action;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.opsplatform.backend.entity.enums.ActionCategory;
import com.opsplatform.backend.entity.enums.ActionPriority;
import com.opsplatform.backend.entity.enums.ActionStatus;

import lombok.Data;

// DTO to returns from Action to client

@Data
public class ActionResponse {

    // Uniqie ID of Action
    private Long id;

    // Category of Action, e.g. "NOTIFICATION", "AUTOMATION", etc.
    private ActionCategory actionCategory;

    // Specific type of action
    private String actionType;

    // actual status of action
    private ActionStatus status;

    // Priority of action, e.g. "HIGH", "MEDIUM", "LOW"
    private ActionPriority priority;

    // human-readable description
    private String description;

    // Action specific parameters
    private Map<String, Object> parameters;
    
    // Id of related data source, if applicable
    private Long relatedDataSourceId;

    // Ids of related machine data entries
    private List<Long> relatedMachineDataIds;

    // Id of related alert, if applicable
    private Long relatedActionId;

    // Id of alert that triggered this action, if applicable
    private Long triggeredByAlertId;

    // Timestamp when the action was proposed
    private LocalDateTime proposedAt;

    // Optional reason for proposing the action
    private String proposedReason;

    // Id of user who proposed the action, if applicable
    private Long proposedBy;

    // Timestamp when the action was approved, if applicable
    private LocalDateTime approvedAt;

    // Id of user/system who approved the action, if applicable
    private Long approvedBy;

    // Timestamp when the action was executed, if applicable
    private LocalDateTime executedAt;

    // result of action execution
    private Map<String, Object> executionResult;

    // Reason for failure if action execution failed
    private String failureReason;

    // Timestamp when the action was created
    private LocalDateTime createdAt;




}
