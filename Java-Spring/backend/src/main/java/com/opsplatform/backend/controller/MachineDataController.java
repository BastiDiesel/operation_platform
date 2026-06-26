package com.opsplatform.backend.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.opsplatform.backend.dto.machinedata.CreateMachineDataRequest;
import com.opsplatform.backend.dto.machinedata.MachineDataResponse;
import com.opsplatform.backend.service.MachineDataService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/machinedata")
public class MachineDataController {
    
    private final MachineDataService machineDataService;

    public MachineDataController(MachineDataService machineDataService) {
        this.machineDataService = machineDataService;
    }
    // Endpoint to create MachineData associated with Datasource in Request-DTO
    @PostMapping
    public ResponseEntity<MachineDataResponse> createMachineData(
            @Valid @RequestBody CreateMachineDataRequest request) {
        return machineDataService.createMachineData(request)
                .map(created -> ResponseEntity.status(HttpStatus.CREATED).body(created))
                .orElse(ResponseEntity.badRequest().build());

    }

    // Endpoint to return all MachineData entries -> use Pagination by big data sets
    @GetMapping
    public ResponseEntity<List<MachineDataResponse>> getAllMachineData() {
        List<MachineDataResponse> data = machineDataService.getAllMachineData();
        return ResponseEntity.ok(data);
    }

    // Endpoint to get specific MachineData by its ID
    @GetMapping("/{id}")
    public ResponseEntity<MachineDataResponse> getMachineDataById(@PathVariable Long id) {
        return machineDataService.getMachineDataById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Endpoint to get all MachineData entries for a specific DataSource by its ID
    @GetMapping("/datasource/{dataSourceId}")
    public ResponseEntity<List<MachineDataResponse>> getMachineDataByDataSource(@PathVariable Long dataSourceId) {
        List<MachineDataResponse> data = machineDataService.getMachinedateByDataSource(dataSourceId);
        return ResponseEntity.ok(data);
    }

    // Endpoint to get all MachineData entries for a specific Metric Name
    @GetMapping("/datasource/{dataSourceId}/metric/{metricName}")
    public ResponseEntity<List<MachineDataResponse>> getMachineDataByMetric(@PathVariable Long dataSourceId, @PathVariable String metricName) {
        List<MachineDataResponse> data = machineDataService.getMachnineDataByMetric(dataSourceId, metricName);
        return ResponseEntity.ok(data);
    }

    // Endpoint to get MachineData entries for a specific DataSource within a time range
    @GetMapping("/datasource/{dateSourceId}/range")
    public ResponseEntity<List<MachineDataResponse>> getMachineDataInTimeRange(
            @PathVariable Long dateSourceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        List<MachineDataResponse> data = machineDataService.getMachineDataInTimeTange(dateSourceId, start, end);
        return ResponseEntity.ok(data);
    }

    // Endpoint to get the latest MachineData entries for a specific DataSource, limited by a specified number
    @GetMapping("/datasource/{dataSourceId}/latest")
    public ResponseEntity<List<MachineDataResponse>> getLatestMachineData(
            @PathVariable Long dataSourceId,
            @RequestParam(defaultValue = "10") int limit) {
        List<MachineDataResponse> data = machineDataService.getLatestMachineData(dataSourceId, limit);
        return ResponseEntity.ok(data);
    }

    // Endpoint to delete a specific MachineData entry by its ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMachineData(@PathVariable Long id) {
        boolean deleted = machineDataService.deleteMachineData(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
    




}
