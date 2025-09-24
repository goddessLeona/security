package com.example.ProjectSpringBoot.RequestsDTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AddPlantAsUserRequestDTO {

    @NotBlank(message = "User name is required")
    @Size(max =50, message = "Username can not be longer than 50 characters")
    private String userName;

    @NotBlank(message = "Name of plant required")
    @Size(max =50, message = "The name of plant can not be longer than 50 characters")
    private String name;

    @NotBlank(message = "type is required, could be perenn or annual...")
    @Size(max =50, message = "The name of Type can not be longer than 50 characters")
    private String type;

    @Size(max = 500, message = "Description can not be longer than 500 characters")
    private String description;

    @NotNull(message = "stock is required")
    @Min(value = 1, message= "Stock have to be at least 1")
    private Long stock;

    public AddPlantAsUserRequestDTO() {
    }

    public AddPlantAsUserRequestDTO(String userName, String name, String type, String description, Long stock) {
        this.userName = userName;
        this.name = name;
        this.type = type;
        this.description = description;
        this.stock = stock;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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
