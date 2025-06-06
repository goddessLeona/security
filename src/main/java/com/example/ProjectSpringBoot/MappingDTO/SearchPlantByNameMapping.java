package com.example.ProjectSpringBoot.MappingDTO;

import com.example.ProjectSpringBoot.Entities.UsersPlants;
import com.example.ProjectSpringBoot.ResponseDTO.SearchPlantsByNameResponseDTO;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class SearchPlantByNameMapping {

    //Maps a single UsersPlants entity to a DTO using builder pattern
    public SearchPlantsByNameResponseDTO mapToDTO(String userName, String city, Long available){

        return SearchPlantsByNameResponseDTO.builder()
                .userName(userName)
                .city(city)
                .available(available)
                .build();
    }

    // Maps a list of UsersPlants entities to a list of DTOs
    public List<SearchPlantsByNameResponseDTO> mapFromEntities(List<UsersPlants> usersPlantsList){

        return usersPlantsList.stream()
                .map(up -> SearchPlantsByNameResponseDTO.builder()
                        .userName(up.getUser().getUserName())
                        .city(up.getUser().getLocation().getCity())
                        .available(up.getStock())
                        .build())
                      .collect(Collectors.toList());
    }
}
