package com.example.ProjectSpringBoot.MappingDTO;

import com.example.ProjectSpringBoot.Entities.Locations;
import com.example.ProjectSpringBoot.Entities.Users;
import com.example.ProjectSpringBoot.Repository.LocationRepository;
import com.example.ProjectSpringBoot.RequestsDTO.FindUserByLastNameRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.FindUserByLastNameResponseDTO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class FindUserByLastNameMappingDTO {

    public List<FindUserByLastNameResponseDTO> toResponseList(List<Users> users){

        List<FindUserByLastNameResponseDTO> responseDTOList = new ArrayList<>();

        for(Users user : users){
            String city = user.getLocation() != null ? user.getLocation().getCity():null;

            responseDTOList.add(new FindUserByLastNameResponseDTO(
                    user.getId(),
                    user.getFirstName(),
                    user.getLastName(),
                    city
            ));
        }
        return responseDTOList;
    }
}
