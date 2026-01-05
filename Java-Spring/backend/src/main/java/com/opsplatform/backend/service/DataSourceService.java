package com.opsplatform.backend.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.opsplatform.backend.entity.DataSource;
import com.opsplatform.backend.repository.DataSourceRepository;

@Service
@Transactional
public class DataSourceService {

    private final DataSourceRepository dataSourceRepository;

    // Constructor-based dependency injection; Automatically provided by Spring
    public DataSourceService(DataSourceRepository dataSourceRepository) {
        this.dataSourceRepository = dataSourceRepository;
    }

    /**
     * Erstellt eine neue DataSource und speichert sie in der Datenbank.
     * 
     * @param dataSource Die zu erstellende DataSource
     * @return Die gespeicherte DataSource mit generierter ID
     */
    public DataSource createDataSource(DataSource dataSource) {
        // Place for Validation or business logic if needed
        // Check if exists, etc.

        return dataSourceRepository.save(dataSource);
    }

    // Search dataSource by id
    public Optional<DataSource> getDataSourceById(Long id) {
        return dataSourceRepository.findById(id);
    }

    // Get dataSource by name
    public Optional<DataSource> getDataSourceByName(String name) {
        return dataSourceRepository.findByName(name);
    }

    // Get dateSource by type
    public List<DataSource> getDataSourcesByType(String type) {
        return dataSourceRepository.findByType(type);
    }

    public List<DataSource> getAllDataSources() {
        return dataSourceRepository.findAll();
    }

    /**
     * Aktualisiert eine existierende DataSource.
     * 
     * @param id Die ID der zu aktualisierenden DataSource
     * @param updatedDataSource Die neuen Daten
     * @return Optional mit der aktualisierten DataSource wenn erfolgreich
     */
    public Optional<DataSource> updateDataSource(Long id, DataSource updatedDataSource) {
        return dataSourceRepository.findById(id).map(existingDataSource -> {
            existingDataSource.setName(updatedDataSource.getName());
            existingDataSource.setType(updatedDataSource.getType());
            existingDataSource.setStatus(updatedDataSource.getStatus());;
            // Update other fields as necessary

            return dataSourceRepository.save(existingDataSource);
        });
    }

    /**
     * Löscht eine DataSource anhand ihrer ID.
     * 
     * @param id Die ID der zu löschenden DataSource
     * @return true wenn die DataSource gelöscht wurde, sonst false
     */
    public boolean deleteDataSource(Long id) {
        if (dataSourceRepository.existsById(id)) {
            dataSourceRepository.deleteById(id);
            return true;
        }
        return false;
    }

    
    
}
