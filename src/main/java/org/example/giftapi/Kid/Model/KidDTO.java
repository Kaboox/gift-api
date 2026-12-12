package org.example.giftapi.Kid.Model;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record KidDTO(
        Integer id,
        String firstName,
        String lastName,
        LocalDateTime dateOfBirth
) {
    public static KidDTO fromEntity(Kid kid) {
        return KidDTO.builder()
                .id(kid.getId())
                .firstName(kid.getFirstName())
                .lastName(kid.getLastName())
                .dateOfBirth(kid.getDateOfBirth())
                .build();
    }
}
