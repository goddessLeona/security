package com.example.ProjectSpringBoot.RequestsDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ReplyOfferRequestDTO {

    @NotBlank
    private String userName;
    @NotNull
    private Long offerId;
    @NotBlank
    private String replyToOffer;

    public ReplyOfferRequestDTO() {
    }

    public ReplyOfferRequestDTO(String userName, Long offerId, String replyToOffer) {
        this.userName = userName;
        this.offerId = offerId;
        this.replyToOffer = replyToOffer;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Long getOfferId() {
        return offerId;
    }

    public void setOfferId(Long offerId) {
        this.offerId = offerId;
    }

    public String getReplyToOffer() {
        return replyToOffer;
    }

    public void setReplyToOffer(String replyToOffer) {
        this.replyToOffer = replyToOffer;
    }
}
