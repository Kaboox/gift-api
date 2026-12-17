package org.example.giftapi.model.command;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.example.giftapi.model.Gift;

import java.math.BigDecimal;

public record CreateGiftCommand(
        @NotNull
    String name,

    @NotNull
    @PositiveOrZero(message = "PRICE_NON_NEGATIVE")
    BigDecimal price
) {
    public Gift toEntity() {
        return Gift.builder()
                .name(name)
                .price(price)
                .build();
    }

}
