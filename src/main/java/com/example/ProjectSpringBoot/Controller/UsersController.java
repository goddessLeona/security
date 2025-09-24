package com.example.ProjectSpringBoot.Controller;

import com.example.ProjectSpringBoot.ApiResponse;
import com.example.ProjectSpringBoot.Entities.Users;
import com.example.ProjectSpringBoot.Entities.UsersPlants;
import com.example.ProjectSpringBoot.MappingDTO.AddNewUserMapping;
import com.example.ProjectSpringBoot.MappingDTO.AddPlantAsMeUserMappingDTO;
import com.example.ProjectSpringBoot.MappingDTO.FindUserByLastNameMappingDTO;
import com.example.ProjectSpringBoot.RequestsDTO.AddNewUserRequestDTO;
import com.example.ProjectSpringBoot.RequestsDTO.AddPlantsAsMeRequestDTO;
import com.example.ProjectSpringBoot.RequestsDTO.FindUserByLastNameRequestDTO;
import com.example.ProjectSpringBoot.RequestsDTO.SearchPlantsByUserReqestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.*;
import com.example.ProjectSpringBoot.Security.CustomUserDetails;
import com.example.ProjectSpringBoot.Security.CustomerUserDetailsService;
import com.example.ProjectSpringBoot.Service.PlantSearchService;
import com.example.ProjectSpringBoot.Service.UserService;
import com.example.ProjectSpringBoot.Service.UsersPlantsService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.FieldError;
import jakarta.servlet.http.HttpServletRequest;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
public class UsersController {

    private final UserService userService;
    private final AddNewUserMapping addNewUserMapping;
    private final FindUserByLastNameMappingDTO findUserByLastNameMappingDTO;
    private final PlantSearchService plantSearchService;
    private final AddPlantAsMeUserMappingDTO addPlantAsMeUserMappingDTO;
    private final UsersPlantsService usersPlantsService;

    public UsersController(UserService userService, AddNewUserMapping addNewUserMapping, FindUserByLastNameMappingDTO findUserByLastNameMappingDTO, PlantSearchService plantSearchService, AddPlantAsMeUserMappingDTO addPlantAsMeUserMappingDTO, UsersPlantsService usersPlantsService) {
        this.userService = userService;
        this.addNewUserMapping = addNewUserMapping;
        this.findUserByLastNameMappingDTO = findUserByLastNameMappingDTO;
        this.plantSearchService = plantSearchService;
        this.addPlantAsMeUserMappingDTO = addPlantAsMeUserMappingDTO;
        this.usersPlantsService = usersPlantsService;
    }

    private static final Logger logger = LoggerFactory.getLogger(UsersController.class);

