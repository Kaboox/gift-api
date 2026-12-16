package org.example.giftapi.model.command;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import org.example.giftapi.model.Kid;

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
