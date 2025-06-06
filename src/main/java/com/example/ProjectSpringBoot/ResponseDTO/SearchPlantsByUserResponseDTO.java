package com.example.ProjectSpringBoot.ResponseDTO;

import java.util.List;

public class SearchPlantsByUserResponseDTO {

    private String userName;
    private int plantCount;
    private List<PlantSummeryToSearchResponseDTO> plants;

    public SearchPlantsByUserResponseDTO() {
    }

    public SearchPlantsByUserResponseDTO(String userName, int plantCount, List<PlantSummeryToSearchResponseDTO> plants) {
        this.userName = userName;
        this.plantCount = plantCount;
        this.plants = plants;
    }

    public List<PlantSummeryToSearchResponseDTO> getPlants() {
        return plants;
    }

    public void setPlants(List<PlantSummeryToSearchResponseDTO> plants) {
        this.plants = plants;
    }

    public int getPlantCount() {
        return plantCount;
    }

    public void setPlantCount(int plantCount) {
        this.plantCount = plantCount;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
