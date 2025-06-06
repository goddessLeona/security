package com.example.ProjectSpringBoot.MappingDTO;

import com.example.ProjectSpringBoot.Entities.Locations;
import com.example.ProjectSpringBoot.Entities.UsersPlants;
import com.example.ProjectSpringBoot.Repository.LocationRepository;
import com.example.ProjectSpringBoot.Repository.PlantRepository;
import com.example.ProjectSpringBoot.Repository.UsersPlantsRepository;
import com.example.ProjectSpringBoot.Repository.UsersRepository;
import com.example.ProjectSpringBoot.RequestsDTO.FindUserByLastNameRequestDTO;
import com.example.ProjectSpringBoot.RequestsDTO.SearchPlantsByCityRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.SearchPlantsByCityResponsDTO;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class SearchPlantsByCityMappingDTO {

    private UsersPlantsRepository usersPlantsRepository;
    private LocationRepository locationRepository;
    private UsersRepository usersRepository;
    private PlantRepository plantRepository;

    public SearchPlantsByCityMappingDTO(UsersPlantsRepository usersPlantsRepository, LocationRepository locationRepository,
                                        UsersRepository usersRepository, PlantRepository plantRepository) {
        this.usersPlantsRepository = usersPlantsRepository;
        this.locationRepository = locationRepository;
        this.usersRepository = usersRepository;
        this.plantRepository = plantRepository;
    }



    public SearchPlantsByCityResponsDTO toResponseDTO(UsersPlants usersPlants){

        return new SearchPlantsByCityResponsDTO(

                usersPlants.getUser().getUserName(),
                usersPlants.getUser().getLocation().getCity(),
                usersPlants.getPlant().getName(),
                usersPlants.getDescription(),
                usersPlants.getStock()
        );

    }

    public List<SearchPlantsByCityResponsDTO> toResponseDTOList(List<UsersPlants> usersPlantsList){

        return usersPlantsList.stream()
                .map(this:: toResponseDTO)
                .collect(Collectors.toList());

    }



}
