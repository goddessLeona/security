package com.example.ProjectSpringBoot.ResponseDTO;

public class PlantSummeryToSearchResponseDTO {

    private String name;

    private String description;
    private Long stock;

    public PlantSummeryToSearchResponseDTO() {
    }

    public PlantSummeryToSearchResponseDTO(String name, String description, Long stock) {
        this.name = name;
        this.description = description;
        this.stock = stock;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getStock() {
        return stock;
    }

    public void setStock(Long stock) {
        this.stock = stock;
    }
}
