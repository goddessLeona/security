package com.example.ProjectSpringBoot.Entities;

import jakarta.persistence.*;

@Entity
public class Exchange_items {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "exchange_offer_id")
    private Exchange_offers offerId;

    @ManyToOne
    @JoinColumn(name = "exchange_plant_id")
    private Plants exchangePlant;

    @ManyToOne
    @JoinColumn(name = "owner_user_id")
    private Users ownerUser;

    @Enumerated(EnumType.STRING)
    private Enums.Exchange exchange;

    public Exchange_items() {
    }

    public Enums.Exchange getExchange() {
        return exchange;
    }

    public void setExchange(Enums.Exchange exchange) {
        this.exchange = exchange;
    }

    public Users getOwnerUser() {
        return ownerUser;
    }

    public void setOwnerUser(Users ownerUser) {
        this.ownerUser = ownerUser;
    }

    public Plants getExchangePlant() {
        return exchangePlant;
    }

    public void setExchangePlant(Plants exchangePlant) {
        this.exchangePlant = exchangePlant;
    }

    public Exchange_offers getOfferId() {
        return offerId;
    }

    public void setOfferId(Exchange_offers offerId) {
        this.offerId = offerId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
