package com.example.ProjectSpringBoot.Controller;

import com.example.ProjectSpringBoot.ApiResponse;
import com.example.ProjectSpringBoot.Entities.UsersPlants;
import com.example.ProjectSpringBoot.MappingDTO.AddPlantAsUserMappingDTO;
import com.example.ProjectSpringBoot.RequestsDTO.AddPlantAsUserRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.AddNewUserResponsDTO;
import com.example.ProjectSpringBoot.ResponseDTO.AddPlantAsUserResponseDTO;
import com.example.ProjectSpringBoot.Service.UserService;
import com.example.ProjectSpringBoot.Service.UsersPlantsService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usersplants")
public class UsersPlantsController {

    private final UsersPlantsService usersPlantsService;
    private final AddPlantAsUserMappingDTO addPlantAsUserMappingDTO;

    public UsersPlantsController(UsersPlantsService usersPlantsService, AddPlantAsUserMappingDTO addPlantAsUserMappingDTO) {
        this.usersPlantsService = usersPlantsService;
        this.addPlantAsUserMappingDTO = addPlantAsUserMappingDTO;
    }

    private static final Logger logger = LoggerFactory.getLogger(UsersController.class);

    @PostMapping("/addplant")
    public ResponseEntity<ApiResponse<AddPlantAsUserResponseDTO>> userAddNePlant(@RequestBody @Valid AddPlantAsUserRequestDTO userPlantDTO){

        try{
            UsersPlants usersPlants = usersPlantsService.userAddNewPlant(userPlantDTO);
            AddPlantAsUserResponseDTO responseDTO = addPlantAsUserMappingDTO.toResponseDTO(usersPlants);

            ApiResponse<AddPlantAsUserResponseDTO> response = new ApiResponse<>(
                    "success",
                    "A new plant got created successfully",
                    responseDTO
            );

            logger.info("New plant got created: {}", usersPlants);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        }catch (IllegalArgumentException e){

            ApiResponse<AddPlantAsUserResponseDTO> errorInputResponse = new ApiResponse<>(
                    "error",
                    e.getMessage(),
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(errorInputResponse);

        } catch (Exception e) {

            ApiResponse<AddPlantAsUserResponseDTO> errorResponse = new ApiResponse<>(
                    "Error",
                    "Error failed to create the plant",
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);

        }

    }

}
