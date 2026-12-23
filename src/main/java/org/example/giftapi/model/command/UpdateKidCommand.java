package org.example.giftapi.model.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UpdateKidCommand(
        @NotBlank(message = "FIRST_NAME_REQUIRED")
        String firstName,

        @NotBlank(message = "LAST_NAME_REQUIRED")
        String lastName,

        @NotNull(message = "NOT_NULL")
        @PastOrPresent(message = "DATE_OF_BIRTH_NOT_IN_FUTURE")
        LocalDate dateOfBirth,

        @NotNull(message = "VERSION_REQUIRED")
        Long version
) {

}
