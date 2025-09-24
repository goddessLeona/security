package com.example.ProjectSpringBoot.RequestsDTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AddPlantsAsMeRequestDTO {

    @NotBlank(message = "Name of plant required")
    @Size(max =50, message = "The name of plant can not be longer than 50 characters")
    private String name;

    @NotBlank(message = "Type is required, ex. perennial or annual")
    @Size(max =50, message = "The name of Type can not be longer than 50 characters")
    private String type;

    @Size(max = 500, message = "Description can not be longer than 500 characters")
    private String description;

    @NotNull(message = "Stock is required")
    @Min(value= 1, message = "stock must be at least 1 plant")
    private Long stock;

    public AddPlantsAsMeRequestDTO() {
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
