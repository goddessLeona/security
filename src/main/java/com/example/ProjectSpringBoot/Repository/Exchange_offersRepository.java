package com.example.ProjectSpringBoot.Repository;

import com.example.ProjectSpringBoot.Entities.Enums;
import com.example.ProjectSpringBoot.Entities.Exchange_offers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface Exchange_offersRepository extends JpaRepository<Exchange_offers,Long> {

    List<Exchange_offers> findByStatus(Enums.ExchangeStatus exchangeStatus);

    @Query("SELECT eo FROM Exchange_offers eo WHERE eo.offeredByUser.userName = :userName OR eo.offeredToUser.userName = :userName")
    List<Exchange_offers> findAllOffersByUserName(@Param("userName") String userName);

}
