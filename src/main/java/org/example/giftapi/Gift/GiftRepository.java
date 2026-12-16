package org.example.giftapi.Gift;

import org.example.giftapi.Gift.Model.Gift;
import org.example.giftapi.Kid.Model.Kid;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GiftRepository extends JpaRepository<Gift, Integer> {

    Optional<Gift> findByKidIdAndId(Integer kidId, Integer id);

    boolean existsByKidIdAndId(Integer kidId, Integer id);

    Integer kid(Kid kid);
}
