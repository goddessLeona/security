package com.example.ProjectSpringBoot.RequestsDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReplyOfferRequestDTO {

    @NotBlank(message = "You have to fill in username" )
    @Size(max=50, message = "Username can max have 50 characters")
    private String userName;

    @NotNull(message= "you have to have a id nr")
    private Long offerId;

    @NotBlank(message= "you have to reply to the offer")
    @Size(max=8, message = "Reply must be 'yes' or 'no'")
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
