package org.example.giftapi.model.command;

import java.math.BigDecimal;

public record UpdateGiftCommand(
        String name,
        BigDecimal price
) {

}
