package com.example.ProjectSpringBoot.Repository;

import com.example.ProjectSpringBoot.Entities.Plants;
import com.example.ProjectSpringBoot.Entities.Users;
import com.example.ProjectSpringBoot.Entities.UsersPlants;
import com.example.ProjectSpringBoot.Entities.UsersPlantsId;
import com.example.ProjectSpringBoot.MappingDTO.SearchPlantByNameMapping;
import com.example.ProjectSpringBoot.ResponseDTO.SearchPlantsByNameResponseDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsersPlantsRepository extends JpaRepository<UsersPlants, UsersPlantsId> {

    List<UsersPlants> findByUserLocationCity(String city);

    List<UsersPlants> findByUserUserName(String userName);

    //Not sure exactly way I needed this but did not work without this extra query and params, thanks ai.
    @Query("SELECT up FROM UsersPlants up WHERE up.user.id = :userId AND up.plant.id = :plantId")
    Optional<UsersPlants> findByUserIdAndPlantId(@Param("userId") Long userId,@Param("plantId") Long plantId);

    //custom response to getAllPlants joining many tables from db
    @Query("SELECT new com.example.ProjectSpringBoot.ResponseDTO.SearchPlantsByNameResponseDTO(u.userName, loc.city, up.stock) " +
            "FROM UsersPlants up " +
            "JOIN up.user u " +
            "JOIN u.location loc " +
            "JOIN up.plant p " +
            "WHERE LOWER(p.name) = LOWER(:plantName) AND up.stock > 0")
    List<SearchPlantsByNameResponseDTO> findUsersWithPlantsInStock(@Param("plantName") String plantName);

    List<UsersPlants> findByPlantName(String name);

    @Query("SELECT up FROM UsersPlants up WHERE up.plant.id = :plantId")
    Optional<UsersPlants> findByPlantId(@Param("plantId") Long plantId);


    Optional<UsersPlants> findByUserAndPlant(Users user, Plants plant);

}
