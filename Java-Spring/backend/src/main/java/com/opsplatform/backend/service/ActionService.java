package com.opsplatform.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.opsplatform.backend.dto.action.ActionResponse;
import com.opsplatform.backend.dto.action.CreateActionRequest;
import com.opsplatform.backend.entity.Action;
import com.opsplatform.backend.entity.enums.ActionStatus;
import com.opsplatform.backend.mapper.ActionMapper;
import com.opsplatform.backend.repository.ActionRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Service for Action operations.
 * works with dtos outside of service layer, but inside service layer we work with Action entity
 */

 @Slf4j
 @Service
 @Transactional
public class ActionService {

    private final ActionRepository actionRepository;
    private final ActionMapper actionMapper;

    // Constructor-based dependency injection
    public ActionService(ActionRepository actionRepository, ActionMapper actionMapper) {
        this.actionRepository = actionRepository;
        this.actionMapper = actionMapper;
    }

    // create a new action and set status to PROPOSED und priority to medium by default
    public ActionResponse createAction(CreateActionRequest request) {

        // Request DTO to Entity
        Action entity = actionMapper.toEntity(request);

        log.info("Creating new action of type '{}' with category {}",
            entity.getActionType(), entity.getActionCategory());

        // Save entity (DB generate ID, PrePerstist set defaults and Timestamps)
        Action saved = actionRepository.save(entity);

        log.info("Created action {} with status {}", saved.getId(), saved.getStatus());
        
        // mapping entity to response dto and return
        return actionMapper.toResponse(saved);
    }



    

    // Approve a proposed action
    public Optional<ActionResponse> approveAction(Long actionId, Long approvedBy) {
        return actionRepository.findById(actionId)
                .map(action -> {
                    // Validierung: Action muss PROPOSED sein
                    if (action.getStatus() != ActionStatus.PROPOSED) {
                        log.warn("Cannot approve action {}: invalid status {}. Expected PROPOSED",
                                actionId, action.getStatus());
                        throw new IllegalStateException(
                                "Action can just get approved if Status PROPOSED. " +
                                "Current Status: " + action.getStatus());
                    }

                    // Status-Übergang durchführen
                    action.setStatus(ActionStatus.APPROVED);
                    action.setApprovedAt(LocalDateTime.now());
                    action.setApprovedBy(approvedBy);

                    Action saved = actionRepository.save(action);
                    log.info("Action {} approved by user/system {}", actionId, approvedBy);
                    
                    // Gespeicherte Entity zu Response DTO mappen und zurückgeben
                    return actionMapper.toResponse(saved);
                });
        
    }

