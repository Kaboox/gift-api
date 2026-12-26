package org.example.giftapi.search;

import java.time.LocalDate;

public record KidSearchCriteria(
        Long id,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        LocalDate dateOfBirthBefore
) {}