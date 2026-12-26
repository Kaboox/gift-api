package org.example.giftapi.service;

import org.example.giftapi.exception.GiftException;
import org.example.giftapi.model.Kid;
import org.example.giftapi.model.command.CreateKidCommand;
import org.example.giftapi.model.command.UpdateKidCommand;
import org.example.giftapi.model.dto.KidDTO;
import org.example.giftapi.repository.KidRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class KidServiceTest {

    @Mock
    private KidRepository kidRepository;

    @InjectMocks
    private KidService kidService;

    @Captor
    private ArgumentCaptor<Kid> kidArgumentCaptor;


//    @Test
//    void testGetAll_ResultsInKidList() {
//        int kidId = 1;
//        // given
//        Pageable pageable = PageRequest.of(0, 10);
//        Kid kid = Kid.builder()
//                .firstName("Jan")
//                .lastName("Kowalski")
//                .dateOfBirth(LocalDateTime.of(2015, 10, 12, 12, 24))
//                .version(0)
//                .build();
//        kid.setId(kidId);
//        Page<Kid> kidPage = new PageImpl<>(List.of(kid), pageable, 1);
//
//        when(kidRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(kidPage);
//
//        // when
//        Page<KidDTO> result = kidService.getAllKids(KidS, pageable);
//
//        // then
//        assertThat(result.getContent()).hasSize(1);
//        assertThat(result.getTotalElements()).isEqualTo(1);
//        KidDTO dto = result.getContent().getFirst();
//        assertThat(dto.id()).isEqualTo(kidId);
//        assertThat(dto.firstName()).isEqualTo(kid.getFirstName());
//        assertThat(dto.lastName()).isEqualTo(kid.getLastName());
//        assertThat(dto.dateOfBirth()).isEqualTo(kid.getDateOfBirth());
//        assertThat(dto.version()).isEqualTo(kid.getVersion());
//
//        verify(kidRepository).findAll(any(Specification.class), eq(pageable));
//    }

//    @Test
//    void testGetAll_ResultsInEmptyListWhenNoKidsFound() {
//        // given
//        Pageable pageable = PageRequest.of(0, 10);
//        Page<Kid> kidPage = new PageImpl<>(List.of(), pageable, 0);
//
//        when(kidRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(Page.empty(pageable));
//
//        // when
//        Page<KidDTO> result = kidService.getAllKids(Map.of(), pageable);
//
//        // then
//        assertThat(result).isEmpty();
//        verify(kidRepository).findAll(any(Specification.class), eq(pageable));
//    }

    @Test
    void testGetKidById_ResultsInKidBeingReturned() {
        // given
        int kidId = 1;
        Kid kid = Kid.builder()
                .firstName("Anna")
                .lastName("Nowak")
                .dateOfBirth(LocalDateTime.of(2015, 10, 12, 12, 24))
                .version(1)
                .build();
        kid.setId(kidId);

        when(kidRepository.findById(kidId)).thenReturn(Optional.of(kid));

        // when
        KidDTO result = kidService.getKidById(kidId);

        // then
        assertThat(result.id()).isEqualTo(kidId);
        assertThat(result.firstName()).isEqualTo(kid.getFirstName());
        assertThat(result.lastName()).isEqualTo(kid.getLastName());
        assertThat(result.version()).isEqualTo(kid.getVersion());

        verify(kidRepository).findById(kidId);
    }

    @Test
    void getKidById_NoKidFound_ResultInGiftExceptionBeingThrown() {
        int kidId = 99;
        String errorMsg = "Cannot find a kid with provided id: %d".formatted(kidId);
        when(kidRepository.findById(kidId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> kidService.getKidById(kidId))
                .isInstanceOf(GiftException.class)
                .hasMessageContaining(errorMsg);

        verify(kidRepository).findById(kidId);
    }

    @Test
    void testCreateKid_HappyPath_ResultsInKidBeingCreated() {
        int kidId = 1;
        CreateKidCommand command = new CreateKidCommand("Kacper", "Cream", LocalDateTime.of(2015, 10, 12, 12, 24));

        when(kidRepository.save(any(Kid.class))).thenAnswer(invocation -> {
            Kid kidToSave = invocation.getArgument(0);
            kidToSave.setId(kidId);
            return kidToSave;
        });

        KidDTO result = kidService.create(command);

        verify(kidRepository).save(kidArgumentCaptor.capture());
        Kid kidSaved = kidArgumentCaptor.getValue();

        assertThat(kidSaved.getId()).isEqualTo(kidId);
        assertThat(kidSaved.getFirstName()).isEqualTo(command.firstName());
        assertThat(kidSaved.getLastName()).isEqualTo(command.lastName());
        assertThat(kidSaved.getDateOfBirth()).isEqualTo(command.dateOfBirth());

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(kidId);
        assertThat(result.firstName()).isEqualTo(command.firstName());
        assertThat(result.lastName()).isEqualTo(command.lastName());
        assertThat(result.dateOfBirth()).isEqualTo(command.dateOfBirth());
    }

    // chyba skip bo serwis nic nie rzuca - rzuca kontroler
//    @Test
//    void testCreateKid_FutureDateOfBirth_ResultsInGiftExceptionBeingThrown() {
//        LocalDateTime futureDateOfBirth = LocalDateTime.now().plusDays(1);
//        CreateKidCommand command = new CreateKidCommand("Kacper", "Cream", futureDateOfBirth);
//
//        assertThatExceptionOfType(GiftException.class)
//                .isThrownBy(() -> kidService.create(command));
//
//        verifyNoInteractions(kidRepository);
//    }

    @Test
    void testUpdateKid_HappyPath_ResultsInKidBeingUpdated() {
        int kidId = 1;
        UpdateKidCommand command = new UpdateKidCommand("Kacperito", "Bombito", LocalDateTime.of(2015, 10, 12, 12, 24), 0L);

        when(kidRepository.saveAndFlush(any(Kid.class))).thenAnswer(invocation -> {
            Kid kidToSave = invocation.getArgument(0);
            kidToSave.setId(kidId);
            return kidToSave;
        });

        KidDTO result = kidService.updateKid(kidId, command);

        verify(kidRepository).saveAndFlush(kidArgumentCaptor.capture());

        Kid kidSaved = kidArgumentCaptor.getValue();
        assertThat(kidSaved.getId()).isEqualTo(kidId);
        assertThat(kidSaved.getFirstName()).isEqualTo(command.firstName());
        assertThat(kidSaved.getLastName()).isEqualTo(command.lastName());
        assertThat(kidSaved.getDateOfBirth()).isEqualTo(command.dateOfBirth());
        assertThat(kidSaved.getVersion()).isEqualTo(command.version());

        assertThat(result.id()).isEqualTo(kidId);
        assertThat(result.firstName()).isEqualTo(command.firstName());
        assertThat(result.lastName()).isEqualTo(command.lastName());
        assertThat(result.dateOfBirth()).isEqualTo(command.dateOfBirth());
        assertThat(result.version()).isEqualTo(command.version());
    }

    @Test
    void deleteKid_shouldDeleteKidWhenExists() {
        // given
        int kidId = 1;
        Kid kid = new Kid();
        kid.setId(kidId);
        when(kidRepository.findById(kidId)).thenReturn(Optional.of(kid));

        // when
        kidService.deleteKid(kidId);

        // then
        verify(kidRepository).findById(kidId);
        verify(kidRepository).delete(kid);
    }

    @Test
    void deleteKid_whenKidNotFound_shouldThrowGiftException() {
        // given
        int kidId = 99;
        when(kidRepository.findById(kidId)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> kidService.deleteKid(kidId))
                .isInstanceOf(GiftException.class)
                .hasMessage("Cannot find a kid with provided id: " + kidId);

        verify(kidRepository).findById(kidId);
        verifyNoMoreInteractions(kidRepository);
    }
}
