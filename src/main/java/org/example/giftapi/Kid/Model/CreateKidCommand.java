package org.example.giftapi.Kid.Model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record CreateKidCommand(
        @NotNull(message = "NULL_VALUE")
        String firstName,

        @NotNull(message = "NULL_VALUE")
        String lastName,

        @NotNull(message = "NULL_VALUE")
        @PastOrPresent(message = "FUTURE_DATE_OF_BIRTH")
        LocalDateTime dateOfBirth
) {
    public Kid toEntity() {
        return Kid.builder()
                .firstName(firstName)
                .lastName(lastName)
                .dateOfBirth(dateOfBirth)
                .build();
    }
}
