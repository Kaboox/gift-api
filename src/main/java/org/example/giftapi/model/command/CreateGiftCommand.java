package org.example.giftapi.model.command;

import org.example.giftapi.model.Gift;

import java.math.BigDecimal;

public record CreateGiftCommand(
    String name,
    BigDecimal price
) {
    public Gift toEntity() {
        return Gift.builder()
                .name(name)
                .price(price)
                .build();
    }

}
