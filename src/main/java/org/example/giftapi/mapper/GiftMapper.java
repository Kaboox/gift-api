package org.example.giftapi.mapper;

import lombok.experimental.UtilityClass;
import org.example.giftapi.model.Gift;
import org.example.giftapi.model.command.CreateGiftCommand;
import org.example.giftapi.model.command.UpdateGiftCommand;
import org.example.giftapi.model.dto.GiftDTO;

@UtilityClass
public class GiftMapper {
    public static Gift mapFromCommand(CreateGiftCommand command) {
        return Gift.builder()
                .name(command.name())
                .price(command.price())
                .build();
    }

    public static GiftDTO mapToDto(Gift gift) {
        return GiftDTO.builder()
                .id(gift.getId())
                .name(gift.getName())
                .price(gift.getPrice())
                .kidId(gift.getKid().getId())
                .build();
    }

    public static Gift prepareForUpdate(UpdateGiftCommand command, Gift giftInDb) {
        return Gift.builder()
                .id(giftInDb.getId())
                .name(command.name())
                .price(command.price())
                .kid(giftInDb.getKid())
                .build();
    }
}
