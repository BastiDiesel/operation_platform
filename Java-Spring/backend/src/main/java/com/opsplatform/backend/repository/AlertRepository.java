package com.opsplatform.backend.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.opsplatform.backend.entity.Alert;



@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    // Find all activ alerts
    List<Alert> findByIsActiveTrue();

    // Find all all alerts with special DataSource
    List <Alert> findByDataSourceId(Long dataSourceId);

    // 
    List <Alert> findByDataSourceIdAndIsActiveTrue(Long dataSourceId);

    // 
    List <Alert> findByMetricName(String metricName);

    //
    List<Alert> findByLastEvaluatedAtBefore(LocalDateTime timestamp);

    //
    long countByIsActiveTrue();

    //
    boolean existsById(Long id);
    
}
