package com.example.ProjectSpringBoot.RequestsDTO;

public class SearchPlantsByNameRequestDTO {

    private String name;

    public SearchPlantsByNameRequestDTO() {
    }

    public SearchPlantsByNameRequestDTO(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
