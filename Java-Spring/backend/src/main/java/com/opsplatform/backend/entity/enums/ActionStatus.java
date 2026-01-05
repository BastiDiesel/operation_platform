package com.opsplatform.backend.entity.enums;

/**
 * Repräsentiert den Lebenszyklus-Status einer Action.
 * 
 * Der Status folgt einem definierten Workflow:
 * PROPOSED -> APPROVED oder REJECTED
 * APPROVED -> EXECUTING
 * EXECUTING -> EXECUTED oder FAILED
 * 
 * Einmal in REJECTED, EXECUTED oder FAILED kann der Status nicht mehr geändert werden.
 */

public enum ActionStatus {

    // Action geted proposed and waits for approval
    PROPOSED,

    // Action has been approved and is ready for execution
    APPROVED,

    // Action has been rejected and will not be executed
    REJECTED,

    // Action is currently being executed
    EXECUTING,

    // Action has been successfully executed
    EXECUTED,

    // Action execution failed
    FAILED
    
}
