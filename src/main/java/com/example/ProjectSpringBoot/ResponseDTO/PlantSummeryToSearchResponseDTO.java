package com.example.ProjectSpringBoot.ResponseDTO;

public class PlantSummeryToSearchResponseDTO {

    private Long id;

    private String name;
    private String description;
    private Long stock;

    public PlantSummeryToSearchResponseDTO() {
    }

    public PlantSummeryToSearchResponseDTO(Long id, String name, String description, Long stock) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.stock = stock;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
