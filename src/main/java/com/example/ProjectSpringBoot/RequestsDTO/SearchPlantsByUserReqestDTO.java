package com.example.ProjectSpringBoot.RequestsDTO;

public class SearchPlantsByUserReqestDTO {

    private String userName;

    public SearchPlantsByUserReqestDTO() {
    }

    public SearchPlantsByUserReqestDTO(String userName) {
        this.userName = userName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
