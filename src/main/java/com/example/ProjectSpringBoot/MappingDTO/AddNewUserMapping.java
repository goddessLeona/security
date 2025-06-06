package com.example.ProjectSpringBoot.MappingDTO;

import com.example.ProjectSpringBoot.Entities.Locations;
import com.example.ProjectSpringBoot.Entities.Users;
import com.example.ProjectSpringBoot.Repository.LocationRepository;
import com.example.ProjectSpringBoot.RequestsDTO.AddNewUserRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.AddNewUserResponsDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AddNewUserMapping {

    private final LocationRepository locationRepository;

    public AddNewUserMapping(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    public Users toEntity(AddNewUserRequestDTO dto, Locations locations){

        if(dto.getEmail()== null || dto.getUserName()== null){
            throw new IllegalArgumentException("email and username are required");
        }

        if(locations== null){
            throw new IllegalArgumentException("Location can not be null");
        }

        Users users = new Users();

        users.setFirstName(dto.getFirst_name());
        users.setLastName(dto.getLast_name());
        users.setEmail(dto.getEmail());
        users.setUserName(dto.getUserName());
        users.setPassword(dto.getPassword());

        users.setLocation(locations);

        users.setRegistrationAt(LocalDateTime.now());

        return users;

    }

    public AddNewUserResponsDTO addNewUserResponsDTO(Users users){

        Locations locations = users.getLocation();

        String city = (locations !=null) ? locations.getCity():"Unknown city";
        String state = (locations !=null) ? locations.getState() : "Unknown state";

        return new AddNewUserResponsDTO(
                users.getId(),
                users.getFirstName(),
                users.getLastName(),
                users.getEmail(),
                users.getUserName(),
                city,
                state,
                users.getRegistrationAt()
        );
    }

}
