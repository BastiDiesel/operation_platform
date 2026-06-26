package com.opsplatform.backend.dto.machinedata;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating new MachineData entries.
 * dataSourceId refers to the associated DataSource.
 * Timestamp is optionally set by the server.
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateMachineDataRequest {

    @NotNull(message = "dataSourceId must not be null")
    private Long dataSourceId;

    @NotBlank(message = "metricName must not be blank")
    @Size(max = 255, message = "metricName must not exceed 255 characters")
    private String metricName;

    @NotNull(message = "metricValue must not be null")
    private Double metricValue;

    @Size(max = 50, message = "unit must not exceed 50 characters")
    private String unit;

    private LocalDateTime timestamp; // Optional; if null, server sets current time
    
}
