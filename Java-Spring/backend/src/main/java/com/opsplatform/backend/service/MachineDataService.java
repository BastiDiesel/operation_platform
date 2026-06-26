package com.opsplatform.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;


import com.opsplatform.backend.dto.machinedata.CreateMachineDataRequest;
import com.opsplatform.backend.dto.machinedata.MachineDataResponse;
import com.opsplatform.backend.entity.MachineData;
import com.opsplatform.backend.mapper.MachineDataMapper;
import com.opsplatform.backend.repository.DataSourceRepository;
import com.opsplatform.backend.repository.MachineDataRepository;

import jakarta.transaction.Transactional;



@Service
@Transactional
public class MachineDataService {
    
    private final MachineDataRepository machineDataRepository;
    private final DataSourceRepository dataSourceRepository;
    private final MachineDataMapper machineDataMapper;

    // Constructor-based dependency injection; Automatically provided by Spring
    public MachineDataService(
            MachineDataRepository machineDataRepository,
            DataSourceRepository dataSourceRepository,
            MachineDataMapper machineDataMapper) {
        this.machineDataRepository = machineDataRepository;
        this.dataSourceRepository = dataSourceRepository;
        this.machineDataMapper = machineDataMapper;
    }

    // Create a new MachineData entry and validate its association with a existing DataSource
    public Optional<MachineDataResponse> createMachineData(CreateMachineDataRequest request) {
        // Mapping request to entity
        MachineData entity = machineDataMapper.toEntity(request);

        // Load dataSource and set it to entity
        return dataSourceRepository.findById(request.getDataSourceId())
            .map(dataSource -> {
                // Set the associated DataSource
                entity.setDataSource(dataSource);

                // Save the MachineData entity
                MachineData saved = machineDataRepository.save(entity);

                // Map saved entity to response DTO
                return machineDataMapper.toResponse(saved);
            });
    }

    

    // returns all MachineData entries as Response DTOs
    // Attention: This could be a large amount of data, consider pagination in a real application
    public List<MachineDataResponse> getAllMachineData() {
        List<MachineData> entities = machineDataRepository.findAll();

        // All entities to Response DTOs
        return entities.stream().map(machineDataMapper::toResponse).collect(Collectors.toList());
    }

    // Get specific MachineData by its ID
    public Optional<MachineDataResponse> getMachineDataById(Long id) {
        return machineDataRepository.findById(id)
                .map(machineDataMapper::toResponse);
    }

    // Get all MachineData entries for a specific DataSource by its ID
    public List<MachineDataResponse> getMachinedateByDataSource(Long dataSourceId) {
        List<MachineData> entities = machineDataRepository.findByDataSourceId(dataSourceId);

        return entities.stream().map(machineDataMapper::toResponse).collect(Collectors.toList());
    }

    // Get all MachineData entries for a specific Metric Name and DataSource
    public List<MachineDataResponse> getMachnineDataByMetric(Long dataSourceId, String metricName) {
        List<MachineData> entities = machineDataRepository.findByDataSourceIdAndMetricName(dataSourceId, metricName);

        return entities.stream().map(machineDataMapper::toResponse).collect(Collectors.toList());
    }

    // Get MachineData entries for a specific DataSource within a time range
    public List<MachineDataResponse> getMachineDataInTimeTange(Long dataSourceID, LocalDateTime start, LocalDateTime end) {
        List<MachineData> entities = machineDataRepository.findByDataSourceIdAndTimestampBetween(dataSourceID, start, end);

        return entities.stream().map(machineDataMapper::toResponse).collect(Collectors.toList());
    }

    // Get the latest MachineData entries for a specific DataSource, limited by a specified number
    public List<MachineDataResponse> getLatestMachineData(Long dataSourceId, int limit) {
        List<MachineData> allData = machineDataRepository.findByDataSourceIdOrderByTimestampDesc(dataSourceId);
        // Limit the results to the specified limit
        return allData.stream().limit(limit).map(machineDataMapper::toResponse).collect(Collectors.toList());
    }

    // Delete a specific MachineData entry by its ID
    public boolean deleteMachineData(Long id) {
        if (machineDataRepository.existsById(id)) {
            machineDataRepository.deleteById(id);
            return true;
        }
        return false;
    }




}
