package com.opsplatform.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.opsplatform.backend.entity.DataSource;
import com.opsplatform.backend.service.DataSourceService;

@RestController
@RequestMapping("/api/datasources")
public class DataSourceController {

    private final DataSourceService dataSourceService;

    // Constructor-based dependency injection; Automatically provided by Spring
    public DataSourceController(DataSourceService dataSourceService) {
        this.dataSourceService = dataSourceService;
    }

    // Create new dataSource
    @PostMapping
    // ResponseEntity allows to customize the HTTP response (status code, headers, body)
    public ResponseEntity<DataSource> createDataSource( @RequestBody DataSource dataSource) {
        DataSource created = dataSourceService.createDataSource(dataSource);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Get all dataSources by GET /api/datasources
    @GetMapping
    public ResponseEntity<List<DataSource>> getAllDataSources() {
        List<DataSource> dataSources = dataSourceService.getAllDataSources();
        return ResponseEntity.ok(dataSources);
    }

    // Get dataSource by id by GET /api/datasources/{id}
    @GetMapping("/{id}")
    public ResponseEntity<DataSource> getDataSourceById(@PathVariable Long id) {
        return dataSourceService.getDataSourceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get dataSource by name by GET /api/datasources/by-name/{name}
    @GetMapping("/by-name/{name}")
    public ResponseEntity<DataSource> getDataSourceByName(@PathVariable String name) {
        return dataSourceService.getDataSourceByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update dataSource by id by PUT /api/datasources/{id}
    @PutMapping("/{id}")
    public ResponseEntity<DataSource> updateDataSource(@PathVariable Long id, @RequestBody DataSource dataSource) {
        return dataSourceService.updateDataSource(id, dataSource)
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
