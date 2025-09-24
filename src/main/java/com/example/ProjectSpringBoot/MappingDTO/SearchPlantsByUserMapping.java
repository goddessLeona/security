package com.example.ProjectSpringBoot.MappingDTO;

import com.example.ProjectSpringBoot.Entities.UsersPlants;
import com.example.ProjectSpringBoot.ResponseDTO.PlantSummeryToSearchResponseDTO;
import com.example.ProjectSpringBoot.ResponseDTO.SearchPlantsByUserResponseDTO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class SearchPlantsByUserMapping {

    public SearchPlantsByUserResponseDTO toResponseDTO(List<UsersPlants> usersPlantsList) {

        //If there are no user with that username, it will return an empty response instead of null
        if (usersPlantsList.isEmpty()) {
            return new SearchPlantsByUserResponseDTO("", 0, new ArrayList<>());
        }

        //takes out the userName from the return list, (all entries belonging to same user there for 0)
        String userName = usersPlantsList.get(0).getUser().getUserName();

        //loop through and transform each UsersPlants entry into a simplified DTO and collect them into a list
        List<PlantSummeryToSearchResponseDTO> plants = usersPlantsList.stream()
                .map(up -> new PlantSummeryToSearchResponseDTO(
                        up.getId().getPlantId(),
                        up.getPlant().getName(),
                        up.getDescription(),
                        up.getStock()))
                .collect(Collectors.toList());

        // Return the response DTO with username, total plant count, and list of plant summaries.
        return new SearchPlantsByUserResponseDTO(userName, plants.size(), plants);

    }

}
