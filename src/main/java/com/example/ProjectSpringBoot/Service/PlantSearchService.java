package com.example.ProjectSpringBoot.Service;

import com.example.ProjectSpringBoot.Entities.Plants;
import com.example.ProjectSpringBoot.Entities.UsersPlants;
import com.example.ProjectSpringBoot.MappingDTO.GetAllPlantsMapping;
import com.example.ProjectSpringBoot.MappingDTO.SearchPlantByNameMapping;
import com.example.ProjectSpringBoot.MappingDTO.SearchPlantsByCityMappingDTO;
import com.example.ProjectSpringBoot.MappingDTO.SearchPlantsByUserMapping;
import com.example.ProjectSpringBoot.Repository.LocationRepository;
import com.example.ProjectSpringBoot.Repository.PlantRepository;
import com.example.ProjectSpringBoot.Repository.UsersPlantsRepository;
import com.example.ProjectSpringBoot.Repository.UsersRepository;
import com.example.ProjectSpringBoot.RequestsDTO.SearchPlantsByCityRequestDTO;
import com.example.ProjectSpringBoot.RequestsDTO.SearchPlantsByUserReqestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.GetAllPlantsResponseDTO;
import com.example.ProjectSpringBoot.ResponseDTO.SearchPlantsByCityResponsDTO;
import com.example.ProjectSpringBoot.ResponseDTO.SearchPlantsByNameResponseDTO;
import com.example.ProjectSpringBoot.ResponseDTO.SearchPlantsByUserResponseDTO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class PlantSearchService {

    private final UsersPlantsRepository usersPlantsRepository;
    private final PlantRepository plantRepository;
    private final SearchPlantsByCityMappingDTO searchPlantsByCityMappingDTO;
    private final SearchPlantsByUserMapping searchPlantsByUserMapping;
    private final GetAllPlantsMapping getAllPlantsMapping;
    private final SearchPlantByNameMapping searchPlantByNameMapping;

    public PlantSearchService(UsersPlantsRepository usersPlantsRepository, PlantRepository plantRepository, SearchPlantsByCityMappingDTO searchPlantsByCityMappingDTO, SearchPlantsByUserMapping searchPlantsByUserMapping, GetAllPlantsMapping getAllPlantsMapping, SearchPlantByNameMapping searchPlantByNameMapping) {
        this.usersPlantsRepository = usersPlantsRepository;
        this.plantRepository = plantRepository;
        this.searchPlantsByCityMappingDTO = searchPlantsByCityMappingDTO;
        this.searchPlantsByUserMapping = searchPlantsByUserMapping;
        this.getAllPlantsMapping = getAllPlantsMapping;
        this.searchPlantByNameMapping = searchPlantByNameMapping;
    }

    //search for plants by city
    public List<SearchPlantsByCityResponsDTO> searchByCity(SearchPlantsByCityRequestDTO requestDTO){

        String city = requestDTO.getCity();
        List<UsersPlants> entities =usersPlantsRepository.findByUserLocationCity(city);
        return searchPlantsByCityMappingDTO.toResponseDTOList(entities);
    }

    //Search for plants by user
    @PreAuthorize("hasRole('USER')")
    public SearchPlantsByUserResponseDTO searchByUser (SearchPlantsByUserReqestDTO requestDTO){

        String userName = requestDTO.getUserName();
        List<UsersPlants> entities = usersPlantsRepository.findByUserUserName(userName);
        return searchPlantsByUserMapping.toResponseDTO(entities);

    }

    //get all plants
    public List<GetAllPlantsResponseDTO> getAllPlants (){

        List<Plants> entities = plantRepository.findAll();

        //sort in alphabetical order
        entities.sort(Comparator.comparing(Plants::getName));

        return getAllPlantsMapping.toResponseDTOList(entities);

    }

    //Search plants by name (not using mapper, using custom query)
    public List<SearchPlantsByNameResponseDTO> searchPlantsByName(String plantName){

        return usersPlantsRepository.findUsersWithPlantsInStock(plantName);
    }

    //Search plants by name (using mapper and builder)
    public List<SearchPlantsByNameResponseDTO> findByName(String name){

        String trimmedName = name.trim();
        List<UsersPlants> usersPlants = usersPlantsRepository.findByPlantName(trimmedName);

        return searchPlantByNameMapping.mapFromEntities(usersPlants);
    }

}