    //add/create a new user in the db
    @PostMapping("/addNewUser")
    public ResponseEntity<ApiResponse<AddNewUserResponsDTO>> addNewUser(
            @RequestBody @Valid AddNewUserRequestDTO userDTO,
            BindingResult result,
            HttpServletRequest request){

        if(result.hasErrors()){
            // Skapa fältspecifika fel till att använda till frontend
            Map<String, String> fieldErrors = result.getFieldErrors().stream()
                    .collect(Collectors.toMap(
                            FieldError::getField,
                            FieldError::getDefaultMessage,
                            (existing, replacement) -> existing + " | " + replacement // Hantera flera fel på samma fält
                    ));

            //strukturerad logg för validationsexcetion (validations error in input frontend)
            logger.warn("event=register status=validation_fail user={} ip{} fieldError={}",
                    userDTO.getUserName(),
                    request.getRemoteAddr(),
                    fieldErrors);


            ApiResponse<AddNewUserResponsDTO> errorResponse = new ApiResponse<>(
                    "error",
                    "Validation failed, please check your input and try again.",
                    null
            );

            errorResponse.setFieldErrors(fieldErrors);

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(errorResponse);
        }

        try {
            Users newUser = userService.addNewUser(userDTO);
            AddNewUserResponsDTO responseDTO = addNewUserMapping.addNewUserResponsDTO(newUser);

            ApiResponse<AddNewUserResponsDTO> response = new ApiResponse<>(
                    "success",
                    "New user created successfully",
                    responseDTO
            );

            logger.info("New user created: {}", newUser.getUserName());

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        } catch (IllegalArgumentException e) {

            //strukturerad logg för kända validationsfel som kastas manuelt
            logger.warn("event=register status=illegal_arguments user={} ip={} type{} message{}",
                    userDTO.getUserName(),
                    request.getRemoteAddr(),
                    e.getClass().getSimpleName(),
                    e.getMessage());

            ApiResponse<AddNewUserResponsDTO> failedResponse = new ApiResponse<>(
                    "error",
                    "Invalid input",
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(failedResponse);

        } catch (Exception e) {

            //Strukturerad logg för okänt fel
            logger.error("event=register status=exception user={} ip={} type{} message={}",
                    userDTO.getUserName(),
                    request.getRemoteAddr(),
                    e.getClass().getSimpleName(),
                    e.getMessage(),e);

            ApiResponse<AddNewUserResponsDTO> errorResponse = new ApiResponse<>(
                    "error",
                    "Failed to add a new user",
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }

    }

    //search for a user by last name
    @GetMapping("/by-lastname/{lastName}")
    public ResponseEntity<ApiResponse<List<FindUserByLastNameResponseDTO>>>findUserByLastName
            (@PathVariable String lastName){

        try{
          FindUserByLastNameRequestDTO requestDTO = new FindUserByLastNameRequestDTO();
          requestDTO.setLastName(lastName);

          List<Users> users = userService.findUserByLastName(requestDTO);

          if(users.isEmpty()){
              ApiResponse<List<FindUserByLastNameResponseDTO>> noUsersResponse = new ApiResponse<>(
                      "Not found",
                      "No users found with last name: " + lastName,
                      new ArrayList<>()
              );
              return ResponseEntity
                      .status(HttpStatus.NOT_FOUND)
                      .body(noUsersResponse);
          }

          List<FindUserByLastNameResponseDTO> responseDTOList = findUserByLastNameMappingDTO.toResponseList(users);

          ApiResponse<List<FindUserByLastNameResponseDTO>> response = new ApiResponse<>(
                  "Success",
                  "Users found with last name: " + lastName,
                  responseDTOList
          );

          return ResponseEntity
                  .status(HttpStatus.OK)
                  .body(response);

      } catch (Exception e) {
            ApiResponse<List<FindUserByLastNameResponseDTO>> errorResponse = new ApiResponse<>(
                    "Error",
                    "Failed to search for users: " + e.getMessage(),
                    null
            );
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }

    }

    //Get all users as a list with pagination
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<Page<GetAllUsersRespondDTO>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size) {

        try {

            Pageable pageable = PageRequest.of(page, size);

            Page<GetAllUsersRespondDTO>userPage = userService.getAllUsers(pageable);

            ApiResponse<Page<GetAllUsersRespondDTO>> result = new ApiResponse<>(
                    "Success",
                    "This is a list of all users, 3 per page",
                    userPage
            );

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(result);

        } catch (Exception e) {

            //Strukturerad loggning
            logger.warn("event=register status=exception page={} size={} type={} message={}",
                    page,
                    size,
                    e.getClass().getSimpleName(),
                    e.getMessage(),
                    e);

            ApiResponse<Page<GetAllUsersRespondDTO>> error = new ApiResponse<>(
                    "Error",
                    "Something went wrong",
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }


    //Get information about user that is logged in
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileDTO>>  getCurrentUser(@AuthenticationPrincipal CustomUserDetails userDetails){

        try{
            UserProfileDTO dto = userService.getUserProfile(userDetails.getId());
            ApiResponse<UserProfileDTO>response = new ApiResponse<>(
                    "Success",
                    "Welcome " + dto.getUsername(),
                    dto
            );
            return ResponseEntity.status(HttpStatus.OK).body(response);
        }catch (Exception e){


            //strukturerad loggning
            logger.error("event=user_profile status=exception type={} message={}",
                    e.getClass().getSimpleName(),
                    e.getMessage(),
                    e);

            ApiResponse<UserProfileDTO> error = new ApiResponse<>(
                    "Error",
                    "failed to load profile. Please try again later",
                    null
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    //Get plants to the user that is logged in
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/my-plants")
    public ResponseEntity<ApiResponse<SearchPlantsByUserResponseDTO>> getMyPlants(
            @AuthenticationPrincipal CustomUserDetails userDetails){

        try{
            SearchPlantsByUserReqestDTO reqestDTO = new SearchPlantsByUserReqestDTO();
            reqestDTO.setUserName(userDetails.getUsername());

            SearchPlantsByUserResponseDTO responseDTO = plantSearchService.searchByUser(reqestDTO);

            if(responseDTO.getPlantCount()== 0){
                ApiResponse<SearchPlantsByUserResponseDTO> emptyResponse = new ApiResponse<>(
                        "Success",
                        "You still have no plants to exchange",
                        responseDTO
                );
                return ResponseEntity.ok(emptyResponse);
            }
            ApiResponse<SearchPlantsByUserResponseDTO> successResponse = new ApiResponse<>(
                    "Success",
                    "Your collection of plants",
                    responseDTO
            );
            return ResponseEntity.status(HttpStatus.OK).body(successResponse);

        }catch (Exception e){
            //log detail error on the server side
            logger.error("Failed to load plants: ", e);

            ApiResponse<SearchPlantsByUserResponseDTO> errorResponse = new ApiResponse<>(
                    "Error",
                    "Failed to load plants",
                    null
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    //loged in user can add a plant
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/me-upload-plant")
    public ResponseEntity<ApiResponse<AddPlantsAsMeResponseDTO>> meAddNewPlant(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid AddPlantsAsMeRequestDTO dto,
            BindingResult result
    ) {

        //Handeling validation errors first
        if(result.hasErrors()){
            String errorMessage = result.getAllErrors().stream()
                    .map(ObjectError::getDefaultMessage)
                    .collect(Collectors.joining(", "));

            logger.warn("Validation failed for user {}: {}", userDetails.getUsername(),errorMessage);

            ApiResponse<AddPlantsAsMeResponseDTO> errorResponse = new ApiResponse<>(
                    "error",
                    errorMessage,
                    null
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }

        try {
            Users user = new Users();
            user.setId(userDetails.getId());
            user.setUserName(userDetails.getUsername());

            UsersPlants usersPlants = usersPlantsService.meAddNewPlant(dto, user);
            AddPlantsAsMeResponseDTO responseDTO = addPlantAsMeUserMappingDTO.toResponseDTO(usersPlants);

            ApiResponse<AddPlantsAsMeResponseDTO> response = new ApiResponse<>(
                    "success",
                    "A new plant was successfully added to your collection!",
                    responseDTO
            );

            //logger.info("New plant added by user {}: {}", user.getUserName(),usersPlants);
            logger.info("New plant added :{} by user {}",
                    usersPlants.getPlant().getName(),
                    user.getUserName());

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {

            logger.warn("Invalid input while creating plant for user {}: {}", userDetails.getUsername(), e.getMessage());

            ApiResponse<AddPlantsAsMeResponseDTO> errorResponse = new ApiResponse<>(
                    "error",
                    "Invalid input",
                    null
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);

        } catch (Exception e) {

            logger.error("Failed to create plant for user {}", userDetails.getUsername(),e);

            ApiResponse<AddPlantsAsMeResponseDTO> errorResponse = new ApiResponse<>(
                    "error",
                    "Failed to create plant. Please try again later.",
                    null
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }


    @GetMapping("/all2")
    public ResponseEntity<List<GetAllUsersRespondDTO>> getAllUsers2(){
        List<GetAllUsersRespondDTO>users = userService.getAllUsersWhitOutPagination();
        return ResponseEntity.ok(users);
    }


}
