package com.opsplatform.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.opsplatform.backend.entity.Alert;
import com.opsplatform.backend.repository.AlertRepository;



@Service
@Transactional
public class AlertService {

    private static final Logger log = LoggerFactory.getLogger(AlertService.class);

    private final AlertRepository alertRepository;

    public AlertService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    // Create new alert rule; validate all obligation fields
    public Alert createAlert(Alert alert) {
        // base validation
        if (alert.getDataSourceId() == null) {
            throw new IllegalArgumentException("DataSource ID must set");
        }
        if (alert.getMetricName() == null || alert.getMetricName().trim().isEmpty()) {
            throw new IllegalArgumentException("Metric name must set");
        }
        if (alert.getThresholdValue() == null) {
            throw new IllegalArgumentException("Threshold Value muss gesetzt sein");
        }
        if (alert.getComparisonOperator() == null || alert.getComparisonOperator().trim().isEmpty()) {
            throw new IllegalArgumentException("Comparison Operator muss gesetzt sein");
        }
        if (alert.getActionType() == null || alert.getActionType().trim().isEmpty()) {
            throw new IllegalArgumentException("Action Type muss gesetzt sein");
        }

        log.info("Creating new alert for DataSource {} monitoring metric {}",
                 alert.getDataSourceId(), alert.getMetricName());
        return alertRepository.save(alert);

    }

    // returns all active alerts -> central alert method
    public List<Alert> getActiveAlerts() {
        return alertRepository.findByIsActiveTrue();
    }

    // get alle alerts für special dataSource
    public List<Alert> getAlertsForDataSource(Long dataSource) {
        return alertRepository.findByDataSourceId(dataSource);
    }

    /**
     * Gibt eine einzelne Alert anhand ID zurück.
     */
    public Optional<Alert> getAlertById(Long id) {
        return alertRepository.findById(id);
    }

        /**
     * Gibt alle Alerts zurück, aktive und inaktive.
     */
    public List<Alert> getAllAlerts() {
        return alertRepository.findAll();
    }

    // returns a single alert by ID
    public Optional<Alert> activateAlert(Long alertId) {
        return alertRepository.findById(alertId)
            .map(alert -> {
                alert.setIsActive(true);
                log.info("Activated alert {} for DataSource {}", alertId, alert.getDataSourceId());
                return alertRepository.save(alert);
            });
    }

    // deactivate a alert-rule
    public Optional<Alert> deactivateAlert(Long alertId) {
        return alertRepository.findById(alertId)
            .map(alert -> {
                alert.setIsActive(false);
                log.info("Deactivated alert {} for DataSource {}", alertId, alert.getDataSourceId());
                return alertRepository.save(alert);
            });
    }

    // update last evaluatet timestamp -> call by evaluated-service after testing
    public void updateLastEvaluated(Long alertId) {
        alertRepository.findById(alertId).ifPresent(alert -> {
            alert.setLastEvaluatedAt(LocalDateTime.now());
            alertRepository.save(alert);
        });
    }

    // incerment triggerCount from alert. called by create new action
    public void incrementTriggeredCount(Long alertId) {
        alertRepository.findById(alertId).ifPresent(alert -> {
            Integer currentCount = alert.getTriggeredCount();
            alert.setTriggeredCount(currentCount != null ? currentCount + 1 : 1);
            log.info("Alert {} triggered, new count: {}", alertId, alert.getTriggeredCount());
            alertRepository.save(alert);
        });
    }

    // Delete rule
    public boolean deleteAlert(Long id) {
        if (alertRepository.existsById(id)) {
            alertRepository.deleteById(id);
            log.info("Deleted alert {}", id);
            return true;
        }
        return false;
    }

    
}
