package com.opsplatform.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.opsplatform.backend.dto.datasource.CreateDataSourceRequest;
import com.opsplatform.backend.dto.datasource.DataSourceResponse;
import com.opsplatform.backend.dto.datasource.UpdateDataSourceRequest;
import com.opsplatform.backend.service.DataSourceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/datasources")
public class DataSourceController {

    private final DataSourceService dataSourceService;

    // Constructor-based dependency injection; Automatically provided by Spring
    public DataSourceController(DataSourceService dataSourceService) {
        this.dataSourceService = dataSourceService;
    }

    /**
     * Create a new DataSource by POST /api/datasources
     * @param request: DTO with data for the new DataSource
     * @return Response DTO with created DataSource details including generated ID
    */
    @PostMapping
    // ResponseEntity allows to customize the HTTP response (status code, headers, body)
    public ResponseEntity<DataSourceResponse> createDataSource(@Valid @RequestBody CreateDataSourceRequest request) {
        DataSourceResponse created = dataSourceService.createDataSource(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Get all dataSources by GET /api/datasources
    // @return List of all DataSources as Response DTOs
    @GetMapping
    public ResponseEntity<List<DataSourceResponse>> getAllDataSources() {
        List<DataSourceResponse> dataSources = dataSourceService.getAllDataSources();
        return ResponseEntity.ok(dataSources);
    }

    /** Get dataSource by id by GET /api/datasources/{id}
     * @param id ID of the DataSource
     * @return Response DTO if found, 404 Not Found otherwise
    */
    @GetMapping("/{id}")
    public ResponseEntity<DataSourceResponse> getDataSourceById(@PathVariable Long id) {
        return dataSourceService.getDataSourceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get dataSource by name by GET /api/datasources/by-name/{name}
    // @param ans @return like getDataSourceById
    @GetMapping("/by-name/{name}")
    public ResponseEntity<DataSourceResponse> getDataSourceByName(@PathVariable String name) {
        return dataSourceService.getDataSourceByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Update dataSource by id by PUT /api/datasources/{id}
     * @param id ID of the DataSource to update
     * @param request DTO with updated data
     * @return Response DTO if update successful, 404 Not Found otherwise
    */    
    @PutMapping("/{id}")
    public ResponseEntity<DataSourceResponse> updateDataSource(@PathVariable Long id, @RequestBody UpdateDataSourceRequest request) {
        return dataSourceService.updateDataSource(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Delete dataSource by id by DELETE /api/datasources/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDataSource(@PathVariable Long id) {
        boolean deleted = dataSourceService.deleteDataSource(id);
        return deleted
            ? ResponseEntity.noContent().build() 
            : ResponseEntity.notFound().build();
    }

    
    
}
