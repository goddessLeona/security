package com.example.ProjectSpringBoot.RequestsDTO;

public class FindUserByLastNameRequestDTO {

    private String lastName;

    public FindUserByLastNameRequestDTO() {
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
}
