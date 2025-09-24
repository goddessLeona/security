package com.example.ProjectSpringBoot.Controller;

import com.example.ProjectSpringBoot.ApiResponse;
import com.example.ProjectSpringBoot.Entities.Enums;
import com.example.ProjectSpringBoot.Entities.Exchange_items;
import com.example.ProjectSpringBoot.Entities.Exchange_offers;
import com.example.ProjectSpringBoot.MappingDTO.ExchangeOfferMapping;
import com.example.ProjectSpringBoot.RequestsDTO.ExchangeItemsDTO;
import com.example.ProjectSpringBoot.RequestsDTO.ExchangeOfferRequestDTO;
import com.example.ProjectSpringBoot.RequestsDTO.ReplyOfferRequestDTO;
import com.example.ProjectSpringBoot.ResponseDTO.*;
import com.example.ProjectSpringBoot.Security.CustomUserDetails;
import com.example.ProjectSpringBoot.Service.ExchangeService;
import com.example.ProjectSpringBoot.Service.UsersPlantsService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.json.GsonBuilderUtils;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/exchange")
public class ExchangeController {

    private final ExchangeService exchangeService;
    private final ExchangeOfferMapping exchangeOfferMapping;
    private final UsersPlantsService usersPlantsService;

    public ExchangeController(ExchangeService exchangeService, ExchangeOfferMapping exchangeOfferMapping, UsersPlantsService usersPlantsService) {
        this.exchangeService = exchangeService;
        this.exchangeOfferMapping = exchangeOfferMapping;
        this.usersPlantsService = usersPlantsService;
    }

    private static final Logger logger = LoggerFactory.getLogger(ExchangeController.class);

    //make an exchange offer to another user
    @PostMapping("/offer")
    public ResponseEntity<ApiResponse<ExchangeOfferResponseDTO>> makeExchangeOffer(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid ExchangeOfferRequestDTO requestDTO,
            BindingResult result){

        if(result.hasErrors()){
            String errorMessage = result.getAllErrors().stream()
                    .map(ObjectError:: getDefaultMessage)
                    .collect(Collectors.joining(", "));

            logger.warn("Validation failed for user {}: {}", userDetails.getUsername(),errorMessage);

            ApiResponse<ExchangeOfferResponseDTO> errorResponse = new ApiResponse<>(
                    "error",
                    "Validation failed",
                    null
            );

            return ResponseEntity.badRequest().body(errorResponse);
        }

        try{
            // Call the service layer to handel the exchange logic
            ExchangeOfferResponseDTO responseDTO = exchangeService.exchangeOffer(requestDTO);

            logger.info("A new Exchange offer got created by user {}", userDetails.getUsername());

                    ApiResponse<ExchangeOfferResponseDTO> response = new ApiResponse<>(
                            "success",
                            "A new offer got created",
                            responseDTO
                    );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        } catch (RuntimeException e) {

            logger.warn("Invalid exchange offer from user {}: {}", userDetails.getUsername(),e.getMessage());

            ApiResponse<ExchangeOfferResponseDTO> errorResponse = new ApiResponse<>(
                    "error",
                    "Sadly there was a problem and it did not work to make the exchange offer",
                    null
            );

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(errorResponse);

        } catch (Exception e) {

            logger.error("failed to add a exchange offer for user {}", userDetails.getUsername(),e);

            ApiResponse<ExchangeOfferResponseDTO> errorResponse = new ApiResponse<>(
                    "error",
                    "An unexpected error occurred",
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

            logger.warn("reply offer failed: {}", e.getMessage());

            ApiResponse<ReplyOfferResponseDTO> errorResponse = new ApiResponse<>(
                    "error",
                    "something went wrong, could not update offer status:",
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
