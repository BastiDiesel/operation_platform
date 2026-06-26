package com.opsplatform.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.opsplatform.backend.dto.action.ActionResponse;
import com.opsplatform.backend.dto.action.CreateActionRequest;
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
    public ResponseEntity<ActionResponse> createAction(@Valid @RequestBody CreateActionRequest request) {
        try {
            ActionResponse created = actionService.createAction(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            log.error("Validation failed when creating action: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }


    // Endpoint to get all Actions, optionally filtered by status
    @GetMapping
    public ResponseEntity<List<ActionResponse>> getAllActions(
        @RequestParam(required = false) ActionStatus status) {
        List<ActionResponse> actions;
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
    public ResponseEntity<ActionResponse> getActionById(@PathVariable Long id) {
        return actionService.getActionById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // Endüoint to pending with status "Proposed", sort by priority
    // Main endpoint for action approval dashboard
    @GetMapping("/pending")
    public ResponseEntity<List<ActionResponse>> getPendingActions() {
        List<ActionResponse> actions = actionService.getPendingActions();
        return ResponseEntity.ok(actions);
    }

    // Return all actions for a specific DataSource
    @GetMapping("datasource/{dataSourceId}")
    public ResponseEntity<List<ActionResponse>> getActionsForDataSource(@PathVariable Long dataSourceId) {
        List<ActionResponse> actions = actionService.getActionsForDataSource(dataSourceId);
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
    public ResponseEntity<ActionResponse> approveAction(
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
                // status conflict
                log.warn("Approval conflict for action {}: {}", id, e.getMessage());
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }

    }

    // reject a proposed action. In optional request-body the reject-reason and rejector-id can be provided
    @PutMapping("/{id}/reject")
    public ResponseEntity<ActionResponse> rejectAction(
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
                // status conflct: Action is not in "PROPOSED" status and cannot be rejected
                log.warn("Rejection conflict for action {}: {}", id, e.getMessage());
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }

    }

    // Execute an approved action: status change from approved to executing.
    @PutMapping("/{id}/execute")
    public ResponseEntity<ActionResponse> executeAction(@PathVariable Long id) {
        try {
            return actionService.executeAction(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
        } catch (IllegalStateException e) {
            // status conflict: Action is not in "APPROVED" status and cannot be executed
            log.warn("Execution conflict for action {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    // marks an running action as executed/completed, with optional execution results
    @PutMapping("/{id}/complete")
    public ResponseEntity<ActionResponse> completeAction(
            @PathVariable Long id,
            @RequestBody Map<String, Object> executionAction) {
        try {
            return actionService.markActionExecuted(id, executionAction)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
        } catch (IllegalStateException e) {
            // status conflict: Action is not in "EXECUTING" status and cannot be marked as completed
            log.warn("Completion conflict for action {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
            
        } 

    }

    // marks an running action as failed, with failure reason
    @PutMapping("/{id}/fail")
    public ResponseEntity<ActionResponse> failAction(
            @PathVariable Long id,
            @RequestBody Map<String, Object> requestBody) {
        try {
            String failureReason = (String) requestBody.get("failureReason");
            return actionService.markActionFailed(id, failureReason)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
        } catch (IllegalStateException e) {
            // status conflict: Action is not in "EXECUTING" status and cannot be marked as failed
            log.warn("Failure conflict for action {}: {}", id, e.getMessage());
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
