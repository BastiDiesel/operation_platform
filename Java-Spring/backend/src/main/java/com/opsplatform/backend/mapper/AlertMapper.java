package com.opsplatform.backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.opsplatform.backend.dto.alert.AlertResponse;
import com.opsplatform.backend.dto.alert.CreateAlertRequest;
import com.opsplatform.backend.entity.Alert;


// Mapper interface for converting between Alert entity and Alert DTOs
@Mapper(componentModel = "spring")
public interface AlertMapper {


    /**
     * Convert Alert entity to AlertResponse DTO
     * @param alert the Alert entity to convert
     * @return the corresponding AlertResponse DTO
    */
    AlertResponse toResponse(Alert alert);


    /**
     * mapping CreateAlertRequest DTO to Alert entity
     * @param request the CreateAlertRequest DTO to convert
     * @return the corresponding Alert entity with fields mapped from the request
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "lastEvaluatedAt", ignore = true)
    @Mapping(target = "triggeredCount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    Alert toEntity(CreateAlertRequest request);
    
}