    // Reject a proposed action
    public Optional<ActionResponse> rejectAction(Long actionId, String rejectedReason, Long rejectedBy) {
        return actionRepository.findById(actionId)
            .map(action -> {

                if (action.getStatus() != ActionStatus.PROPOSED) {
                    log.warn("Cannot reject action {}: invalid status {}. Expected PROPOSED",
                                actionId, action.getStatus());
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

                Action saved = actionRepository.save(action);

                return actionMapper.toResponse(saved);
            });
        
    }


    // Execute an approved action. Set status to IN_Progress
    // Validate action-status to APPROVED
    public Optional<ActionResponse> executeAction(Long actionId) {

        return actionRepository.findById(actionId)
                .map(action -> {
                    // Validierung: Action muss APPROVED sein
                    if (action.getStatus() != ActionStatus.APPROVED) {
                        log.warn("Cannot execute action {}: invalid status {}. Expected APPROVED",
                                actionId, action.getStatus());
                        throw new IllegalStateException(
                                "Action can just get executed if Status APPROVED. " +
                                "Current Status: " + action.getStatus());
                    }

                    // Status-Übergang zu EXECUTING durchführen
                    action.setStatus(ActionStatus.EXECUTING);
                    action.setExecutedAt(LocalDateTime.now());

                    Action saved = actionRepository.save(action);
                    log.info("Action {} execution started", actionId);
                    
                    // Gespeicherte Entity zu Response DTO mappen und zurückgeben
                    return actionMapper.toResponse(saved);
                });
    }

        // Mark an running action as executed successfully
        public Optional<ActionResponse> markActionExecuted(Long actionId, Map<String, Object> executionResult) {
            return actionRepository.findById(actionId)
                .map(action -> {

                    if (action.getStatus() != ActionStatus.EXECUTING) {
                        log.warn("Cannot mark action {} as EXECUTED: invalid status {}. Expected EXECUTING",
                                actionId, action.getStatus());
                        throw new IllegalStateException(
                            "Action can just get marked as EXECUTED if Status EXECUTING" +
                            " Current Status: " + action.getStatus()
                        );
                    }

                    // Status transition
                    action.setStatus(ActionStatus.EXECUTED);
                    action.setExecutionResult(executionResult);
                        // executedAt is already set by executeAction()

                    Action saved = actionRepository.save(action);

                    return actionMapper.toResponse(saved);
                });
        }

    // Mark an running action as failed
    public Optional<ActionResponse> markActionFailed(Long actionId, String failureReason) {
        return actionRepository.findById(actionId)
            .map(action -> {

                if (action.getStatus() != ActionStatus.EXECUTING) {
                    log.warn("Cannot mark action {} as FAILED: invalid status {}. Expected EXECUTING",
                                actionId, action.getStatus());
                    throw new IllegalStateException(
                        "Action can just get marked as FAILED if Status EXECUTING" +
                        " Current Status: " + action.getStatus()
                    );
                }

                // Status transition
                action.setStatus(ActionStatus.FAILED);
                action.setFailureReason(failureReason);
                    // executedAt is already set by executeAction()

                Action saved = actionRepository.save(action);
                
                return actionMapper.toResponse(saved);
            });
    }


    // Additional methods for retrieving and managing actions can be added here

    // New method to get actions by status
    public List<ActionResponse> getActionsByStatus(ActionStatus status) {
        List<Action> entities = actionRepository.findByStatus(status);

        log.debug("Found {} actions with status {}", entities.size(), status);
        
        return entities.stream()
            .map(actionMapper::toResponse)
            .collect(Collectors.toList());
    } 

    // New method to get action by ID 
    public Optional<ActionResponse> getActionById(Long id) {
        return actionRepository.findById(id)
            .map(actionMapper::toResponse);
    }
    

    // New method to get all pending (PROPOSED) actions, ordered by priority
    // main-method fpr action-dashboard
    public List<ActionResponse> getPendingActions() {
        List<Action> entities = actionRepository.findByStatusOrderByPriorityDescProposedAtAsc(ActionStatus.PROPOSED);

        log.debug("Found {} pending actions", entities.size());

        return entities.stream()
        .map(actionMapper::toResponse)
        .collect(Collectors.toList());
    }

    // New method to get actions by related DataSource ID
    public List<ActionResponse> getActionsForDataSource(Long dataSourceId) {
        List<Action> entities = actionRepository.findByRelatedDataSourceId(dataSourceId);

        log.debug("Found {} actions for DataSource {}", entities.size(), dataSourceId);

        return entities.stream()
        .map(actionMapper::toResponse)
        .collect(Collectors.toList());
    }

    

    //  New method to get action statistics by action-status
    public Map<ActionStatus, Long> getActionStatistics() {
        Map<ActionStatus, Long> stats = new java.util.HashMap<>();
        for (ActionStatus status : ActionStatus.values()) {
            long count = actionRepository.countByStatus(status);
            stats.put(status, count);
        }

        log.debug("Action statistics: {}", stats);

        return stats;
    }

    // Delete an action by ID
    // Better just use for testing or admin purposes
    public boolean deleteAction(Long id) {
        if (actionRepository.existsById(id)) {
            actionRepository.deleteById(id);
            return true;
        }
        
        log.warn("Cannot delete action {}: not found", id);
        return false;
    }
    
}
