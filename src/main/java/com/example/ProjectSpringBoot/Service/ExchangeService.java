package com.example.ProjectSpringBoot.Service;

import com.example.ProjectSpringBoot.CustomValidation.Validations;
import com.example.ProjectSpringBoot.Entities.*;
import com.example.ProjectSpringBoot.MappingDTO.ExchangeOfferMapping;
import com.example.ProjectSpringBoot.Repository.*;
import com.example.ProjectSpringBoot.RequestsDTO.ExchangeItemsDTO;
import com.example.ProjectSpringBoot.RequestsDTO.ExchangeOfferRequestDTO;
import com.example.ProjectSpringBoot.RequestsDTO.ReplyOfferRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.ExchangeOfferResponseDTO;
import com.example.ProjectSpringBoot.ResponseDTO.GetAllOffersResponseDTO;
import com.example.ProjectSpringBoot.ResponseDTO.ReplyOfferResponseDTO;
import com.example.ProjectSpringBoot.ResponseDTO.UsersExchangeOffersResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExchangeService {

    private final ExchangeOfferMapping exchangeOfferMapping;
    private final Exchange_offersRepository exchangeOffersRepository;
    private final ExchangeItemRepository exchangeItemRepository;
    private final UsersRepository usersRepository;
    private final PlantRepository plantRepository;
    private final UsersPlantsRepository usersPlantsRepository;

    public ExchangeService(ExchangeOfferMapping exchangeOfferMapping, Exchange_offersRepository exchangeOffersRepository, ExchangeItemRepository exchangeItemRepository, UsersRepository usersRepository, PlantRepository plantRepository, UsersPlantsRepository usersPlantsRepository) {
        this.exchangeOfferMapping = exchangeOfferMapping;
        this.exchangeOffersRepository = exchangeOffersRepository;
        this.exchangeItemRepository = exchangeItemRepository;
        this.usersRepository = usersRepository;
        this.plantRepository = plantRepository;
        this.usersPlantsRepository = usersPlantsRepository;
    }

    //Make an exchange offer
    @Transactional
    public ExchangeOfferResponseDTO exchangeOffer(ExchangeOfferRequestDTO requestOfferDTO) {

        Exchange_offers offer = exchangeOfferMapping.toEntity(requestOfferDTO);

        //manually set this fields as this is not added by external user
        offer.setStatus(Enums.ExchangeStatus.PENDING);
        offer.setCreatedAt(LocalDateTime.now());

        //save userOffer to the DB and get generated id nr.
        Exchange_offers savedOffer = exchangeOffersRepository.save(offer);

        // prepare placeholder for response mapping
        Exchange_items itemOffer = null;
        Exchange_items itemWant = null;
        List<Exchange_items> itemsToSave = new ArrayList<>();

        for (ExchangeItemsDTO itemsDTO : requestOfferDTO.getItems()){

            Users owner = usersRepository.findByUserName(itemsDTO.getOwnerUserName())
                    .orElseThrow(()-> new RuntimeException("User not found: " + itemsDTO.getOwnerUserName()));

            Plants plant = plantRepository.findById(itemsDTO.getPlantId())
                    .orElseThrow(()-> new RuntimeException("plant not found with ID: " + itemsDTO.getPlantId()));

            // check if the user have plants with plant id
            UsersPlants usersPlants = usersPlantsRepository
                    .findByUserAndPlant(owner,plant)
                    .orElseThrow(()-> new RuntimeException("User " + owner.getUserName()+ "does not own plant "+ plant.getName()));

            //check if the plant have stock
            if(usersPlants.getStock()== null || usersPlants.getStock()<= 0){
                throw new RuntimeException("Plant " + plant.getName() + "Is out of stock for user" + owner.getUserName());
            }

            Exchange_items item = exchangeOfferMapping.toEntity(itemsDTO,owner,plant);

            //Link item to the saved offer
            item.setOfferId(savedOffer);

            if(item.getExchange()== Enums.Exchange.OFFER){
                itemOffer = item;
            }else if(item.getExchange()== Enums.Exchange.WANT){
                itemWant = item;
            }

            itemsToSave.add(item);

        }

        // check so that both OFFER and WANT are present
        if(itemOffer == null || itemWant == null){
            throw new RuntimeException("Incomplete exchange offer: both OFFER and WANT must be present.");
        }

        // save item in the db
        exchangeItemRepository.saveAll(itemsToSave);

        return exchangeOfferMapping.responseDTO(savedOffer,itemOffer,itemWant);

    }

    //Reply to an exchange Offer
    @Transactional
    public ReplyOfferResponseDTO replyOffer(ReplyOfferRequestDTO requestDTO){

        Exchange_offers offer = exchangeOffersRepository.findById(requestDTO.getOfferId())
                .orElseThrow(()-> new RuntimeException("offer not found"));

        //check so that the user actually exist and part of the exchange offer
        Users user = usersRepository.findByUserName(requestDTO.getUserName())
                .orElseThrow(()-> new RuntimeException("User not found"));

        //Checking so it is the right user that reply
        if(!offer.getOfferedToUser().getId().equals(user.getId())){
            throw new RuntimeException("Unauthorized: only the receiver of the offer can reply.");
        }

        //update status based on reply
        String reply = requestDTO.getReplyToOffer().trim().toLowerCase();

        switch (reply){
            case "yes":
                offer.setStatus(Enums.ExchangeStatus.ACCEPTED);
                break;
            case "no":
                offer.setStatus(Enums.ExchangeStatus.CANCELLED);
                break;
            default:
                throw new RuntimeException("invalid reply: must be 'yes' or 'no'");
        }

        // save and update the new reply in the db
        exchangeOffersRepository.save(offer);

        //Make stock go down when offer get accepted
        if(offer.getStatus() == Enums.ExchangeStatus.ACCEPTED){

            List<Exchange_items> items = offer.getExchangeItems();

            if(items == null || items.isEmpty()){
                throw new RuntimeException("No exchange item in the offer");
            }

            for(Exchange_items item : items){
                if(item== null || item.getOwnerUser()== null|| item.getExchangePlant() == null){
                    throw new RuntimeException("Invalid exchange item data");
                }

                Validations.reduceStockValidator(
                        usersPlantsRepository,
                        item.getOwnerUser().getId(),
                        item.getExchangePlant().getId()
                );

            }
        }

        return new ReplyOfferResponseDTO(offer.getId(),offer.getStatus().name().toLowerCase());
    }

    //Get all exchange offers with the status
    public List<GetAllOffersResponseDTO> getAllExchangeOffers(){

        List<Exchange_offers> offers = exchangeOffersRepository.findAll();
        List<GetAllOffersResponseDTO>responseDTOS = new ArrayList<>();

        for(Exchange_offers offer: offers){
            GetAllOffersResponseDTO dto = new GetAllOffersResponseDTO();
            dto.setOfferId(offer.getId());
            dto.setStatus(offer.getStatus());

            responseDTOS.add(dto);
        }

        return responseDTOS ;

    }

    //User get all their exchange offers and the status
    public List<UsersExchangeOffersResponseDTO> getAllUsersOffers(String userName){

        List<Exchange_offers> offersFromDB = exchangeOffersRepository.findAllOffersByUserName(userName);
        List<UsersExchangeOffersResponseDTO> offers = new ArrayList<>();

        for(Exchange_offers offer : offersFromDB){

            if(offer.getOfferedByUser().getUserName().equals(userName)){
                continue;
            }

            UsersExchangeOffersResponseDTO dto = new UsersExchangeOffersResponseDTO();

            dto.setExchangeId(offer.getId());
            dto.setStatus(offer.getStatus());
            dto.setSenderUserName(offer.getOfferedByUser().getUserName());

            //get the info from the Exchange_item table
            List<Exchange_items> items = exchangeItemRepository.findByOfferId(offer.getId());

            if(items != null && !items.isEmpty()){
                for(Exchange_items item : items){

                    if(item.getOwnerUser().getUserName().equals(userName)){
                        dto.setExchangeYourPlant(item.getExchangePlant().getName());
                    }else{
                        dto.setGetPlant(item.getExchangePlant().getName());
                    }

                }
            }

            offers.add(dto);
        }

        return offers;
    }

}
