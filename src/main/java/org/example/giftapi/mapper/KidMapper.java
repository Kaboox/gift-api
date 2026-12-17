package org.example.giftapi.mapper;

import lombok.experimental.UtilityClass;
import org.example.giftapi.model.Kid;
import org.example.giftapi.model.command.CreateKidCommand;
import org.example.giftapi.model.command.UpdateKidCommand;
import org.example.giftapi.model.dto.KidDTO;


@UtilityClass
public class KidMapper {

    public static Kid mapFromCommand(CreateKidCommand command) {
        return Kid.builder()
                .firstName(command.firstName())
                .lastName(command.lastName())
                .dateOfBirth(command.dateOfBirth())
                .build();
    }

    public static KidDTO mapToDTO(Kid kid) {
        return KidDTO.builder()
                .id(kid.getId())
                .firstName(kid.getFirstName())
                .lastName(kid.getLastName())
                .dateOfBirth(kid.getDateOfBirth())
                .version(kid.getVersion())
                .build();
    }

    public static Kid prepareForUpdate(UpdateKidCommand command, int id) {
        return Kid.builder()
                .id(id)
                .firstName(command.firstName())
                .lastName(command.lastName())
                .dateOfBirth(command.dateOfBirth())
                .version(command.version())
                .build();
    }
}
