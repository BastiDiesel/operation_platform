package com.opsplatform.backend.dto.datasource;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Response DTO for data source information
 * Includes fields such as id, name, type, status, createdAt, and updatedAt.
 * Will be used to send data source details back to the client.
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataSourceResponse {
    

    private Long id;

    private String name;

    private String type;
    
    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
