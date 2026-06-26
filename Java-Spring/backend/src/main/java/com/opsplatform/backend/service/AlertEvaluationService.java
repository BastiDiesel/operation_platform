package com.opsplatform.backend.service;

import com.opsplatform.backend.dto.action.ActionResponse;
import com.opsplatform.backend.dto.action.CreateActionRequest;
import com.opsplatform.backend.dto.alert.AlertResponse;
import com.opsplatform.backend.dto.machinedata.MachineDataResponse;
import com.opsplatform.backend.entity.enums.ActionCategory;
import com.opsplatform.backend.entity.enums.ActionPriority;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

// Service for period evaluate alerts based on incoming machine data

@Service
public class AlertEvaluationService {

    public static final Logger log = LoggerFactory.getLogger(AlertEvaluationService.class);

    //Servic-to-Service dependencies
    private final AlertService alertService;
    private final ActionService actionService;
    private final MachineDataService machineDataService;

    public AlertEvaluationService(AlertService alertService, 
                                  ActionService actionService,
                                  MachineDataService machineDataService) {
        this.alertService = alertService;
        this.actionService = actionService;
        this.machineDataService = machineDataService;
        log.info("AlertEvaluationService initialized - automated monitoring active");
    }

    // Scheduled task to evaluate alerts every 30 seconds
    @Scheduled(fixedRate = 30000)
    public void evaluateAllAlerts() {
        log.debug("Starting alert evaluation cycle");
        
        List<AlertResponse> activeAlerts = alertService.getAllActiveAlerts();
        log.debug("Found {} active alerts to evaluate", activeAlerts.size());

        if (activeAlerts.isEmpty()) {
            log.debug("No active alerts configured, skipping evaluation");
            return;
        }

        int alertsTriggered = 0;

        for (AlertResponse alert : activeAlerts) {
            try {
                boolean wasTriggered = evaluateSingleAlert(alert);
                if (wasTriggered) {
                    alertsTriggered++;
                }
            } catch (Exception e) {
                log.error("Error evaluating alert ID {}: {}", alert.getId(), e.getMessage(), e);
            }
        }

        log.info("Alert evaluation cycle completed: {} alerts evaluated, {} triggered", activeAlerts.size(), alertsTriggered);
    }

    // Evaluate a single alert against latest machine data  updateLastEvaluated
    private boolean evaluateSingleAlert(AlertResponse alert) {
        log.debug("Evaluating alert ID {} for DataSource {}",
                  alert.getId(), alert.getDataSourceId());

        // Update lastEvaluatedAt timestamp
        alertService.updateLastEvaluated(alert.getId());

        // Fetch recent machine data for the alert's data source
        List<MachineDataResponse> recentData = machineDataService.getLatestMachineData(
        alert.getDataSourceId(), 
        5  // > get last 5 entries
        );

        if (recentData.isEmpty()) {
            log.debug("No recent machine data found for DataSource {}, cannaot evaluate alert {}",
                      alert.getDataSourceId(), alert.getId());
            return false;
        }

        // Filter machine data for the specific metric name
        List<MachineDataResponse> matchingMetricData = recentData.stream()
            .filter(data -> alert.getMetricName().equals(data.getMetricName()))
            .toList();

            //
        if (matchingMetricData.isEmpty()) {
            log.debug("No data found for metric '{}' in DataSource {}, cannot evaluate alert {}",
             alert.getMetricName(), alert.getDataSourceId(), alert.getId());
            return false;
        }

        // Find the relevant metric in the latest machine data
        MachineDataResponse latestDate = matchingMetricData.get(0);
        Double currentValue = latestDate.getMetricValue();

        if (currentValue == null) {
            log.warn("Metric {} not found in machine data for DataSource {}, alert {} cannot be evaluate ",
                     latestDate.getId(), alert.getDataSourceId(), alert.getId());
            return false;
        }

        // Check if the current value violates the alert threshold
        boolean thresholdViolated = checkThreshold(
            currentValue,
            alert.getThresholdValue(),
            alert.getComparisonOperator()
        );

        if (thresholdViolated) {
            log.info("Alert {} triggered: {} {} {} (actual: {})",
                     alert.getId(),
                     alert.getMetricName(),
                     currentValue,
                     alert.getComparisonOperator(),
                     alert.getThresholdValue());

            createActionFromAlert(alert, latestDate, currentValue);

            alertService.incrementTriggeredCount(alert.getId());
            return true;
        }

        log.debug("Alert {} not triggered: {} is {} (thresold: {} {})",
                  alert.getId(),
                  alert.getMetricName(),
                  currentValue,
                  alert.getComparisonOperator(),
                  alert.getThresholdValue());
        
        return false;

    }


