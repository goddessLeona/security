package com.example.ProjectSpringBoot.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Plants {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String type;

    @OneToMany(mappedBy = "plant")
    private List<UsersPlants> usersPlants = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "exchangePlant")
    private List<Exchange_items> exchangeItem;

    public Plants() {
    }

    public Plants(Long id, String name, String type) {
        this.id = id;
        this.name = name;
        this.type = type;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<UsersPlants> getUsersPlants() {
        return usersPlants;
    }

    public void setUsersPlants(List<UsersPlants> usersPlants) {
        this.usersPlants = usersPlants;
    }

    public List<Exchange_items> getExchangeItem() {
        return exchangeItem;
    }

    public void setExchangeItem(List<Exchange_items> exchangeItem) {
        this.exchangeItem = exchangeItem;
    }

    @Override
    public String toString() {
        return "Plants{" +
                "name='" + name + '\'' +
                '}';
    }
}
