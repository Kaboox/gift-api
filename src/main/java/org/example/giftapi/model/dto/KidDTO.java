package org.example.giftapi.model.dto;

import lombok.Builder;
import org.example.giftapi.model.Gift;
import org.example.giftapi.model.Kid;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Builder
public record KidDTO(
        Integer id,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        long version
) {}


