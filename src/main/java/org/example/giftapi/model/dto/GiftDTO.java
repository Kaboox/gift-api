package org.example.giftapi.model.dto;

import lombok.Builder;
import org.example.giftapi.model.Gift;

import java.math.BigDecimal;

@Builder
public record GiftDTO(
        int id,
        String name,
        BigDecimal price,
        int kidId
) {
    public static GiftDTO fromEntity(Gift gift) {
        return GiftDTO.builder()
                .id(gift.getId())
                .name(gift.getName())
                .price(gift.getPrice())
                .kidId(gift.getKid().getId())
                .build();
    }

}
