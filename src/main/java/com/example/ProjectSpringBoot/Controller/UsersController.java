package com.example.ProjectSpringBoot.Controller;

import com.example.ProjectSpringBoot.ApiResponse;
import com.example.ProjectSpringBoot.Entities.Users;
import com.example.ProjectSpringBoot.MappingDTO.AddNewUserMapping;
import com.example.ProjectSpringBoot.MappingDTO.FindUserByLastNameMappingDTO;
import com.example.ProjectSpringBoot.RequestsDTO.AddNewUserRequestDTO;
import com.example.ProjectSpringBoot.RequestsDTO.FindUserByLastNameRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.AddNewUserResponsDTO;
import com.example.ProjectSpringBoot.ResponseDTO.FindUserByLastNameResponseDTO;
import com.example.ProjectSpringBoot.ResponseDTO.GetAllUsersRespondDTO;
import com.example.ProjectSpringBoot.Service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UsersController {

    private final UserService userService;
    private final AddNewUserMapping addNewUserMapping;
    private final FindUserByLastNameMappingDTO findUserByLastNameMappingDTO;

    public UsersController(UserService userService, AddNewUserMapping addNewUserMapping, FindUserByLastNameMappingDTO findUserByLastNameMappingDTO) {
        this.userService = userService;
        this.addNewUserMapping = addNewUserMapping;
        this.findUserByLastNameMappingDTO = findUserByLastNameMappingDTO;
    }

    private static final Logger logger = LoggerFactory.getLogger(UsersController.class);

    //add/create a new user in the db
    @PostMapping("/addNewUser")
    public ResponseEntity<ApiResponse<AddNewUserResponsDTO>> addNewUser(@RequestBody @Valid AddNewUserRequestDTO userDTO){
        try{

            Users newUser = userService.addNewUser(userDTO);
            AddNewUserResponsDTO responseDTO = addNewUserMapping.addNewUserResponsDTO(newUser);

            ApiResponse<AddNewUserResponsDTO> response = new ApiResponse<>(
                    "success",
                    "new user got created successfully",
                    responseDTO
            );

            logger.info("New user got created: {}", newUser.getUserName());

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        }catch (IllegalArgumentException e) {
            logger.warn("Validation failed {}", e.getMessage());

            ApiResponse<AddNewUserResponsDTO> failedResponse = new ApiResponse<>(
                    "error",
                    "invalid input: " + e.getMessage(),
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(failedResponse);

        } catch (Exception e) {
            logger.error("Failed to add a new user :(,", e);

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
            ApiResponse<Page<GetAllUsersRespondDTO>> error = new ApiResponse<>(
                    "Error",
                    "Somthing whent wrong",
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }
}
