package com.opsplatform.backend.dto.datasource;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating a new data source.
 * includes necessary fields such as name, type, and configuration details.
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateDataSourceRequest {

    @NotBlank(message = "Data source name must not be blank")
    @Size(max = 100, message = "Data source name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Data source type must not be blank")
    @Size(max = 50, message = "Data source type must not exceed 50 characters")
    private String type;

    @Size(max = 20, message = "Configuration must not exceed 20 characters")
    private String status;
}