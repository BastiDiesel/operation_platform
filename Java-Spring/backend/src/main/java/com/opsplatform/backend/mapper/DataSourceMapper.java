package com.opsplatform.backend.mapper;



import com.opsplatform.backend.dto.datasource.CreateDataSourceRequest;
import com.opsplatform.backend.dto.datasource.DataSourceResponse;
import com.opsplatform.backend.dto.datasource.UpdateDataSourceRequest;
import com.opsplatform.backend.entity.DataSource;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;


@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)

public interface DataSourceMapper {
    /**
     * Mapping a DataSource entity to DataSourceResponse DTO.
     * Used to send data source details back to the client.
     */

    DataSourceResponse toResponse(DataSource entity);


    /**
     * Mapping a CreateRequest DTO to DataSource entity.
     * ID is not mapped since it is auto-generated.
     */

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    DataSource toEntity(CreateDataSourceRequest request);

    /**
     * Update an existing DataSource entity with values from CreateDataSourceRequest DTO.
     * Only non-null properties from the request will be used to update the entity.
     */

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(UpdateDataSourceRequest request, @MappingTarget DataSource entity);

}


