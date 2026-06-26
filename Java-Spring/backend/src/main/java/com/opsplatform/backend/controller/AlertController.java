package com.opsplatform.backend.controller;


import com.opsplatform.backend.dto.alert.AlertResponse;
import com.opsplatform.backend.dto.alert.CreateAlertRequest;
import com.opsplatform.backend.service.AlertService;

import jakarta.validation.Valid;

import java.util.List;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("api/alerts")
public class AlertController {


    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    // Create a new Alert-Rule
    @PostMapping
    public ResponseEntity<AlertResponse> createAlert(@Valid @RequestBody CreateAlertRequest request) {
        AlertResponse created = alertService.createAlert(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
        
    }

    // return all alert-rules
    @GetMapping
    public ResponseEntity<List<AlertResponse>> getAllAlerts() {
        List<AlertResponse> alerts = alertService.getAllAlerts();
         
        return ResponseEntity.ok(alerts);
    }

    // returns Alert-rule from ID
    @GetMapping("/{id}")
    public ResponseEntity<AlertResponse> getAlertById(@PathVariable Long id) {
        return alertService.getAlertById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    //returns all Alerts for special Datasource
    @GetMapping("/datasource/{datasourceID}")
    public ResponseEntity<List<AlertResponse>> getAlertsByDataSource(
        @PathVariable Long dataSourceId) {
        List<AlertResponse> alerts = alertService.getAlertsByDataSource(dataSourceId);
        return ResponseEntity.ok(alerts);
    }


    // returns all active alerts
    @GetMapping("/active")
    public ResponseEntity <List<AlertResponse>> getAllActiveAlerts() {
        List<AlertResponse> alerts = alertService.getAllActiveAlerts();
        return ResponseEntity.ok(alerts);
    }

    // Activate specific alert by ID
    @PutMapping("/{id}/activate")
    public ResponseEntity<Void> activateAlert(@PathVariable Long id) {
        boolean activated = alertService.activateAlert(id);
        return activated
            ? ResponseEntity.ok().build()
            : ResponseEntity.notFound().build();
    }

    // Deactivate alert rule
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateAlert(@PathVariable Long id) {
        boolean deactivated = alertService.deactivateAlert(id);
        return deactivated
            ? ResponseEntity.ok().build()
            : ResponseEntity.notFound().build();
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
        return deleted
            ? ResponseEntity.noContent().build()
            : ResponseEntity.notFound().build();
    }


    
}
