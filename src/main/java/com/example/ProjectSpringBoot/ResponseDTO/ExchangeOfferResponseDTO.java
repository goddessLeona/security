package com.example.ProjectSpringBoot.ResponseDTO;

import com.example.ProjectSpringBoot.Entities.Enums;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;


public class ExchangeOfferResponseDTO {

    private String userNameSender;
    private String plantRequested;

    private String userNameReceiver;
    private String plantOffered;

    private Enums.ExchangeStatus status;

    @JsonFormat(shape = JsonFormat.Shape.STRING,pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime offerCreated;
    @JsonFormat(shape = JsonFormat.Shape.STRING,pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireAt;

    public ExchangeOfferResponseDTO() {
    }

    public ExchangeOfferResponseDTO(String userNameSender, String plantRequested, String userNameReceiver, String plantOffered, Enums.ExchangeStatus status, LocalDateTime offerCreated, LocalDateTime expireAt) {
        this.userNameSender = userNameSender;
        this.plantRequested = plantRequested;
        this.userNameReceiver = userNameReceiver;
        this.plantOffered = plantOffered;
        this.status = status;
        this.offerCreated = offerCreated;
        this.expireAt = expireAt;
    }

    public String getUserNameSender() {
        return userNameSender;
    }

    public void setUserNameSender(String userNameSender) {
        this.userNameSender = userNameSender;
    }

    public String getPlantRequested() {
        return plantRequested;
    }

    public void setPlantRequested(String plantRequested) {
        this.plantRequested = plantRequested;
    }

    public String getUserNameReceiver() {
        return userNameReceiver;
    }

    public void setUserNameReceiver(String userNameReceiver) {
        this.userNameReceiver = userNameReceiver;
    }

    public String getPlantOffered() {
        return plantOffered;
    }

    public void setPlantOffered(String plantOffered) {
        this.plantOffered = plantOffered;
    }

    public Enums.ExchangeStatus getStatus() {
        return status;
    }

    public void setStatus(Enums.ExchangeStatus status) {
        this.status = status;
    }

    public LocalDateTime getOfferCreated() {
        return offerCreated;
    }

    public void setOfferCreated(LocalDateTime offerCreated) {
        this.offerCreated = offerCreated;
    }

    public LocalDateTime getExpireAt() {
        return expireAt;
    }

    public void setExpireAt(LocalDateTime expireAt) {
        this.expireAt = expireAt;
    }
}
