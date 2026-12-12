package org.example.giftapi.Kid.Model;

import java.time.LocalDateTime;

public record UpdateKidCommand(
        String firstName,
        String lastName,
        LocalDateTime dateOfBirth
) {

}
