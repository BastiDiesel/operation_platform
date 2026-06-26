package com.opsplatform.backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.opsplatform.backend.dto.action.ActionResponse;
import com.opsplatform.backend.dto.action.CreateActionRequest;
import com.opsplatform.backend.entity.Action;

@Mapper(componentModel = "spring")
public interface ActionMapper {
    // mapping action entity to action response dto
    ActionResponse toResponse(Action action);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "proposedAt", ignore = true)
    @Mapping(target = "approvedAt", ignore = true)
    @Mapping(target = "approvedBy", ignore = true)
    @Mapping(target = "executedAt", ignore = true)
    @Mapping(target = "executionResult", ignore = true)
    @Mapping(target = "failureReason", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Action toEntity(CreateActionRequest request);


}
