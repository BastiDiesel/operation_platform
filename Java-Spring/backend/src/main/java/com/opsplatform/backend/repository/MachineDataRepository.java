package com.opsplatform.backend.repository;


import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.opsplatform.backend.entity.DataSource;
import com.opsplatform.backend.entity.MachineData;

@Repository
public interface MachineDataRepository extends JpaRepository<MachineData, Long> {
    // Additional query methods can be defined here if needed

    // Example: Find all MachineData entries for a specific DataSource
    List<MachineData> findByDataSource(DataSource dataSource);

    // Example: Find all MachineData entries for a specific DataSource by its ID
    List<MachineData> findByDataSourceId(Long dataSourceId);

    // Find Data points by specific metric name for a given DataSource ID
    List<MachineData> findByDataSourceIdAndMetricName(Long dataSourceId, String metricName);

    // Find Data points within a specific time range
    List<MachineData> findByTimestampBetween(LocalDateTime start, LocalDateTime end);

    // Find Data points for a specific DataSource ID within a specific time range
    List<MachineData> findByDataSourceIdAndTimestampBetween(Long dataSourceId, LocalDateTime start, LocalDateTime end);

    // Finde die neuesten Datenpunkte einer DataSource sortiert nach Timestamp
    List<MachineData> findByDataSourceIdOrderByTimestampDesc(Long dataSourceId);

       
}
