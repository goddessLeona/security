package com.example.ProjectSpringBoot.Controller;

import com.example.ProjectSpringBoot.ApiResponse;
//import com.example.ProjectSpringBoot.Entities.UsersPlants;
import com.example.ProjectSpringBoot.MappingDTO.SearchPlantsByCityMappingDTO;
import com.example.ProjectSpringBoot.RequestsDTO.SearchPlantsByCityRequestDTO;
import com.example.ProjectSpringBoot.RequestsDTO.SearchPlantsByUserReqestDTO;
//import com.example.ProjectSpringBoot.ResponseDTO.FindUserByLastNameResponseDTO;
import com.example.ProjectSpringBoot.ResponseDTO.GetAllPlantsResponseDTO;
import com.example.ProjectSpringBoot.ResponseDTO.SearchPlantsByCityResponsDTO;
import com.example.ProjectSpringBoot.ResponseDTO.SearchPlantsByNameResponseDTO;
import com.example.ProjectSpringBoot.ResponseDTO.SearchPlantsByUserResponseDTO;
import com.example.ProjectSpringBoot.Service.PlantSearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/search")
public class PlantSearchController {

    private PlantSearchService plantSearchService;
    private SearchPlantsByCityMappingDTO searchPlantsByCityMappingDTO;

    public PlantSearchController(PlantSearchService plantSearchService, SearchPlantsByCityMappingDTO searchPlantsByCityMappingDTO) {
        this.plantSearchService = plantSearchService;
        this.searchPlantsByCityMappingDTO = searchPlantsByCityMappingDTO;
    }

    private static final Logger logger = LoggerFactory.getLogger(PlantSearchController.class);


    //Search for plants by city
    @GetMapping("/city/{city}")
    public ResponseEntity<ApiResponse<List<SearchPlantsByCityResponsDTO>>> findPlantsByCity(@PathVariable String city){

        try{

            SearchPlantsByCityRequestDTO requestDTO = new SearchPlantsByCityRequestDTO();
            requestDTO.setCity(city);

            List<SearchPlantsByCityResponsDTO> responseDTOList = plantSearchService.searchByCity(requestDTO);

            if(responseDTOList.isEmpty()){

                ApiResponse<List<SearchPlantsByCityResponsDTO>> notFoundResponse = new ApiResponse<>(
                        "Not found",
                        "No plants where found in city: " + city,
                        new ArrayList<>()
                );
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(notFoundResponse);
            }

            ApiResponse<List<SearchPlantsByCityResponsDTO>> successResponse = new ApiResponse<>(
                    "success",
                    "Plants found in city: " + city,
                    responseDTOList
            );

            return ResponseEntity.ok(successResponse);

        } catch (Exception e) {
            logger.error("Error occurred while searching for plants by city", e);
            ApiResponse<List<SearchPlantsByCityResponsDTO>> errorResponse = new ApiResponse<>(
                    "Error",
                    e.getMessage(),
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }

    }

    //Search for plants by user
    @GetMapping("/username/{userName}")
    public ResponseEntity<ApiResponse<SearchPlantsByUserResponseDTO>> findPlantByUser(@PathVariable String userName){
        try{

            SearchPlantsByUserReqestDTO requestDTO = new SearchPlantsByUserReqestDTO();
            requestDTO.setUserName(userName);

            SearchPlantsByUserResponseDTO responseDTO = plantSearchService.searchByUser(requestDTO);

            if(responseDTO.getPlantCount()== 0){

                ApiResponse<SearchPlantsByUserResponseDTO> notFoundResponse = new ApiResponse<>(
                        "Not found",
                        "No plants where found for user with user name: " + userName,
                        null
                );

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(notFoundResponse);
            }

            ApiResponse<SearchPlantsByUserResponseDTO> successResponse = new ApiResponse<>(
                    "Success",
                    "Plants found for user: " + userName,
                    responseDTO

            );

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(successResponse);

        } catch (Exception e) {
            logger.error("Error occurred while searching for plants by userName", e);

            ApiResponse<SearchPlantsByUserResponseDTO> errorResponse = new ApiResponse<>(
                    "Error",
                    "something unexpected happened: " + e.getMessage(),
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);

        }
    }

    @GetMapping("/allplants")
    public ResponseEntity<ApiResponse<List<GetAllPlantsResponseDTO>>> getAllPlants(){
        try{

            List<GetAllPlantsResponseDTO> getAllResponse = plantSearchService.getAllPlants();

            if(getAllResponse.isEmpty()){

                ApiResponse<List<GetAllPlantsResponseDTO>> emptyResponse= new ApiResponse<>(
                        "Success",
                        "Could not find any plants in the data base",
                        new ArrayList<>()
                );

                return ResponseEntity
                        .status(HttpStatus.OK)
                        .body(emptyResponse);
            }

            ApiResponse<List<GetAllPlantsResponseDTO>> successResponse = new ApiResponse<>(
                    "Success",
                    "This is all the plants in the database",
                    getAllResponse
            );

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(successResponse);

        } catch (Exception e) {
            ApiResponse<List<GetAllPlantsResponseDTO>> errorResponse = new ApiResponse<>(
                    "Error",
                    e.getMessage(),
                    null
            );
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }

    @GetMapping("/byplantname/{plantName}")
    public List<SearchPlantsByNameResponseDTO> searchPlantByName(@PathVariable String plantName){
        List<SearchPlantsByNameResponseDTO> responseDTOS = plantSearchService.searchPlantsByName(plantName);
        return responseDTOS;
    }

    @GetMapping("/findplantbyname/{name}")
    public List<SearchPlantsByNameResponseDTO> findByName(@PathVariable String name){
        List<SearchPlantsByNameResponseDTO>findByName =plantSearchService.findByName(name);
        return findByName;
    }

}
