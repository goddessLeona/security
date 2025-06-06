package com.example.ProjectSpringBoot.ResponseDTO;

import com.example.ProjectSpringBoot.Entities.Enums;

public class GetAllOffersResponseDTO {

    private Long offerId;
    private Enums.ExchangeStatus status;

    public GetAllOffersResponseDTO() {
    }

    public GetAllOffersResponseDTO(Long offerId, Enums.ExchangeStatus status) {
        this.offerId = offerId;
        this.status = status;
    }

    public Long getOfferId() {
        return offerId;
    }

    public void setOfferId(Long offerId) {
        this.offerId = offerId;
    }

    public Enums.ExchangeStatus getStatus() {
        return status;
    }

    public void setStatus(Enums.ExchangeStatus status) {
        this.status = status;
    }
}
