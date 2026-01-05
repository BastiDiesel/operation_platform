package com.opsplatform.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import com.opsplatform.backend.entity.Action;
import com.opsplatform.backend.entity.enums.ActionStatus;
import com.opsplatform.backend.service.ActionService;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


// This Controller exposed all Action-Operations via REST API and implements the complete Action-Workflow

@RestController
@RequestMapping("/api/actions")
public class ActionController {

    private static final Logger log = LoggerFactory.getLogger(ActionController.class);

    private final ActionService actionService;

    public ActionController(ActionService actionService) {
        this.actionService = actionService;
    }


    // Endpoint to propose a new Action with status "PROPOSED"
    @PostMapping
    public ResponseEntity<Action> createAction(@Valid @RequestBody Action action) {
        try {
            Action created = actionService.proposeAction(action);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            log.error("Validation failed when creating action: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }


    // Endpoint to get all Actions, optionally filtered by status
    @GetMapping
    public ResponseEntity<List<Action>> getAllActions(
        @RequestParam(required = false) ActionStatus status) {
        List<Action> actions;
        if (status != null) {
            actions = actionService.getActionsByStatus(status);
        } else {
            // If no status filter is provided, return all pending-actions
            actions = actionService.getPendingActions();
        }
        return ResponseEntity.ok(actions);
    }

    // Endpoint to get a specific Action by ID
    @GetMapping("/{id}")
    public ResponseEntity<Action> getActionById(@PathVariable Long id) {
        return actionService.getActionById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // Endüoint to pending with status "Proposed", sort by priority
    // Main endpoint for action approval dashboard
    @GetMapping("/pending")
    public ResponseEntity<List<Action>> getPendingActions() {
        List<Action> actions = actionService.getPendingActions();
        return ResponseEntity.ok(actions);
    }

    // Return all actions for a specific DataSource
    @GetMapping("datasource/{dataSourceId}")
    public ResponseEntity<List<Action>> getActionsForDataSource(@PathVariable Long dataSourceId) {
        List<Action> actions = actionService.getActionsForDataSource(dataSourceId);
        return ResponseEntity.ok(actions);
    }

    // return statistics about actions per status
    @GetMapping("/statistics")
    public ResponseEntity<Map<ActionStatus, Long>> getActionStatistics() {
        Map<ActionStatus, Long> stats = actionService.getActionStatistics();
        return ResponseEntity.ok(stats);
    }

    // approve a proposed action. In optional request-body the approver-id can be provided
    @PutMapping("/{id}/approve")
    public ResponseEntity<Action> approveAction(
        @PathVariable Long id,
        @RequestBody(required = false) Map<String, Object> requestBody) {
            try {
                Long approvedBy = null;
                if (requestBody != null && requestBody.containsKey("approvedBy")) {
                    approvedBy = ((Number) requestBody.get("approvedBy")).longValue();
            }
                return actionService.approveAction(id, approvedBy)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
            } catch (IllegalStateException e) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }

    }

    // reject a proposed action. In optional request-body the reject-reason and rejector-id can be provided
    @PutMapping("/{id}/reject")
    public ResponseEntity<Action> rejectAction(
        @PathVariable Long id,
        @RequestBody(required = false) Map<String, Object> requestBody) {
            try {
                String rejectReason = null;
                Long rejectedBy = null;
                
                if (requestBody != null) {
                    if (requestBody.containsKey("rejectReason")) {
                        rejectReason = (String) requestBody.get("rejectReason");
                    }
                    if (requestBody.containsKey("rejectedBy")) {
                        rejectedBy = ((Number) requestBody.get("rejectedBy")).longValue();
                    }
                }
                return actionService.rejectAction(id, rejectReason, rejectedBy)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
            } catch (IllegalStateException e) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }

    }

    // Execute an approved action
    @PutMapping("/{id}/execute")
    public ResponseEntity<Action> executeAction(@PathVariable Long id) {
        try {
            return actionService.executeAction(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    // marks an running action as executed/completed, with optional execution results
    @PutMapping("/{id}/complete")
    public ResponseEntity<Action> completeAction(
            @PathVariable Long id,
            @RequestBody Map<String, Object> executionAction) {
        try {
            return actionService.markActionExecuted(id, executionAction)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
            
        } 

    }

    // marks an running action as failed, with failure reason
    @PutMapping("/{id}/fail")
    public ResponseEntity<Action> failAction(
            @PathVariable Long id,
            @RequestBody Map<String, Object> requestBody) {
        try {
            String failureReason = (String) requestBody.get("failureReason");
            return actionService.markActionFailed(id, failureReason)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    // Delete an action by ID. Just for cleanup/testing purposes
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAction(@PathVariable Long id) {
        boolean deleted = actionService.deleteAction(id);
        return deleted
            ? ResponseEntity.noContent().build()
            : ResponseEntity.notFound().build();
    }
               
}
