package org.example.giftapi.repository;

import org.example.giftapi.model.Gift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface GiftRepository extends JpaRepository<Gift, Integer> {

    Optional<Gift> findByKidIdAndId(Integer kidId, Integer id);

    long deleteByKidIdAndId(Integer kidId, Integer id);

}
