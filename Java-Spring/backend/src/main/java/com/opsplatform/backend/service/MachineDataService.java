package com.opsplatform.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.opsplatform.backend.entity.MachineData;
import com.opsplatform.backend.repository.DataSourceRepository;
import com.opsplatform.backend.repository.MachineDataRepository;

import jakarta.transaction.Transactional;


@Service
@Transactional
public class MachineDataService {
    
    private final MachineDataRepository machineDataRepository;
    private final DataSourceRepository dataSourceRepository;

    public MachineDataService(
            MachineDataRepository machineDataRepository,
            DataSourceRepository dataSourceRepository) {
        this.machineDataRepository = machineDataRepository;
        this.dataSourceRepository = dataSourceRepository;
    }

    // Method to create and save MachineData associated with a DataSource
    public Optional<MachineData> createMachineData(Long dataSourceId, MachineData machineData) {
        return dataSourceRepository.findById(dataSourceId)
            .map(dataSource -> {
                machineData.setDataSource(dataSource);
                return machineDataRepository.save(machineData);
            });
    }

    //Get all MachineData entries
    // Attention: This could be a large amount of data, consider pagination in a real application
    public List<MachineData> getAllMachineData() {
        return machineDataRepository.findAll();
    }

    // Get specific MachineData by its ID
    public Optional<MachineData> getMachineDataById(Long id) {
        return machineDataRepository.findById(id);
    }

    // Get all MachineData entries for a specific DataSource by its ID
    public List<MachineData> getMachinedateByDataSource(Long dataSourceId) {
        return machineDataRepository.findByDataSourceId(dataSourceId);
    }

    // Get all MachineData entries for a specific Metric Name
    public List<MachineData> getMachnineDataByMetric(Long dataSourceId, String metricName) {
        return machineDataRepository.findByDataSourceIdAndMetricName(dataSourceId, metricName);
    }

    // Get MachineData entries for a specific DataSource within a time range
    public List<MachineData> getMachineDataInTimeTange(Long dataSourceID, LocalDateTime start, LocalDateTime end) {
        return machineDataRepository.findByDataSourceIdAndTimestampBetween(dataSourceID, start, end);
    }

    // Get the latest MachineData entries for a specific DataSource, limited by a specified number
    public List<MachineData> getLatestMachineData(Long dataSourceId, int limit) {
        List<MachineData> allData = machineDataRepository.findByDataSourceIdOrderByTimestampDesc(dataSourceId);
        // Limit the results to the specified limit
        return allData.stream().limit(limit).toList();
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
