package com.opsplatform.backend.dto.machinedata;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for responding with MachineData details.
 * Includes all relevant fields.
 * DataSource will refer as Id, not as nested object.
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MachineDataResponse {
    private Long id;

    private Long dataSourceId;

    private String metricName;

    private Double metricValue;

    private String unit;

    private LocalDateTime timestamp;

    private LocalDateTime createdAt;
}
