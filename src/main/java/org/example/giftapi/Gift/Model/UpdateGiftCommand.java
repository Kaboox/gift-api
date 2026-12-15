package org.example.giftapi.Gift.Model;

import java.math.BigDecimal;

public record UpdateGiftCommand(
        String name,
        BigDecimal price
) {

}
