package com.example.ProjectSpringBoot.MappingDTO;


import com.example.ProjectSpringBoot.Entities.Users;
import com.example.ProjectSpringBoot.ResponseDTO.GetAllUsersRespondDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "name", expression = "java(user.getFirstName()+ \" \" + user.getLastName())")
    GetAllUsersRespondDTO toDTO(Users user);

    List<GetAllUsersRespondDTO>toDTOList(List<Users>users);
}
