package com.epam.codevalservice.mapper;

import com.epam.codevalservice.dto.GroupDto;
import com.epam.codevalservice.model.Group;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface GroupMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "userGroups", ignore = true)
    Group toEntity(GroupDto dto);

    GroupDto toDto(Group entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "userGroups", ignore = true)
    void updateEntity(GroupDto dto, @MappingTarget Group entity);
}

