package org.example.giftapi.model.dto;

import lombok.Builder;
import org.example.giftapi.model.Gift;
import org.example.giftapi.model.Kid;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Builder
public record KidDTO(
        Integer id,
        String firstName,
        String lastName,
        LocalDateTime dateOfBirth,
        Set<KidsGiftDTO> gifts,
        long version
) {
    public static KidDTO fromEntity(Kid kid) {
        Set<KidsGiftDTO> giftDTOS = (kid.getGifts() == null) ? Set.of() : kid.getGifts().stream()
                .map(KidsGiftDTO::fromEntity)
                .collect(Collectors.toSet());
        return KidDTO.builder()
                .id(kid.getId())
                .firstName(kid.getFirstName())
                .lastName(kid.getLastName())
                .dateOfBirth(kid.getDateOfBirth())
                .gifts(giftDTOS)
                .version(kid.getVersion())
                .build();
    }

    @Builder
    public record KidsGiftDTO(
            Integer id,
            String name,
            BigDecimal price
    ) {
        public static KidsGiftDTO fromEntity(Gift gift) {
            return KidsGiftDTO.builder()
                    .id(gift.getId())
                    .name(gift.getName())
                    .price(gift.getPrice())
                    .build();
        }
    }
}


