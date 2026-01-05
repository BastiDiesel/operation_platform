package com.opsplatform.backend.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.opsplatform.backend.entity.DataSource;
import com.opsplatform.backend.repository.DataSourceRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("DataSource Service Test")
class DataSourceServiceTest {

    // These Mock-repository is like a real repository, but it is not connected to a real database.
    @Mock
    private DataSourceRepository dataSourceRepository;

    // @InjectMocks creates an instance of the class and injects the mocks that are marked with the @Mock annotation into it.
    @InjectMocks
    private DataSourceService dataSourceService;


    // check if the createDataSource method works correctly
    @Test
    @DisplayName("Test case for creating a data source // createDataSource sollte eine neue DataSource erfolgreich erstellen und speichern")
    void testCreateDataSource_Success() {

        // Phase 1: Setup mock behavior

        // Step 1, define the input data for creating a new data source
        DataSource inputDataSource = new DataSource();
        inputDataSource.setName("Test-Machine");
        inputDataSource.setType("sensor");
        inputDataSource.setStatus("active");


        // Step 2, define the expected output data after saving the new data source
        DataSource savedDataSource = new DataSource();
        savedDataSource.setId(1L);
        savedDataSource.setName("Test-Machine");
        savedDataSource.setType("sensor");
        savedDataSource.setStatus("active");

        // Step 3, mock the behavior of the repository to return the expected output when saving the input data
        when(dataSourceRepository.save(any(DataSource.class)))
            .thenReturn(savedDataSource);

        // Phase 2: Execute the method under test

        // Step 4, call the service method to create a new data source
        DataSource result = dataSourceService.createDataSource(inputDataSource);

        // Phase 3: Verify the results
        assertThat(result)
            .as("Check if the created data source is not null")
            .isNotNull();

        // Assertion 2: ID should be assigned
        assertThat(result.getId())
            .as("Check if the created data source has an ID assigned")
            .isEqualTo(1L);

        // Assertion 3: Name should match
        assertThat(result.getName())
            .as("Check if the created data source has the correct name")
            .isEqualTo("Test-Machine");
        
        // Assertion 4: Type should match
        assertThat(result.getType())
            .as("Check if the created data source has the correct type 'sensor'")
            .isEqualTo("sensor");

        // Assertion 5: Status should match
        assertThat(result.getStatus())
            .as("Check if the created data source has the correct status 'active'")
            .isEqualTo("active");

        // Verify that the repository's save method was called exactly once
        verify(dataSourceRepository, times(1))
            .save(any(DataSource.class));

        // No more interactions with the repository should have occurred
        verifyNoMoreInteractions(dataSourceRepository);
    }

    //
    @Test
    @DisplayName("Test case for retrieving all data sources // getAllDataSources sollte eine Liste aller DataSources zurückgeben") 
    void testGetAllDataSources_ReturnsListOfDataSources() {
        
        // Arrange: create Test DataSources for listing

        DataSource dataSource1 = new DataSource();
        dataSource1.setId(1L);
        dataSource1.setName("Machine A");
        dataSource1.setType("sensor");
        dataSource1.setStatus("active");

        DataSource dataSource2 = new DataSource();
        dataSource2.setId(2L);
        dataSource2.setName("Machine B");
        dataSource2.setType("plc");
        dataSource2.setStatus("active");

        List<DataSource> mockDataSources = List.of(dataSource1, dataSource2);

        // Configure the Mock: findAll() returns our list of Test DataSources
        when(dataSourceRepository.findAll())
            .thenReturn(mockDataSources);

        // Act: call the service method to get all data sources
        List<DataSource> result = dataSourceService.getAllDataSources();

        // Assert: verify the correctness of the returned list
        assertThat(result)
            .as("Check if the returned list of data sources is not null")
            .isNotNull();

        assertThat(result)
            .as("Check if the returned list contains exactly 2 data sources")
            .hasSize(2);
        
        assertThat(result)
            .as("Check if the list hast both test data sources")
            .containsExactlyInAnyOrder(dataSource1, dataSource2);

        // Verify that the repository's findAll method was called exactly once
        verify(dataSourceRepository, times(1))
            .findAll();
        verifyNoMoreInteractions(dataSourceRepository);



    
    }
    
}
