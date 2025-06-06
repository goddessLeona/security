package com.example.ProjectSpringBoot.Service;

import com.example.ProjectSpringBoot.Entities.Plants;
import com.example.ProjectSpringBoot.Entities.Users;
import com.example.ProjectSpringBoot.Entities.UsersPlants;
import com.example.ProjectSpringBoot.MappingDTO.AddPlantAsUserMappingDTO;
import com.example.ProjectSpringBoot.Repository.PlantRepository;
import com.example.ProjectSpringBoot.Repository.UsersPlantsRepository;
import com.example.ProjectSpringBoot.Repository.UsersRepository;
import com.example.ProjectSpringBoot.RequestsDTO.AddPlantAsUserRequestDTO;
import org.apache.catalina.User;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsersPlantsService {

    private PlantRepository plantRepository;
    private UsersRepository usersRepository;
    private UsersPlantsRepository usersPlantsRepository;
    private AddPlantAsUserMappingDTO addPlantAsUserMappingDTO;

    public UsersPlantsService(PlantRepository plantRepository, UsersRepository usersRepository,
                              UsersPlantsRepository usersPlantsRepository, AddPlantAsUserMappingDTO addPlantAsUserMappingDTO) {
        this.plantRepository = plantRepository;
        this.usersRepository = usersRepository;
        this.usersPlantsRepository = usersPlantsRepository;
        this.addPlantAsUserMappingDTO = addPlantAsUserMappingDTO;
    }

    public UsersPlants userAddNewPlant(AddPlantAsUserRequestDTO usersPlantsDTO){

        //Get user and check in the db if exist
        Optional<Users> usersOptional = usersRepository.findByUserName(usersPlantsDTO.getUserName());
        if(!usersOptional.isPresent()) {
            throw new IllegalArgumentException("There is no user with that username");
        }
        Users user = usersOptional.get();

        // get or create a new plant
        Plants plant;

        Optional<Plants> plantsOptional = plantRepository.findByName(usersPlantsDTO.getName());
        if(!plantsOptional.isPresent()){

            plant = new Plants();
            plant.setName(usersPlantsDTO.getName());
            plant.setType(usersPlantsDTO.getType());
            plant = plantRepository.save(plant);

        }else{
            plant = plantsOptional.get();
        }

        // use the mapper to create userPlants
        UsersPlants usersPlants = addPlantAsUserMappingDTO.toEntity(usersPlantsDTO,user,plant);

        return usersPlantsRepository.save(usersPlants);

    }

}
