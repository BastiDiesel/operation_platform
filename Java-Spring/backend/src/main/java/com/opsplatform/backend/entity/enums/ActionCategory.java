package com.opsplatform.backend.entity.enums;

/**
 * Kategorisiert Aktionen nach ihrer Natur.
 * 
 * TECHNICAL: Aktionen die direkt technische Systeme betreffen wie
 *            Maschinenparameter anpassen oder Prozesse neu starten.
 * 
 * ORGANIZATIONAL: Aktionen die organisatorische Prozesse betreffen wie
 *                 Wartung planen oder Personal benachrichtigen.
 * 
 * COMBINED: Aktionen die sowohl technische als auch organisatorische
 *           Komponenten haben, typischerweise komplexe Workflows.
 */

public enum ActionCategory {    //Don't forget: ENUM, not Class
    
    TECHNICAL,
    ORGANIZATIONAL,
    COMBINED
}
