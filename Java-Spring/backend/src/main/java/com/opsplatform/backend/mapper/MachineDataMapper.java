package com.opsplatform.backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.opsplatform.backend.dto.machinedata.CreateMachineDataRequest;
import com.opsplatform.backend.dto.machinedata.MachineDataResponse;
import com.opsplatform.backend.entity.MachineData;

/**
 * Mapper interface for MachineData entity and its DTOs.
 * Special handling for relationship to DataSource.
*/

@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface MachineDataMapper {

    // Mapping MachineData Entity to response DTO
    @Mapping(source = "dataSource.id", target = "dataSourceId")
    MachineDataResponse toResponse(MachineData entity);
 
    

    // Mapping a CreateRequest DTO to a new MachineData Entity
    // DataSource relationship will be set in the service layer
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataSource", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    MachineData toEntity(CreateMachineDataRequest request);
}
