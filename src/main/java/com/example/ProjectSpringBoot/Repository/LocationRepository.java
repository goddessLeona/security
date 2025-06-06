package com.example.ProjectSpringBoot.Repository;

import com.example.ProjectSpringBoot.Entities.Locations;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LocationRepository extends JpaRepository<Locations,Long> {


   @Query("SELECT loc.id FROM Locations loc WHERE LOWER(loc.city) = LOWER(:city) AND LOWER(loc.state) = LOWER(:state)")
   Optional<Long> findIdByCityAndState(@Param("city") String city, @Param("state") String state);

}
