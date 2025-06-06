package com.example.ProjectSpringBoot.ResponseDTO;

import com.example.ProjectSpringBoot.Entities.Locations;
import com.example.ProjectSpringBoot.Entities.Users;

import java.time.LocalDateTime;

public class AddNewUserResponsDTO {


    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String userName;
    private String city;
    private String state;
    private LocalDateTime registratedAt;

    public AddNewUserResponsDTO() {
    }

    public AddNewUserResponsDTO(Long id, String firstName, String lastName, String email, String userName, String city, String state, LocalDateTime registratedAt) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.userName = userName;
        this.city = city;
        this.state = state;
        this.registratedAt = registratedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public LocalDateTime getRegistratedAt() {
        return registratedAt;
    }

    public void setRegistratedAt(LocalDateTime registratedAt) {
        this.registratedAt = registratedAt;
    }
}
