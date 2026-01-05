package com.opsplatform.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.opsplatform.backend.entity.Action;
import com.opsplatform.backend.entity.enums.ActionStatus;
import com.opsplatform.backend.repository.ActionRepository;

/**
 * Service für Action-Management mit Status-Übergangs-Validierung.
 * 
 * Dieser Service enforced die Business-Rules für den Action-Lifecycle:
 * - PROPOSED kann zu APPROVED oder REJECTED werden
 * - APPROVED kann zu EXECUTING werden
 * - EXECUTING kann zu EXECUTED oder FAILED werden
 * - Terminal-Status (REJECTED, EXECUTED, FAILED) können nicht geändert werden
 */


 @Service
 @Transactional
public class ActionService {

    private final ActionRepository actionRepository;

    // Constructor-based dependency injection
    public ActionService(ActionRepository actionRepository) {
        this.actionRepository = actionRepository;
    }

    // Propose a new action and validate required fields
    public Action proposeAction(Action action) {
        // Staus getting automatically set to PROPOSED through @PrePersist in Entity if not set

        // Validation of required fields
        if (action.getActionCategory() == null) {
            throw new IllegalArgumentException("ActionCategory must be set.");
        }
        if (action.getActionType() == null || action.getActionType().trim().isEmpty()) {
            throw new IllegalArgumentException("ActionType must be set.");
        }
        if (action.getDescription() == null || action.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Description must be set.");
        }

        return actionRepository.save(action);
    }

    // Approve a proposed action
    public Optional<Action> approveAction(Long actionId, Long approvedBy) {
        return actionRepository.findById(actionId)
            .map(action -> {

                if (action.getStatus() != ActionStatus.PROPOSED) {
                    throw new IllegalStateException(
                        "Action can just get approved if Status PROPOSED" +
                        " Current Status: " + action.getStatus()
                    );
                }

                // Status transition
                action.setStatus(ActionStatus.APPROVED);
                action.setApprovedAt(LocalDateTime.now());
                action.setApprovedBy(approvedBy);

                return actionRepository.save(action);
            });
        
    }

    // Reject a proposed action
    public Optional<Action> rejectAction(Long actionId, String rejectedReason, Long rejectedBy) {
        return actionRepository.findById(actionId)
            .map(action -> {

                if (action.getStatus() != ActionStatus.PROPOSED) {
                    throw new IllegalStateException(
                        "Action can just get rejected if Status PROPOSED" +
                        " Current Status: " + action.getStatus()
                    );
                }

                // Status transition
                action.setStatus(ActionStatus.REJECTED);
                action.setApprovedAt(LocalDateTime.now());
                action.setApprovedBy(rejectedBy);
                
                // optinal: save rejection reason in failureReason field
                // (could create a separate field if needed)
                if (rejectedReason != null && !rejectedReason.trim().isEmpty()) {
                    action.setFailureReason(rejectedReason);
                }

                return actionRepository.save(action);
            });
        
    }


    // Execute an approved action. Set status to EXECUTING
    public Optional<Action> executeAction(Long actionId) {
        return actionRepository.findById(actionId)
            .map(action -> {

                if (action.getStatus() != ActionStatus.APPROVED) {
                    throw new IllegalStateException(
                        "Action can just get executed if Status APPROVED" +
                        " Current Status: " + action.getStatus()
                    );
                }

                // Status transition
                action.setStatus(ActionStatus.EXECUTING);
                action.setExecutedAt(LocalDateTime.now());

                // TODO: Hier würde die tatsächliche Execution-Logik kommen
                // Für jetzt simulieren wir erfolgreiche Ausführung
                // In Produktion würde hier ein Execution-Service aufgerufen werden

                return actionRepository.save(action);
            });
        }

        // Mark an running action as executed successfully
        public Optional<Action> markActionExecuted(Long actionId, java.util.Map<String, Object> executionResult) {
            return actionRepository.findById(actionId)
                .map(action -> {

                    if (action.getStatus() != ActionStatus.EXECUTING) {
                        throw new IllegalStateException(
                            "Action can just get marked as EXECUTED if Status EXECUTING" +
                            " Current Status: " + action.getStatus()
                        );
                    }

                    // Status transition
                    action.setStatus(ActionStatus.EXECUTED);
                    action.setExecutionResult(executionResult);
                        // executedAt is already set by executeAction()

                    return actionRepository.save(action);
                });
        }

    // Mark an running action as failed
    public Optional<Action> markActionFailed(Long actionId, String failureReason) {
        return actionRepository.findById(actionId)
            .map(action -> {

                if (action.getStatus() != ActionStatus.EXECUTING) {
                    throw new IllegalStateException(
                        "Action can just get marked as FAILED if Status EXECUTING" +
                        " Current Status: " + action.getStatus()
                    );
                }

                // Status transition
                action.setStatus(ActionStatus.FAILED);
                action.setFailureReason(failureReason);
                    // executedAt is already set by executeAction()

                return actionRepository.save(action);
            });
    }


    // Additional methods for retrieving and managing actions can be added here


    // New method to get actions by status
    public List<Action> getActionsByStatus(ActionStatus status) {
        return actionRepository.findByStatus(status);
    } 

    // New method to get all pending (PROPOSED) actions, ordered by priority
    // main-method fpr action-dashboard
    public List<Action> getPendingActions() {
        return actionRepository.findByStatusOrderByPriorityDescProposedAtAsc(ActionStatus.PROPOSED);
    }

    // New method to get actions by related DataSource ID
    public List<Action> getActionsForDataSource(Long dataSourceId) {
        return actionRepository.findByRelatedDataSourceId(dataSourceId);
    }

    // New method to get action by ID 
    public Optional<Action> getActionById(Long id) {
        return actionRepository.findById(id);
    }

    //  New method to get action statistics by action-status
    public java.util.Map<ActionStatus, Long> getActionStatistics() {
        java.util.Map<ActionStatus, Long> stats = new java.util.HashMap<>();
        for (ActionStatus status : ActionStatus.values()) {
            long count = actionRepository.countByStatus(status);
            stats.put(status, count);
        }
        return stats;
    }

    // Delete an action by ID
    // Better just use for testing or admin purposes
    public boolean deleteAction(Long id) {
        if (actionRepository.existsById(id)) {
            actionRepository.deleteById(id);
            return true;
        }
            
        return false;
    }
    
}