     private boolean checkThreshold(Double currentValue, Double threshold, String operator) {
        switch (operator) {
            case "GREATER_THAN":
                return currentValue > threshold;
            case "LESS_THAN":
                return currentValue < threshold;
            case "EQUALS":
                return Math.abs(currentValue - threshold) < 0.0001;
                
            default:
                log.error("Unknown comparison operator: {}", operator);
                return false;
        }
    }

    private void createActionFromAlert(AlertResponse alert, MachineDataResponse triggeringData, Double currentValue) {
        CreateActionRequest request = new CreateActionRequest();

        // Category is hard-coded as TECHNICAL for alert-triggered actions. Later configurable.
        request.setActionCategory(ActionCategory.TECHNICAL);
        request.setActionType(alert.getActionType());

        // Generate description from template or default format
        String description = generateActionDescription(alert, triggeringData, currentValue);
        request.setDescription(description);

        // Priority, based on how much the threshold was violated
        ActionPriority priority = calculatePriority(currentValue, alert.getThresholdValue());
        request.setPriority(priority);

        // Link action to alert and data source
        request.setTriggeredByAlertId(alert.getId());
        request.setRelatedDataSourceId(alert.getDataSourceId());

        // save context-information in parameters map
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("metricName", alert.getMetricName());
        parameters.put("currentValue", currentValue);
        parameters.put("thresholdValue", alert.getThresholdValue());
        parameters.put("comparisonOperator", alert.getComparisonOperator());
        parameters.put("triggeringDataId", triggeringData.getId());
        request.setParameters(parameters);

        // set proposed reason with context
        request.setProposedReason("Automatisch erstellt durch Alert-Regel: " +
                                alert.getMetricName() + " " +
                                alert.getComparisonOperator() + " " +
                                alert.getThresholdValue());

        
        try {
            ActionResponse created = actionService.createAction(request);
            log.info("Created action {} from alert {}", created.getId(), alert.getId());
        } catch (Exception e) {
            log.error("Failed to create action from alert {}: {}", alert.getId(), e.getMessage(), e);
        }


    }

    
    // Generate action description based on alert template or default format
    private String generateActionDescription(AlertResponse alert, MachineDataResponse data, Double currentValue) {
        String template = alert.getActionDescriptionTemplate();


        // Template-replacement for now. Later more advanced templating engine could be used.
        if (template != null && !template.trim().isEmpty()) {
            
            return template
                .replace("{sensor}", "DataSource" + alert.getDataSourceId())
                .replace("{metricName}", alert.getMetricName())
                .replace("{value}", String.format("%.2f", currentValue))
                .replace("{threshold}", String.format("%.2f", alert.getThresholdValue()));
        }

        // Default description format
        return String.format("Alert triggered for DataSource %d: Metric %s value %.2f violated threshold %.2f %s",
                         alert.getMetricName(),
                         currentValue,
                         alert.getThresholdValue(),
                         alert.getComparisonOperator());
    }

    // Calculate action priority based on deviation from threshold
    private ActionPriority calculatePriority(Double currentValue, Double threshold) {
        double deviation = Math.abs(currentValue - threshold);
        double percentDeviation = (deviation / threshold) * 100;

        if (percentDeviation > 50) {
            return ActionPriority.HIGH;
        } else if (percentDeviation > 20) {
            return ActionPriority.MEDIUM;
        } else {
            return ActionPriority.LOW;
        }
    }

    

    
}
