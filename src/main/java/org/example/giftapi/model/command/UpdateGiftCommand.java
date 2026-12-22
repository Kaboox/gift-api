package org.example.giftapi.model.command;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record UpdateGiftCommand(
        @NotNull(message = "NOT_NULL")
        String name,

        @NotNull(message = "NOT_NULL")
        @PositiveOrZero(message = "POSITIVE_OR_ZERO")
        BigDecimal price
) {

}
