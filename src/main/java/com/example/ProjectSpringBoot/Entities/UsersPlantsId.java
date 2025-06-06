package com.example.ProjectSpringBoot.Entities;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class UsersPlantsId implements Serializable {

    private Long userId;
    private Long plantId;

    public UsersPlantsId() {
    }

    public UsersPlantsId(Long userId, Long plantId) {
        this.userId = userId;
        this.plantId = plantId;
    }

    // Must implement equals and hashCode!
    // not exactly sure about this part. was way to complicated for me. But did not work if I
    // did not add it.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UsersPlantsId)) return false;
        UsersPlantsId that = (UsersPlantsId) o;
        return Objects.equals(userId, that.userId) &&
                Objects.equals(plantId, that.plantId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, plantId);
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getPlantId() {
        return plantId;
    }

    public void setPlantId(Long plantId) {
        this.plantId = plantId;
    }
}
