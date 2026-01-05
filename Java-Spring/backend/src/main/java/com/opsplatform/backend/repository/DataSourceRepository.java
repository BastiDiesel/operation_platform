package com.opsplatform.backend.repository;

import org.springframework.stereotype.Repository;
import com.opsplatform.backend.entity.DataSource;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface DataSourceRepository extends JpaRepository<DataSource, Long> {

    // Spring generirert automatisch die Implementierung der CRUD-Methoden
    // basiernd auf den Methodennamen und den Parametertypen.

    Optional<DataSource> findByName(String name);

    List<DataSource> findByType(String type);

    List<DataSource> findByStatus(String status);

    //List<DataSource> findAll();
    
}
