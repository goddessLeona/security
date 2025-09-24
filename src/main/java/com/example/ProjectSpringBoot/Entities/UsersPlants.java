package com.example.ProjectSpringBoot.Entities;

import jakarta.persistence.*;

@Entity
@Table(name = "users_plants")
public class UsersPlants {

    @EmbeddedId
    private UsersPlantsId id = new UsersPlantsId();

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name = "user_id")
    private Users user;

    @ManyToOne
    @MapsId("plantId")
    @JoinColumn(name= "plant_id")
    private Plants plant;

    private String description;
    private Long stock;

    public UsersPlants() {
    }

    public UsersPlantsId getId() {
        return id;
    }

    public void setId(UsersPlantsId id) {
        this.id = id;
    }

    public Users getUser() {
        return user;
    }

    public void setUser(Users user) {
        this.user = user;
    }

    public Plants getPlant() {
        return plant;
    }

    public void setPlant(Plants plant) {
        this.plant = plant;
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

    @Override
    public String toString() {
        return "UsersPlants{" +
                "plant=" + plant +
                '}';
    }
}
