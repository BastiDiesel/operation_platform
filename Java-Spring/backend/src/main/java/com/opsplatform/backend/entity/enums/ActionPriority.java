package com.opsplatform.backend.entity.enums;

/**
 * Definiert die Dringlichkeit einer Action für Priorisierung.
 * 
 * Die Priorität hilft Operations-Teams zu entscheiden welche Actions
 * zuerst behandelt werden sollten wenn mehrere pending sind.
 */

public enum ActionPriority {

    // Low priority, can be scheduled flexibly
    LOW,

    // Medium priority, should be addressed in normal workflow
    MEDIUM,

    // High priority, needs prompt attention
    HIGH,

    // Critical priority, requires immediate action
    CRITICAL
    
}
