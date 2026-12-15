package org.example.giftapi.Gift.Model;

import lombok.Builder;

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
