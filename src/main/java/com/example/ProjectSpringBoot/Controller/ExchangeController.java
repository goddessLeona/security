package com.example.ProjectSpringBoot.Controller;

import com.example.ProjectSpringBoot.ApiResponse;
import com.example.ProjectSpringBoot.Entities.Exchange_items;
import com.example.ProjectSpringBoot.Entities.Exchange_offers;
import com.example.ProjectSpringBoot.MappingDTO.ExchangeOfferMapping;
import com.example.ProjectSpringBoot.RequestsDTO.ExchangeOfferRequestDTO;
import com.example.ProjectSpringBoot.RequestsDTO.ReplyOfferRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.ExchangeOfferResponseDTO;
import com.example.ProjectSpringBoot.ResponseDTO.GetAllOffersResponseDTO;
import com.example.ProjectSpringBoot.ResponseDTO.ReplyOfferResponseDTO;
import com.example.ProjectSpringBoot.ResponseDTO.UsersExchangeOffersResponseDTO;
import com.example.ProjectSpringBoot.Service.ExchangeService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exchange")
public class ExchangeController {

    private final ExchangeService exchangeService;
    private final ExchangeOfferMapping exchangeOfferMapping;

    public ExchangeController(ExchangeService exchangeService, ExchangeOfferMapping exchangeOfferMapping) {
        this.exchangeService = exchangeService;
        this.exchangeOfferMapping = exchangeOfferMapping;
    }

    private static final Logger logger = LoggerFactory.getLogger(ExchangeController.class);

    //make an exchange offer to another user
    @PostMapping("/offer")
    public ResponseEntity<ApiResponse<ExchangeOfferResponseDTO>> makeExchangeOffer(@RequestBody @Valid ExchangeOfferRequestDTO requestDTO){

        try{

            // Call the service layer to handel the exchange logic
            ExchangeOfferResponseDTO responseDTO = exchangeService.exchangeOffer(requestDTO);

            logger.info("A new Exchange offer got created");
                    ApiResponse<ExchangeOfferResponseDTO> response = new ApiResponse<>(
                            "success",
                            "A new offer got created",
                            responseDTO
                    );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        } catch (RuntimeException e) {
            ApiResponse<ExchangeOfferResponseDTO> errorResponse = new ApiResponse<>(
                    "error",
                    e.getMessage(),
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(errorResponse);

        } catch (Exception e) {
            logger.error("failed to add a exchange offer", e);
            ApiResponse<ExchangeOfferResponseDTO> errorResponse = new ApiResponse<>(
                    "error",
                    "an unexpected error occurred",
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }

    //Reply to an exchange offer you have got
    @PutMapping("/reply")
    public ResponseEntity<ApiResponse<ReplyOfferResponseDTO>> replyToOffer(@RequestBody @Valid ReplyOfferRequestDTO requestDTO){

        try{

            ReplyOfferResponseDTO responseDTO = exchangeService.replyOffer(requestDTO);

            ApiResponse<ReplyOfferResponseDTO> response = new ApiResponse<>(
                    "Success",
                    "The status have been updated",
                    responseDTO
            );

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(response);
        } catch (RuntimeException e) {

            ApiResponse<ReplyOfferResponseDTO> errorResponse = new ApiResponse<>(
                    "error",
                    "something went wrong:" + e.getMessage(),
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(errorResponse);

        } catch (Exception e) {

            ApiResponse<ReplyOfferResponseDTO> errorResponse = new ApiResponse<>(
                    "Error",
                    "Unexpected error occurred",
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }

    //Get all offers with status
    @GetMapping("/alloffers")
    public ResponseEntity<ApiResponse<List<GetAllOffersResponseDTO>>> getAllOffers() {

        try {
            List<GetAllOffersResponseDTO> allOffers = exchangeService.getAllExchangeOffers();

            ApiResponse<List<GetAllOffersResponseDTO>> response = new ApiResponse<>(
                    "success",
                    "This is a list of all th offers made",
                    allOffers
            );

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(response);

        } catch (RuntimeException e) {
            ApiResponse<List<GetAllOffersResponseDTO>> errorResponse = new ApiResponse<>(
                    "Error",
                    "problems" + e.getMessage(),
                    null
            );
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }

    //user get All their offers
    @GetMapping("/userOffers/{userName}")
    public ResponseEntity<ApiResponse<List<UsersExchangeOffersResponseDTO>>> usersGetAll(@PathVariable String userName){
        try{

            List<UsersExchangeOffersResponseDTO> allOffers = exchangeService.getAllUsersOffers(userName);

            ApiResponse<List<UsersExchangeOffersResponseDTO>> response = new ApiResponse<>(
                    "Success",
                    "This is a list of all offers connected to: " + userName,
                    allOffers
            );

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(response);

        } catch (RuntimeException e) {
            ApiResponse<List<UsersExchangeOffersResponseDTO>> errorResponse = new ApiResponse<>(
                    "error",
                    e.getMessage(),
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }
}
