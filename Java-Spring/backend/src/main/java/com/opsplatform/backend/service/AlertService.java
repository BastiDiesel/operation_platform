package com.opsplatform.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.opsplatform.backend.dto.alert.AlertResponse;
import com.opsplatform.backend.dto.alert.CreateAlertRequest;
import com.opsplatform.backend.entity.Alert;
import com.opsplatform.backend.mapper.AlertMapper;
import com.opsplatform.backend.repository.AlertRepository;

import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
@Transactional
public class AlertService {

    

    private final AlertRepository alertRepository;
    private final AlertMapper alertMapper;

    public AlertService(AlertRepository alertRepository, AlertMapper alertMapper) {
        this.alertRepository = alertRepository;
        this.alertMapper = alertMapper;
    }

    // Create new alert rule; set inactive by default, activate by separate endpoint
    public AlertResponse createAlert(CreateAlertRequest request) {
        // Request DTO to Entity
        Alert entity = alertMapper.toEntity(request);

        // Default-Value for isActive if null
        if (entity.getIsActive() == null) {
            entity.setIsActive(true);
        }

        // triggeredCount to null initialise
        entity.setTriggeredCount(0);

        log.info("Creating new alert for DataSource {} monitoring metric {}",
                 entity.getDataSourceId(), entity.getMetricName());
        
        // save entity to DB
        Alert saved = alertRepository.save(entity);

        // saved entity to Response DTO
        return alertMapper.toResponse(saved);

    }

    // returns all alert rules
    public List<AlertResponse> getAllAlerts() {
        List<Alert> entites = alertRepository.findAll();

        // all entities to response DTOs
        return entites.stream()
                     .map(alertMapper::toResponse)
                     .collect(Collectors.toList()); // warum collect und Collectors?
    }

    // returns a single alert by ID
    public Optional<AlertResponse> getAlertById(Long id) {
        return alertRepository.findById(id)
            .map(alertMapper::toResponse);
    }

    // returns all alert rules for a specific data source
    public List<AlertResponse> getAlertsByDataSource(Long dataSourceId) {
        List<Alert> entites = alertRepository.findByDataSourceId(dataSourceId);

        // all entities to response DTOs
        return entites.stream()
                     .map(alertMapper::toResponse)
                     .collect(Collectors.toList());
    }

     // returns all active alert rules
     public List<AlertResponse> getAllActiveAlerts() {
        List<Alert> entites = alertRepository.findByIsActiveTrue();

        return entites.stream()
                     .map(alertMapper::toResponse)
                     .collect(Collectors.toList());
    }

    // returns a single alert by ID
    public boolean activateAlert(Long id) {
        Optional<Alert> alertOpt = alertRepository.findById(id);
        if (alertOpt.isPresent()) {
            Alert alert = alertOpt.get();
            alert.setIsActive(true);
            alertRepository.save(alert);
            log.info("Alert {} activated {}", id);
            return true;
        }
        log.warn("Alert {} not found for activation", id);
        return false;
    }

    // deactivate a alert-rule, set alert to false
    public boolean deactivateAlert(Long id) {
        Optional<Alert> alertOpt = alertRepository.findById(id);
        if (alertOpt.isPresent()) {
            Alert alert = alertOpt.get();
            alert.setIsActive(false);
            alertRepository.save(alert);
            log.info("Alert {} deactivated {}", id);
            return true;
        }
        log.warn("Cannot deactivate alert {}: not found", id);
        return false;
    }

    // update last evaluatet timestamp -> call by evaluated-service after testing
    public void updateLastEvaluated(Long id) {
        Optional<Alert> alertOpt = alertRepository.findById(id);
        if (alertOpt.isPresent()) {
            Alert alert = alertOpt.get();
            alert.setLastEvaluatedAt(LocalDateTime.now());
            alertRepository.save(alert);
            log.debug("Updated lastEvaluatedAt for alert {}", id);
        } else {
            log.warn("Cannot update lastEvaluatedAt for alert {}: not found", id);
        }
    }

    // incerment triggerCount from alert -> call by evaluated-service after testing
    public void incrementTriggeredCount(Long id) {
        Optional<Alert> alertOpt = alertRepository.findById(id);
        if (alertOpt.isPresent()) {
            Alert alert = alertOpt.get();
            Integer currentCount = alert.getTriggeredCount();
            alert.setTriggeredCount(currentCount != null ? currentCount + 1 : 1);
            alertRepository.save(alert);
            log.debug("Incremented triggeredCount for alert {} to {}", id, alert.getTriggeredCount());
        } else {
            log.warn("Cannot increment triggeredCount for alert {}: not found", id);
        }
    }

    // Delete rule
    public boolean deleteAlert(Long id) {
        if (alertRepository.existsById(id)) {
            alertRepository.deleteById(id);
            log.info("Deleted alert {}", id);
            return true;
        }
        log.warn("Cannot delete alert {}: not found", id);
        return false;
    }

    
}
