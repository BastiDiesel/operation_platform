package com.opsplatform.backend.dto.action;

import java.util.List;
import java.util.Map;

import com.opsplatform.backend.entity.enums.ActionCategory;
import com.opsplatform.backend.entity.enums.ActionPriority;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

// DTO for creating a new action triggered by alert rule violation

@Data
public class CreateActionRequest {

    // Action Kategory
    // required field - defines the category of the action
    @NotNull(message = "Alert ID must not be null")
    private ActionCategory actionCategory;

    // Specific type of action to perform, e.g. "Restart_machine", "Adjust_parameter", etc.
    @NotBlank(message = "Action type must not be blank")
    @Size(max = 100, message = "Action type must be at most 100 signs")
    private String actionType;

    // readable description; required field - defines a human-readable description of the action to be performed
    @NotBlank(message = "Action description must not be blank")
    private String description;

    // Priority level of the action, e.g. "CRITICAL", "HIGH", "MEDIUM", "LOW"
    // Defauflt is "MEDIUM" if not provided;
    private ActionPriority priority;

    // Action specific parameters as flexible Map; Optional varies based on action type
    private Map<String, Object> parameters;

    // Id of the related data source for context; Optional - just if action triggert by machineData-Analyze
    private Long relatedDataSourceId;

    // ID from related MachineData entries for context
    private List<Long> relatedMachineDataIds;

    // ID from related Action
    private Long relatedActionId;

    // ID from related Alert for context; Optional - just if action triggered by alert rule violation
    private Long triggeredByAlertId;

    // Optional field for proposed reason or justification for the action, which can be used for audit trails or explanations
    private String proposedReason;

    // ID from User/System that proposed that acrion
    private Long proposedBy;

    
}
