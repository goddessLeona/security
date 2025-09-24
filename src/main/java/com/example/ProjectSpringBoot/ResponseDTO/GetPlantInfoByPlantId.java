package com.example.ProjectSpringBoot.ResponseDTO;

public class GetPlantInfoByPlantId {

    private String name;
    private String ownerUserName;
    private String city;

    public GetPlantInfoByPlantId(String name, String ownerUserName, String city) {
        this.name = name;
        this.ownerUserName = ownerUserName;
        this.city = city;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOwnerUserName() {
        return ownerUserName;
    }

    public void setOwnerUserName(String ownerUserName) {
        this.ownerUserName = ownerUserName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
