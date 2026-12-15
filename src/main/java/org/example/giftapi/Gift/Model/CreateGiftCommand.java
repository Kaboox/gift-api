package org.example.giftapi.Gift.Model;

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
