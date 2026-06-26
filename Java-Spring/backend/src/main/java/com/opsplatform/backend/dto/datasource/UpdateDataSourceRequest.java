package com.opsplatform.backend.dto.datasource;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateDataSourceRequest {

    @NotBlank(message = "Data source name must not be blank")
    @Size(max = 100, message = "Data source name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Data source type must not be blank")
    @Size(max = 50, message = "Data source type must not exceed 50")
    private String type;

    @Size(max = 20, message = "Status must not exceed 20 characters")
    private String status;
    
}
