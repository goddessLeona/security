package com.example.ProjectSpringBoot.RequestsDTO;

import com.example.ProjectSpringBoot.Entities.Enums;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ExchangeItemsDTO {

    @NotNull(message = "plant id is required to for the exchange")
    private Long plantId;

    @NotBlank(message = "Owner user name is required for the exchange")
    @Size(max = 50, message = "The owners username can not be longer than 50 characters")
    private String ownerUserName;

    @NotNull(message = "Exchange type is required for the exchange")
    private Enums.Exchange exchangeType;

    public ExchangeItemsDTO() {
    }

    public ExchangeItemsDTO(Long plantId, String ownerUserName, Enums.Exchange exchangeType) {
        this.plantId = plantId;
        this.ownerUserName = ownerUserName;
        this.exchangeType = exchangeType;
    }

    public Long getPlantId() {
        return plantId;
    }

    public void setPlantId(Long plantId) {
        this.plantId = plantId;
    }

    public String getOwnerUserName() {
        return ownerUserName;
    }

    public void setOwnerUserName(String ownerUserName) {
        this.ownerUserName = ownerUserName;
    }

    public Enums.Exchange getExchangeType() {
        return exchangeType;
    }

    public void setExchangeType(Enums.Exchange exchangeType) {
        this.exchangeType = exchangeType;
    }
}
