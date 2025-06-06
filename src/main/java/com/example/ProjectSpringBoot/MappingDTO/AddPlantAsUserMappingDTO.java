package com.example.ProjectSpringBoot.MappingDTO;


import com.example.ProjectSpringBoot.Entities.Locations;
import com.example.ProjectSpringBoot.Entities.Plants;
import com.example.ProjectSpringBoot.Entities.Users;
import com.example.ProjectSpringBoot.Entities.UsersPlants;
import com.example.ProjectSpringBoot.Repository.PlantRepository;
import com.example.ProjectSpringBoot.Repository.UsersPlantsRepository;
import com.example.ProjectSpringBoot.Repository.UsersRepository;
import com.example.ProjectSpringBoot.RequestsDTO.AddNewUserRequestDTO;
import com.example.ProjectSpringBoot.RequestsDTO.AddPlantAsUserRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.AddPlantAsUserResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class AddPlantAsUserMappingDTO {

    private UsersRepository usersRepository;
    private PlantRepository plantRepository;
    private UsersPlantsRepository usersPlantsRepository;

    public AddPlantAsUserMappingDTO(UsersPlantsRepository usersPlantsRepository, PlantRepository plantRepository, UsersRepository usersRepository) {
        this.usersPlantsRepository = usersPlantsRepository;
        this.plantRepository = plantRepository;
        this.usersRepository = usersRepository;
    }

    public UsersPlants toEntity(AddPlantAsUserRequestDTO dto, Users user, Plants plant){

        UsersPlants usersPlants = new UsersPlants();

        usersPlants.setUser(user);

        usersPlants.setPlant(plant);

        usersPlants.setDescription(dto.getDescription());
        usersPlants.setStock(dto.getStock());

        return usersPlants;
    }

    public AddPlantAsUserResponseDTO toResponseDTO(UsersPlants usersPlants){

        return new AddPlantAsUserResponseDTO(

                usersPlants.getUser().getUserName(),

                usersPlants.getPlant().getName(),
                usersPlants.getPlant().getType(),

                usersPlants.getDescription(),
                usersPlants.getStock()
        );
    }


}
