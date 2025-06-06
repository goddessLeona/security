package com.example.ProjectSpringBoot.ResponseDTO;

public class AddPlantAsUserResponseDTO {

    private String UserName;

    private String name;
    private String type;

    private String description;
    private Long stock;

    public AddPlantAsUserResponseDTO() {
    }

    public AddPlantAsUserResponseDTO(String userName, String name, String type, String description, Long stock) {
        UserName = userName;
        this.name = name;
        this.type = type;
        this.description = description;
        this.stock = stock;
    }

    public String getUserName() {
        return UserName;
    }

    public void setUserName(String userName) {
        UserName = userName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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
