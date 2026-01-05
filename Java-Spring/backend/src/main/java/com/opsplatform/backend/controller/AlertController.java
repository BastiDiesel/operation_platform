package com.opsplatform.backend.controller;


import com.opsplatform.backend.entity.Alert;
import com.opsplatform.backend.service.AlertService;

import jakarta.validation.Valid;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("api/alerts")
public class AlertController {

    private static final Logger log = LoggerFactory.getLogger(AlertController.class);

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    // POST, API, ALERTS create a new alert rule
    //Request Body must contain at least dataSourceId, metricName, thresholdValue, comparisonOperator and actionType.
    @PostMapping
    public ResponseEntity<Alert> createAlert(@Valid @RequestBody Alert alert) {
        try {
            Alert created = alertService.createAlert(alert);
            log.info("Created alert with ID {} for DataSource {}", created.getId(), created.getDataSourceId());
            return ResponseEntity.status(HttpStatus.CREATED).body(created);

        } catch (IllegalArgumentException e) {
            log.error("Validation failed when creating alert: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    // return all alerts
    @GetMapping
    public ResponseEntity<List<Alert>> getAllAlerts(
            @RequestParam(required = false, defaultValue = "false") boolean includeInactive) {
        List<Alert> alerts;
        if (includeInactive) {
            // All alerts inkl. inactive
            alerts = alertService.getAllAlerts();
            log.debug("Retrieved all alerts including inactive, count: {}", alerts.size());
        } else {
            // just active alerts
            alerts = alertService.getActiveAlerts();
            log.debug("Retrieved {} active alerts", alerts.size());
        }
        return ResponseEntity.ok(alerts);
    }

    // returns ID-Specific Alert
    @GetMapping("/{id}")
    public ResponseEntity<Alert> getAlertByIdEntity(@PathVariable Long id) {
        return alertService.getAlertById(id)
            .map(alert -> {
                log.debug("null", id);
                return ResponseEntity.ok(alert);
            })
            .orElseGet(() -> {
                log.warn("Alert with ID {} not found", id);
                return ResponseEntity.notFound().build();
            });
    }

    //returns all Alerts for special Datasource
    @GetMapping("/datasource/{datasourceID}")
    public ResponseEntity<List<Alert>> getAlertsForDataSource(@PathVariable Long datasourceID) {
        List<Alert> alerts = alertService.getAlertsForDataSource(datasourceID);
        log.debug("Retrieved {} alerts for DataSource {}", alerts.size(), datasourceID);
        return ResponseEntity.ok(alerts);
    }

    // Aktivate specific alert by ID
    @PutMapping("/{id}/activate")
    public ResponseEntity<Alert> activateAlert(@PathVariable Long id) {
        return alertService.activateAlert(id)
            .map(alert -> {
                log.info("Activated alert {}", id, alert.getDataSourceId());
                return ResponseEntity.ok(alert);
            })
            .orElseGet(() -> {
                log.warn("Cannot actvate alert {}: not foung", id);
                return ResponseEntity.notFound().build();
            });
    }

    // Deactivate specific alert by ID
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Alert> deactivateAlert(@PathVariable Long id) {
        return alertService.deactivateAlert(id)
            .map(alert -> {
                log.info("Deactivated alert {}", id);
                return ResponseEntity.ok(alert);
            })
            .orElseGet(() -> {
                log.warn("Cannot deactivate alert {}: not found", id);
                return ResponseEntity.notFound().build();
            });
    }

    /**
     * DELETE /api/alerts/{id}
     * Löscht eine Alert-Regel.
     * 
     * @param id Die Alert-ID
     * @return ResponseEntity mit Status 204 NO CONTENT wenn erfolgreich, oder 404 NOT FOUND
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlert(@PathVariable Long id) {
        boolean deleted = alertService.deleteAlert(id);
        if (deleted) {
            log.info("Deleted alert {}", id);
            return ResponseEntity.noContent().build();
        } else {
            log.warn("Cannot delete alert {}: not found", id);
            return ResponseEntity.notFound().build();
        }
    }


    
}
