package com.example.ProjectSpringBoot.RequestsDTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public class ExchangeOfferRequestDTO {

    @NotBlank(message= "The senders user name is required")
    @Size (max =50, message= "The senders username can not be longer than 50 characters")
    private String userNameSender;

    @NotBlank(message = "The user name of the receiver is required")
    @Size (max =50, message= "The receivers username can not be longer than 50 characters")
    private String userNameReceiver;

    // have default of 7 day if null
    @Max(value = 90, message = "You can not add more than max 90 days ")
    private Long validForDays;

    @NotNull(message = "for an exchange the exchange items have to be filled in")
    private List<ExchangeItemsDTO> items;

    public ExchangeOfferRequestDTO() {
    }

    public ExchangeOfferRequestDTO(String userNameSender, String userNameReceiver, Long validForDays, List<ExchangeItemsDTO> items) {
        this.userNameSender = userNameSender;
        this.userNameReceiver = userNameReceiver;
        this.validForDays = validForDays;
        this.items = items;
    }

    public String getUserNameSender() {
        return userNameSender;
    }

    public void setUserNameSender(String userNameSender) {
        this.userNameSender = userNameSender;
    }

    public String getUserNameReceiver() {
        return userNameReceiver;
    }

    public void setUserNameReceiver(String userNameReceiver) {
        this.userNameReceiver = userNameReceiver;
    }

    public Long getValidForDays() {
        return validForDays;
    }

    public void setValidForDays(Long validForDays) {
        this.validForDays = validForDays;
    }

    public List<ExchangeItemsDTO> getItems() {
        return items;
    }

    public void setItems(List<ExchangeItemsDTO> items) {
        this.items = items;
    }
}
