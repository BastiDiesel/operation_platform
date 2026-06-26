package com.opsplatform.backend.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.opsplatform.backend.dto.datasource.CreateDataSourceRequest;
import com.opsplatform.backend.dto.datasource.DataSourceResponse;
import com.opsplatform.backend.dto.datasource.UpdateDataSourceRequest;
import com.opsplatform.backend.entity.DataSource;
import com.opsplatform.backend.mapper.DataSourceMapper;
import com.opsplatform.backend.repository.DataSourceRepository;

/**
 * Service class for managing DataSource entities.
 * Provides with DTOs outside and use internal repository for data access.
 */
@Service
@Transactional
public class DataSourceService {

    private final DataSourceRepository dataSourceRepository;
    private final DataSourceMapper dataSourceMapper;

    // Constructor-based dependency injection; Automatically provided by Spring
    public DataSourceService(DataSourceRepository dataSourceRepository, DataSourceMapper dataSourceMapper) {
        this.dataSourceRepository = dataSourceRepository;
        this.dataSourceMapper = dataSourceMapper;
    }

    /**
     * Create a new DataSource from CreateRequest DTO.
     * 
     * @param request: Data for the new DataSource
     * @return Response: DTO with details of the created DataSource included generated ID
     */
    public DataSourceResponse createDataSource(CreateDataSourceRequest request) {
        // DTO to Entity
        DataSource entity = dataSourceMapper.toEntity(request);

        // Save Entity
        DataSource saved =  dataSourceRepository.save(entity);

        // Entity to Response DTO
        return dataSourceMapper.toResponse(saved);
    }

    /** returns all DataSources as Reponse DTOs
     * @return List of all DataSources
    */
    public List<DataSourceResponse> getAllDataSources() {
        List<DataSource> entities = dataSourceRepository.findAll();

        // Map entities to Response DTOs
        return entities.stream().map(dataSourceMapper::toResponse).collect(Collectors.toList());
    }

    /** Get dataSource by ID
     * 
     * @param id ID of the DataSource
     * @return Optional containing the DataSource if found, otherwise empty
     */
    public Optional<DataSourceResponse> getDataSourceById(Long id) {
        return dataSourceRepository.findById(id).map(dataSourceMapper::toResponse);
    }

    /** Get dataSource by name
     * 
     * @param name Name of the DataSource
     * @return Optional containing with Response DTO if found, otherwise empty
     */
    public Optional<DataSourceResponse> getDataSourceByName(String name) {
        return dataSourceRepository.findByName(name).map(dataSourceMapper::toResponse);
    }

    /** Get dataSources by type
     * 
     * @param type Type of the DataSources
     * @return List of DataSources as DTOs
     */
    public List<DataSourceResponse> getDataSourcesByType(String type) {
        List<DataSource> entities = dataSourceRepository.findByType(type);

        return entities.stream().map(dataSourceMapper::toResponse).collect(Collectors.toList());
    }

    

    /**
     * Updated an existing DataSource.
     * 
     * @param id The ID of the DataSource to update
     * @param request The updated DataSource data
     * @return Optional mit der aktualisierten DataSource wenn erfolgreich
     */
    public Optional<DataSourceResponse> updateDataSource(Long id, UpdateDataSourceRequest request) {
        return dataSourceRepository.findById(id)
            .map(existingEntity -> {
                // UpdateRequest to existing Entity
                dataSourceMapper.updateEntity(request, existingEntity);

                // Updated Entity save (PreUpdate sets updatedAt)
                DataSource updated = dataSourceRepository.save(existingEntity);

                // To Response DTO mapping
                return dataSourceMapper.toResponse(updated);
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
