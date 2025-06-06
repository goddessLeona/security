package com.example.ProjectSpringBoot.Repository;

import com.example.ProjectSpringBoot.Entities.Exchange_items;
import com.example.ProjectSpringBoot.Entities.Exchange_offers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExchangeItemRepository extends JpaRepository<Exchange_items, Long>{

    @Query("SELECT ei FROM Exchange_items ei WHERE ei.offerId.id = :offerId")
    List<Exchange_items> findByOfferId(@Param("offerId") Long offerId);

}
