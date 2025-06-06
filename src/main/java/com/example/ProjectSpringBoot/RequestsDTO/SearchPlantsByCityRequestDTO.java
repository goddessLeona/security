package com.example.ProjectSpringBoot.RequestsDTO;

public class SearchPlantsByCityRequestDTO {

    private String city;

    public SearchPlantsByCityRequestDTO() {
    }

    public SearchPlantsByCityRequestDTO(String city) {
        this.city = city;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
