package com.example.ProjectSpringBoot;

import com.example.ProjectSpringBoot.Controller.UsersController;
import com.example.ProjectSpringBoot.Entities.Enums;
import com.example.ProjectSpringBoot.Entities.Exchange_offers;
import com.example.ProjectSpringBoot.Repository.Exchange_offersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Transactional
@Component
public class ExpirationCheckerOnOffers {

    private static final Logger logger = LoggerFactory.getLogger(ExpirationCheckerOnOffers.class);

    @Autowired
    private Exchange_offersRepository exchangeOffersRepository;

    @Scheduled(fixedRate = 3600000)// every hour
    public void expirationOldOffers() {
        logger.info("Running expiration check at {}", LocalDateTime.now());

        LocalDateTime now = LocalDateTime.now();
        List<Exchange_offers> pendingOffers = exchangeOffersRepository.findByStatus(Enums.ExchangeStatus.PENDING);

        for (Exchange_offers offer : pendingOffers) {
            if (offer.getCreatedAt().plusDays(offer.getValidForDays()).isBefore(now)) {
                offer.setStatus(Enums.ExchangeStatus.EXPIRED);
                exchangeOffersRepository.save(offer);
            }
        }

        logger.info("Processed {} offers", pendingOffers.size());
    }
}
