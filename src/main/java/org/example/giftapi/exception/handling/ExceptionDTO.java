package org.example.giftapi.exception.handling;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Getter
public class ExceptionDTO {

    private final LocalDateTime timestamp = LocalDateTime.now();
    private final String message;
}
