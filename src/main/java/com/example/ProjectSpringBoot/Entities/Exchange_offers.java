package com.example.ProjectSpringBoot.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Entity
public class Exchange_offers {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_time")
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private Enums.ExchangeStatus status;

    @ManyToOne
    @JoinColumn(name = "offered_by_user_id")
    private Users offeredByUser;

    @ManyToOne
    @JoinColumn(name = "offered_to_user_id")
    private Users offeredToUser;

    @Column(name= "valid_for_days")
    private Long validForDays;

    @JsonIgnore
    @OneToMany(mappedBy = "offerId")
    private List<Exchange_items> exchangeItems;

    public Exchange_offers() {
    }

    public Exchange_offers(Long id, LocalDateTime createdAt, Enums.ExchangeStatus status, Users offeredByUser,
                           Users offeredToUser, Long validForDays, List<Exchange_items> exchangeItems) {
        this.id = id;
        this.createdAt = createdAt;
        this.status = status;
        this.offeredByUser = offeredByUser;
        this.offeredToUser = offeredToUser;
        this.validForDays = validForDays;
        this.exchangeItems = exchangeItems;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Enums.ExchangeStatus getStatus() {
        return status;
    }

    public void setStatus(Enums.ExchangeStatus status) {
        this.status = status;
    }

    public Users getOfferedByUser() {
        return offeredByUser;
    }

    public void setOfferedByUser(Users offeredByUser) {
        this.offeredByUser = offeredByUser;
    }

    public Users getOfferedToUser() {
        return offeredToUser;
    }

    public void setOfferedToUser(Users offeredToUser) {
        this.offeredToUser = offeredToUser;
    }

    public Long getValidForDays() {
        return validForDays;
    }

    public void setValidForDays(Long validForDays) {
        this.validForDays = validForDays;
    }

    public List<Exchange_items> getExchangeItems() {
        return exchangeItems;
    }

    public void setExchangeItems(List<Exchange_items> exchangeItems) {
        this.exchangeItems = exchangeItems;
    }
}
