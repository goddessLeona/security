package com.example.ProjectSpringBoot.MappingDTO;

import com.example.ProjectSpringBoot.Entities.Plants;
import com.example.ProjectSpringBoot.Entities.Users;
import com.example.ProjectSpringBoot.Entities.UsersPlants;
import com.example.ProjectSpringBoot.Repository.PlantRepository;
import com.example.ProjectSpringBoot.Repository.UsersPlantsRepository;
import com.example.ProjectSpringBoot.Repository.UsersRepository;
import com.example.ProjectSpringBoot.RequestsDTO.AddPlantsAsMeRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.AddPlantsAsMeResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class AddPlantAsMeUserMappingDTO {

    private UsersRepository usersRepository;
    private PlantRepository plantRepository;
    private UsersPlantsRepository usersPlantsRepository;

    public AddPlantAsMeUserMappingDTO(UsersRepository usersRepository, PlantRepository plantRepository, UsersPlantsRepository usersPlantsRepository) {
        this.usersRepository = usersRepository;
        this.plantRepository = plantRepository;
        this.usersPlantsRepository = usersPlantsRepository;
    }

    public UsersPlants toEntity(AddPlantsAsMeRequestDTO dto, Users user, Plants plant){
        UsersPlants usersPlants = new UsersPlants();
        usersPlants.setUser(user);
        usersPlants.setPlant(plant);
        usersPlants.setDescription(dto.getDescription());
        usersPlants.setStock(dto.getStock());
        return usersPlants;
    }

    public AddPlantsAsMeResponseDTO toResponseDTO(UsersPlants usersPlants){
        return new AddPlantsAsMeResponseDTO(
                usersPlants.getPlant().getName(),
                usersPlants.getPlant().getType(),
                usersPlants.getDescription(),
                usersPlants.getStock()
        );
    }
}
