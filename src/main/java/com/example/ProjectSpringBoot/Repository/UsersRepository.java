package com.example.ProjectSpringBoot.Repository;

import com.example.ProjectSpringBoot.Entities.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsersRepository extends JpaRepository<Users,Long> {

    @Query(value = "SELECT * FROM users WHERE LOWER(last_name) LIKE LOWER(CONCAT('%', :lastName, '%'))", nativeQuery = true)
    List<Users> findByLastNameContainingIgnoreCase(@Param("lastName") String lastName);

    @Query("SELECT u FROM Users u JOIN FETCH u.location WHERE u.id = :id")
    Optional<Users> findByIdWithLocation(@Param("id")Long id);

    Optional<Users> findByUserName(String userName);

    Optional<Users> findByEmail(String email);

    Optional<Users> findById (Long id);

}
