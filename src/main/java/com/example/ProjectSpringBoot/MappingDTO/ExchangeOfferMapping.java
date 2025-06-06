package com.example.ProjectSpringBoot.MappingDTO;

import com.example.ProjectSpringBoot.Entities.*;
import com.example.ProjectSpringBoot.Repository.UsersRepository;
import com.example.ProjectSpringBoot.RequestsDTO.ExchangeItemsDTO;
import com.example.ProjectSpringBoot.RequestsDTO.ExchangeOfferRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.ExchangeOfferResponseDTO;
import static com.example.ProjectSpringBoot.CustomValidation.Validations.resolveValidDays;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ExchangeOfferMapping {

    private UsersRepository usersRepository;

    public ExchangeOfferMapping(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
    }

    public Exchange_offers toEntity(ExchangeOfferRequestDTO dto){
        Exchange_offers offer = new Exchange_offers();

        Users sender = usersRepository.findByUserName(dto.getUserNameSender())
                        .orElseThrow(()-> new RuntimeException("User not found"));

        offer.setOfferedByUser(sender);

        Users receiver = usersRepository.findByUserName(dto.getUserNameReceiver())
                        .orElseThrow(() ->new RuntimeException("user not found"));

        offer.setOfferedToUser(receiver);

        offer.setStatus(Enums.ExchangeStatus.PENDING);
        offer.setCreatedAt(LocalDateTime.now());

        //add default 7 days if null
        offer.setValidForDays(resolveValidDays(dto.getValidForDays()));

        return offer;

    }

    public Exchange_items toEntity(ExchangeItemsDTO dto, Users ownerUser, Plants plant){

        Exchange_items item = new Exchange_items();

        item.setOwnerUser(ownerUser);
        item.setExchangePlant(plant);
        item.setExchange(dto.getExchangeType());

        return item;
    }

    public ExchangeOfferResponseDTO responseDTO (Exchange_offers offers, Exchange_items offerItem, Exchange_items wantItem){

        return new ExchangeOfferResponseDTO(

                offers.getOfferedByUser().getUserName(),
                wantItem.getExchangePlant().getName(),
                offers.getOfferedToUser().getUserName(),
                offerItem.getExchangePlant().getName(),
                offers.getStatus(),
                offers.getCreatedAt(),
                offers.getCreatedAt().plusDays(offers.getValidForDays())
        );
    }

}
