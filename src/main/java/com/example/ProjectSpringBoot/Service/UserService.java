package com.example.ProjectSpringBoot.Service;

import com.example.ProjectSpringBoot.Entities.Locations;
import com.example.ProjectSpringBoot.Entities.Users;
import com.example.ProjectSpringBoot.MappingDTO.AddNewUserMapping;
import com.example.ProjectSpringBoot.MappingDTO.UserMapper;
import com.example.ProjectSpringBoot.Repository.LocationRepository;
import com.example.ProjectSpringBoot.Repository.UsersRepository;
import com.example.ProjectSpringBoot.RequestsDTO.AddNewUserRequestDTO;
import com.example.ProjectSpringBoot.RequestsDTO.FindUserByLastNameRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.FindUserByLastNameResponseDTO;
import com.example.ProjectSpringBoot.ResponseDTO.GetAllUsersRespondDTO;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Service
public class UserService {

    private UsersRepository usersRepository;
    private LocationRepository locationRepository;
    private AddNewUserMapping addNewUserMapping;
    private UserMapper userMapper;

    public UserService(UsersRepository usersRepository, LocationRepository locationRepository, AddNewUserMapping addNewUserMapping, UserMapper userMapper) {
        this.usersRepository = usersRepository;
        this.locationRepository = locationRepository;
        this.addNewUserMapping = addNewUserMapping;
        this.userMapper = userMapper;
    }

    //Add a new user, add new location if not in db. If location already exist in db reuse location id
    public Users addNewUser(AddNewUserRequestDTO userDTO) {

        String city = userDTO.getCity().trim().toLowerCase();
        String state = userDTO.getState().trim().toLowerCase();

        Optional<Long> locationIdOpt = locationRepository.findIdByCityAndState(city, state);

        Locations location;

        // check if location exist in the db or not
        if (locationIdOpt.isPresent()) {
            location = new Locations();
            location.setId(locationIdOpt.get());

        } else {
            //Create and save new location
            location = new Locations(city, state);
            location = locationRepository.save(location);
        }

        //saves and map the new user
        Users user = addNewUserMapping.toEntity(userDTO, location);
        Users savedUser = usersRepository.save(user);

        return usersRepository.findByIdWithLocation(savedUser.getId())
                .orElseThrow(()-> new RuntimeException("User not found"));
    }


    // find a user by last name
    public List<Users> findUserByLastName(FindUserByLastNameRequestDTO userDto){

        return usersRepository.findByLastNameContainingIgnoreCase(userDto.getLastName());
    }

    //Get a list of all users
    //Use pagination
    public Page<GetAllUsersRespondDTO> getAllUsers(Pageable pageable){

        Page<Users> usersPage = usersRepository.findAll(pageable);

        List<GetAllUsersRespondDTO> dtoList = userMapper.toDTOList(usersPage.getContent());

        return new PageImpl<>(dtoList,pageable, usersPage.getTotalElements());
    }


}
