package com.example.ProjectSpringBoot;

import com.example.ProjectSpringBoot.Entities.*;
import com.example.ProjectSpringBoot.MappingDTO.ExchangeOfferMapping;
import com.example.ProjectSpringBoot.Repository.*;
import com.example.ProjectSpringBoot.RequestsDTO.ExchangeItemsDTO;
import com.example.ProjectSpringBoot.RequestsDTO.ExchangeOfferRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.ExchangeOfferResponseDTO;
import com.example.ProjectSpringBoot.Service.ExchangeService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

public class UnitTestCreateExchangeOffer {

    @Test
    public void testCreateExchangeOffer(){

        //Arrange

        ExchangeOfferMapping mockingExchangeOffer = mock(ExchangeOfferMapping.class);
        Exchange_offersRepository mockingExchangeOfferRepository = mock(Exchange_offersRepository.class);
        ExchangeItemRepository mockExchangeItemRepository = mock(ExchangeItemRepository.class);
        UsersRepository mockUsersRepository = mock(UsersRepository.class);
        PlantRepository mockPlantsRepository = mock(PlantRepository.class);
        UsersPlantsRepository mockUsersPlantsRepository = mock(UsersPlantsRepository.class);

        ExchangeService service = new ExchangeService(
                mockingExchangeOffer,
                mockingExchangeOfferRepository,
                mockExchangeItemRepository,
                mockUsersRepository,
                mockPlantsRepository,
                mockUsersPlantsRepository
        );

        // add dummy data in the request DTO
        ExchangeItemsDTO offerItemDTO = new ExchangeItemsDTO();
        offerItemDTO.setOwnerUserName("Anna");
        offerItemDTO.setPlantId(1L);
        offerItemDTO.setExchangeType(Enums.Exchange.OFFER);

        ExchangeItemsDTO wantItemDTO = new ExchangeItemsDTO();
        wantItemDTO.setOwnerUserName("Bengt");
        wantItemDTO.setPlantId(4L);
        wantItemDTO.setExchangeType(Enums.Exchange.WANT);

        ExchangeOfferRequestDTO requestDTO = new ExchangeOfferRequestDTO();
        requestDTO.setValidForDays(7L);
        requestDTO.setItems(Arrays.asList(offerItemDTO,wantItemDTO));

        //Create mock returns for the Dummy data

        Exchange_offers offerEntity = new Exchange_offers();
        Exchange_offers savedOffer = new Exchange_offers();
        savedOffer.setId(100L);

        Users userAnna = new Users();
        userAnna.setUserName("Anna");
        Users userBengt = new Users();
        userBengt.setUserName("Bengt");

        Plants plant1 = new Plants();
        plant1.setId(1L);
        plant1.setName("Tulip");
        Plants plant2 = new Plants();
        plant2.setId(4L);
        plant2.setName("Rose");

        Exchange_items itemOffer = new Exchange_items();
        itemOffer.setExchange(Enums.Exchange.OFFER);

        Exchange_items itemWant = new Exchange_items();
        itemWant.setExchange(Enums.Exchange.WANT);

        // mock

        when(mockingExchangeOffer.toEntity(requestDTO)).thenReturn(offerEntity);
        when(mockingExchangeOfferRepository.save(offerEntity)).thenReturn(savedOffer);

        when(mockUsersRepository.findByUserName("Anna")).thenReturn(Optional.of(userAnna));
        when(mockUsersRepository.findByUserName("Bengt")).thenReturn(Optional.of(userBengt));

        when(mockPlantsRepository.findById(1L)).thenReturn(Optional.of(plant1));
        when(mockPlantsRepository.findById(4L)).thenReturn(Optional.of(plant2));

        when(mockingExchangeOffer.toEntity(offerItemDTO,userAnna,plant1)).thenReturn(itemOffer);
        when(mockingExchangeOffer.toEntity(wantItemDTO,userBengt,plant2)).thenReturn(itemWant);

        ExchangeOfferResponseDTO expectedResponse = new ExchangeOfferResponseDTO();
        expectedResponse.setUserNameSender("Anna");
        expectedResponse.setPlantRequested("Tulip");
        expectedResponse.setUserNameReceiver("Bengt");
        expectedResponse.setPlantOffered("Rose");
        expectedResponse.setStatus(Enums.ExchangeStatus.PENDING);
        expectedResponse.setOfferCreated(LocalDateTime.now());
        expectedResponse.setExpireAt(LocalDateTime.now().plusDays(7));

        when(mockingExchangeOffer.responseDTO(savedOffer,itemOffer,itemWant)).thenReturn(expectedResponse);

        //Act

        ExchangeOfferResponseDTO actualResponse = service.exchangeOffer(requestDTO);

        //Assert

        assertNotNull(actualResponse);
        assertEquals("Anna", actualResponse.getUserNameSender());
        assertEquals("Bengt", actualResponse.getUserNameReceiver());
        assertEquals("Tulip",actualResponse.getPlantRequested());
        assertEquals("Rose",actualResponse.getPlantOffered());
        assertEquals(Enums.ExchangeStatus.PENDING,actualResponse.getStatus());
        assertNotNull(actualResponse.getOfferCreated());
        assertNotNull(actualResponse.getExpireAt());

        verify(mockingExchangeOfferRepository).save(offerEntity);
        verify(mockExchangeItemRepository).saveAll(anyList());

    }
}
