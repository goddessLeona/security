package com.example.ProjectSpringBoot.ResponseDTO;

public class SearchPlantsByCityResponsDTO {

    private String userName;

    private String city;

    private String name;

    private String description;
    private Long stock;

    public SearchPlantsByCityResponsDTO() {
    }

    public SearchPlantsByCityResponsDTO(String userName, String city, String name, String description, Long stock) {
        this.userName = userName;
        this.city = city;
        this.name = name;
        this.description = description;
        this.stock = stock;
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
