package com.example.ProjectSpringBoot.ResponseDTO;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class SearchPlantsByNameResponseDTO {

    private String userName;
    private String city;
    private Long available;

    public SearchPlantsByNameResponseDTO(String userName, String city, Long available) {
        this.userName = userName;
        this.city = city;
        this.available = available;
    }

    public SearchPlantsByNameResponseDTO() {
    }
}
