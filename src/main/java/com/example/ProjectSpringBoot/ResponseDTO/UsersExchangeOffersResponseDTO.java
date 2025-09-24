package com.example.ProjectSpringBoot.ResponseDTO;

import com.example.ProjectSpringBoot.Entities.Enums;

public class UsersExchangeOffersResponseDTO {

    private Long exchangeId;
    private Enums.ExchangeStatus status;

    private String exchangeYourPlant;
    private String getPlant;

    private String senderUserName;

    public UsersExchangeOffersResponseDTO() {
    }

    public UsersExchangeOffersResponseDTO(Long exchangeId, Enums.ExchangeStatus status, String exchangeYourPlant, String getPlant, String senderUserName) {
        this.exchangeId = exchangeId;
        this.status = status;
        this.exchangeYourPlant = exchangeYourPlant;
        this.getPlant = getPlant;
        this.senderUserName = senderUserName;
    }

    public Long getExchangeId() {
        return exchangeId;
    }

    public void setExchangeId(Long exchangeId) {
        this.exchangeId = exchangeId;
    }

    public Enums.ExchangeStatus getStatus() {
        return status;
    }

    public void setStatus(Enums.ExchangeStatus status) {
        this.status = status;
    }

    public String getExchangeYourPlant() {
        return exchangeYourPlant;
    }

    public void setExchangeYourPlant(String exchangeYourPlant) {
        this.exchangeYourPlant = exchangeYourPlant;
    }

    public String getGetPlant() {
        return getPlant;
    }

    public void setGetPlant(String getPlant) {
        this.getPlant = getPlant;
    }

    public String getSenderUserName() {
        return senderUserName;
    }

    public void setSenderUserName(String senderUserName) {
        this.senderUserName = senderUserName;
    }
}
