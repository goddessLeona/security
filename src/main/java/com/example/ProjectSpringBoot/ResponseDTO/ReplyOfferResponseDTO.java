package com.example.ProjectSpringBoot.ResponseDTO;

import com.example.ProjectSpringBoot.Entities.Enums;

public class ReplyOfferResponseDTO {

    private Long offerId;
    private String status;

    public ReplyOfferResponseDTO() {
    }

    public ReplyOfferResponseDTO(Long offerId, String status) {
        this.offerId = offerId;
        this.status = status;
    }

    public Long getOfferId() {
        return offerId;
    }

    public void setOfferId(Long offerId) {
        this.offerId = offerId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
