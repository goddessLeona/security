package com.example.ProjectSpringBoot.Repository;

import com.example.ProjectSpringBoot.Entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role,Long> {
    Optional<Role>findByRole(String role);
}
