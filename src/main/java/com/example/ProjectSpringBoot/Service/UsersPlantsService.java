package com.example.ProjectSpringBoot.Service;

import com.example.ProjectSpringBoot.Entities.Plants;
import com.example.ProjectSpringBoot.Entities.Users;
import com.example.ProjectSpringBoot.Entities.UsersPlants;
import com.example.ProjectSpringBoot.MappingDTO.AddPlantAsMeUserMappingDTO;
import com.example.ProjectSpringBoot.MappingDTO.AddPlantAsUserMappingDTO;
import com.example.ProjectSpringBoot.Repository.PlantRepository;
import com.example.ProjectSpringBoot.Repository.UsersPlantsRepository;
import com.example.ProjectSpringBoot.Repository.UsersRepository;
import com.example.ProjectSpringBoot.RequestsDTO.AddPlantAsUserRequestDTO;
import com.example.ProjectSpringBoot.RequestsDTO.AddPlantsAsMeRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.GetPlantInfoByPlantId;
import org.apache.catalina.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsersPlantsService {

    private PlantRepository plantRepository;
    private UsersRepository usersRepository;
    private UsersPlantsRepository usersPlantsRepository;
    private AddPlantAsUserMappingDTO addPlantAsUserMappingDTO;
    private final AddPlantAsMeUserMappingDTO addPlantAsMeUserMappingDTO;

    public UsersPlantsService(PlantRepository plantRepository, UsersRepository usersRepository,
                              UsersPlantsRepository usersPlantsRepository, AddPlantAsUserMappingDTO addPlantAsUserMappingDTO, AddPlantAsMeUserMappingDTO addPlantAsMeUserMappingDTO) {
        this.plantRepository = plantRepository;
        this.usersRepository = usersRepository;
        this.usersPlantsRepository = usersPlantsRepository;
        this.addPlantAsUserMappingDTO = addPlantAsUserMappingDTO;
        this.addPlantAsMeUserMappingDTO = addPlantAsMeUserMappingDTO;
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

    //dubbelkollar att user som skickas in faktiskt är den som är inloggad.
    @PreAuthorize("#user.userName == authentication.principal.username")
    public UsersPlants meAddNewPlant(AddPlantsAsMeRequestDTO usersPlantsDTO, Users user){

        Plants plant = plantRepository.findByName(usersPlantsDTO.getName())
                .orElseGet(()->{
                    Plants newPlant = new Plants();
                    newPlant.setName(usersPlantsDTO.getName());
                    newPlant.setType(usersPlantsDTO.getType());
                    return plantRepository.save(newPlant);
                });

        // use the mapper to create userplants
        UsersPlants usersPlants = addPlantAsMeUserMappingDTO.toEntity(usersPlantsDTO, user, plant);

        return usersPlantsRepository.save(usersPlants);

    }

    //find user and plant info by plant id
    public GetPlantInfoByPlantId findPlantById (Long plantId){

        Optional<UsersPlants> plantsOpt = usersPlantsRepository.findByPlantId(plantId);

        if(plantsOpt.isEmpty()){
            throw new IllegalArgumentException("Plant not found with id: " + plantId);
        }

        UsersPlants plant = plantsOpt.get();
        String ownerUsername = plant.getUser().getUserName();
        String plantName = plant.getPlant().getName();
        String city = plant.getUser().getLocation().getCity();

        return new GetPlantInfoByPlantId(ownerUsername,plantName,city);

    }

}
