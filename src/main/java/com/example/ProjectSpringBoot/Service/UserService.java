package com.example.ProjectSpringBoot.Service;

import com.example.ProjectSpringBoot.Entities.Locations;
import com.example.ProjectSpringBoot.Entities.Role;
import com.example.ProjectSpringBoot.Entities.Users;
import com.example.ProjectSpringBoot.MappingDTO.AddNewUserMapping;
import com.example.ProjectSpringBoot.MappingDTO.UserMapper;
import com.example.ProjectSpringBoot.Repository.LocationRepository;
import com.example.ProjectSpringBoot.Repository.UsersRepository;
import com.example.ProjectSpringBoot.RequestsDTO.AddNewUserRequestDTO;
import com.example.ProjectSpringBoot.RequestsDTO.FindUserByLastNameRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.GetAllUsersRespondDTO;
import com.example.ProjectSpringBoot.ResponseDTO.UserProfileDTO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
public class UserService {

    private UsersRepository usersRepository;
    private LocationRepository locationRepository;
    private AddNewUserMapping addNewUserMapping;
    private UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UsersRepository usersRepository, LocationRepository locationRepository, AddNewUserMapping addNewUserMapping, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.usersRepository = usersRepository;
        this.locationRepository = locationRepository;
        this.addNewUserMapping = addNewUserMapping;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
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
        //hash the password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));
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

    //Get a list of all users
    @PreAuthorize("hasRole('USER')")
    public List<GetAllUsersRespondDTO> getAllUsersWhitOutPagination(){

        List <Users> users = usersRepository.findAll();

        return userMapper.toDTOList(users);
    }

    // get profile about a user by user id
    @PreAuthorize("#id == authentication.principal.id")
    public UserProfileDTO getUserProfile(Long id){
        Users user = usersRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("User not found with id " + id));

        UserProfileDTO dto = new UserProfileDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUserName());
        dto.setRoles(user.getRoles().stream()
                .map(Role::getRole)
                .collect(Collectors.toList())
        );

        return dto;
    }


}
