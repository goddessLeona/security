package com.example.ProjectSpringBoot.Repository;

import com.example.ProjectSpringBoot.Entities.Plants;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlantRepository extends JpaRepository<Plants,Long> {

    Optional<Plants> findByName(String name);
}
