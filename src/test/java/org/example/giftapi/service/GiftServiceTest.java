package org.example.giftapi.service;

import org.example.giftapi.exception.GiftException;
import org.example.giftapi.model.Gift;
import org.example.giftapi.model.Kid;
import org.example.giftapi.model.command.CreateGiftCommand;
import org.example.giftapi.model.command.UpdateGiftCommand;
import org.example.giftapi.model.dto.GiftDTO;
import org.example.giftapi.repository.GiftRepository;
import org.example.giftapi.repository.KidRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class GiftServiceTest {

    @Mock
    private GiftRepository giftRepository;

    @Mock
    private KidRepository kidRepository;

    @InjectMocks
    private GiftService giftService;

    @Captor
    private ArgumentCaptor<Gift> giftArgumentCaptor;


    @Test
    void testGetAll_shouldReturnListOfGiftDtos() {
        // given
        int kidId = 1;
        Kid kid = buildKid(kidId, Set.of());
        Gift gift1 = buildGift(10, "Lego", new BigDecimal("199.99"), kid);
        Gift gift2 = buildGift(11, "Puzzle", new BigDecimal("49.99"), kid);
        kid.setGifts(Set.of(gift1, gift2));

        when(kidRepository.findById(kidId)).thenReturn(Optional.of(kid));

        // when
        List<GiftDTO> result = giftService.getAll(kidId);

        // then
        assertThat(result).containsExactlyInAnyOrder(
                GiftDTO.builder().id(10).name("Lego").price(new BigDecimal("199.99")).kidId(kidId).build(),
                GiftDTO.builder().id(11).name("Puzzle").price(new BigDecimal("49.99")).kidId(kidId).build()
        );
        verify(kidRepository).findById(kidId);
    }

    @Test
    void testGetAll_NoGifts_shouldReturnEmptyList() {
        int kidId = 1;
        Kid kid = buildKid(kidId, Set.of());

        when(kidRepository.findById(kidId)).thenReturn(Optional.of(kid));

        List<GiftDTO> result = giftService.getAll(kidId);

        assertThat(result).isEmpty();
        verify(kidRepository).findById(kidId);
    }

    @Test
    void testCreateGift_HappyPath_shouldCreateGiftSuccessfully() {
        int giftId = 1;
        int kidId = 1;
        Kid kid = buildKid(kidId, Set.of());

        CreateGiftCommand command = new CreateGiftCommand("Dildos", new BigDecimal("129.99"));

        when(kidRepository.findWithLockingById(kidId)).thenReturn(Optional.of(kid));

        when(giftRepository.save(any(Gift.class))).thenAnswer(invocation -> {
            Gift giftToSave = invocation.getArgument(0);
            giftToSave.setId(giftId);
            return giftToSave;
        });

        GiftDTO gift = giftService.createGift(kidId, command);

        verify(kidRepository).findWithLockingById(kidId);
        verify(giftRepository).save(giftArgumentCaptor.capture());
        Gift giftSaved = giftArgumentCaptor.getValue();

        assertThat(giftSaved.getId()).isEqualTo(giftId);
        assertThat(giftSaved.getName()).isEqualTo(command.name());
        assertThat(giftSaved.getPrice()).isEqualTo(command.price());
        assertThat(giftSaved.getKid()).isEqualTo(kid);

        assertThat(gift.id()).isEqualTo(giftId);
        assertThat(gift.name()).isEqualTo(command.name());
        assertThat(gift.price()).isEqualTo(command.price());
        assertThat(gift.kidId()).isEqualTo(kidId);



    }

    @Test
    void testCreateGift_whenKidAlreadyHasThreeGifts_shouldThrowGiftException() {
        // given
        int kidId = 1;
        Set<Gift> existingGifts = Set.of(
                buildGift(1, "DildosXXL", new BigDecimal("100.00"), null),
                buildGift(2, "Durexy", new BigDecimal("50.00"), null),
                buildGift(3, "Bmw m2", new BigDecimal("60000.00"), null)
        );
        Kid kid = buildKid(kidId, existingGifts);
        CreateGiftCommand command = new CreateGiftCommand("Rower", new BigDecimal("129.99"));

        when(kidRepository.findWithLockingById(kidId)).thenReturn(Optional.of(kid));

        // when / then
        assertThatExceptionOfType(GiftException.class)
                .isThrownBy(() -> giftService.createGift(kidId, command))
                        .withMessage("Kid with id: " + kidId + " has 3 or more gifts already");

        verify(kidRepository).findWithLockingById(kidId);
        verifyNoInteractions(giftRepository);
    }

    @Test
    void testCreateGift_whenKidHasTwoGifts_shouldCreateThirdGiftSuccessfully() {
        // given
        int kidId = 1;
        int giftId = 3;
        Set<Gift> existingGifts = Set.of(
                buildGift(1, "Katalizator", new BigDecimal("100.00"), null),
                buildGift(2, "Puzzle", new BigDecimal("50.00"), null)
        );
        Kid kid = buildKid(kidId, existingGifts);
        CreateGiftCommand command = new CreateGiftCommand("Czarnuch", new BigDecimal("129.99"));

        when(kidRepository.findWithLockingById(kidId)).thenReturn(Optional.of(kid));
        when(giftRepository.save(any(Gift.class))).thenAnswer(invocation -> {
            Gift giftToSave = invocation.getArgument(0);
            giftToSave.setId(giftId);
            return giftToSave;
        });

        // when
        GiftDTO result = giftService.createGift(kidId, command);

        // then
        verify(kidRepository).findWithLockingById(kidId);
        verify(giftRepository).save(giftArgumentCaptor.capture());
        Gift giftSaved = giftArgumentCaptor.getValue();

        assertThat(giftSaved.getName()).isEqualTo(command.name());
        assertThat(giftSaved.getPrice()).isEqualTo(command.price());
        assertThat(giftSaved.getKid()).isSameAs(kid);

        assertThat(result.id()).isEqualTo(giftId);
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.price()).isEqualTo(command.price());
        assertThat(result.kidId()).isEqualTo(kidId);
    }

    @Test
    void testCreateGift_whenKidNotFound_shouldThrowGiftException() {
        // given
        int kidId = 99;
        CreateGiftCommand command = new CreateGiftCommand("Rower", new BigDecimal("129.99"));

        when(kidRepository.findWithLockingById(kidId)).thenReturn(Optional.empty());

        // when / then
        assertThatExceptionOfType(GiftException.class)
                .isThrownBy(() -> giftService.createGift(kidId, command))
                        .withMessage("No kid with id: " + kidId + " found in db");

        verify(kidRepository).findWithLockingById(kidId);
        verifyNoInteractions(giftRepository);
    }

    @Test
    void testGetGift_whenGiftExists_shouldReturnGiftDto() {
        // given
        int kidId = 1;
        int giftId = 10;
        Kid kid = buildKid(kidId, Set.of());
        Gift gift = buildGift(giftId, "Lego", new BigDecimal("199.99"), kid);

        when(giftRepository.findByKidIdAndId(kidId, giftId)).thenReturn(Optional.of(gift));

        // when
        GiftDTO result = giftService.getGift(kidId, giftId);

        // then
        assertThat(result.id()).isEqualTo(giftId);
        assertThat(result.name()).isEqualTo("Lego");
        assertThat(result.price()).isEqualTo(new BigDecimal("199.99"));
        assertThat(result.kidId()).isEqualTo(kidId);

        verify(giftRepository).findByKidIdAndId(kidId, giftId);
    }

    @Test
    void testGetGift_whenGiftNotFound_shouldThrowGiftException() {
        // given
        int kidId = 1;
        int giftId = 99;

        when(giftRepository.findByKidIdAndId(kidId, giftId)).thenReturn(Optional.empty());

        // when / then
        assertThatExceptionOfType(GiftException.class)
                .isThrownBy(() -> giftService.getGift(kidId, giftId))
                        .withMessage("No gift found with id: " + giftId + " for kid: " + kidId);

        verify(giftRepository).findByKidIdAndId(kidId, giftId);
    }

    @Test
    void testUpdateGift_whenGiftExists_shouldUpdateAndReturnGiftDto() {
        int kidId = 1;
        int giftId = 10;
        Kid kid = buildKid(kidId, Set.of());
        Gift existingGift = buildGift(giftId, "Stara nazwa", new BigDecimal("50.00"), kid);
        UpdateGiftCommand command = new UpdateGiftCommand("Nowa nazwa", new BigDecimal("99.99"));

        when(giftRepository.findByKidIdAndId(kidId, giftId)).thenReturn(Optional.of(existingGift));
        when(giftRepository.saveAndFlush(any(Gift.class))).thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        GiftDTO result = giftService.updateGift(kidId, giftId, command);

        verify(giftRepository).findByKidIdAndId(kidId, giftId);
        verify(giftRepository).saveAndFlush(giftArgumentCaptor.capture());
        Gift giftToSave = giftArgumentCaptor.getValue();

        assertThat(giftToSave.getId()).isEqualTo(giftId);
        assertThat(giftToSave.getName()).isEqualTo(command.name());
        assertThat(giftToSave.getPrice()).isEqualTo(command.price());
        assertThat(giftToSave.getKid()).isSameAs(kid);

        assertThat(result.id()).isEqualTo(giftId);
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.price()).isEqualTo(command.price());
        assertThat(result.kidId()).isEqualTo(kidId);
    }

    @Test
    void testUpdateGift_whenGiftNotFound_shouldThrowGiftException() {
        // given
        int kidId = 1;
        int giftId = 99;
        UpdateGiftCommand command = new UpdateGiftCommand("Nowa nazwa", new BigDecimal("99.99"));

        when(giftRepository.findByKidIdAndId(kidId, giftId)).thenReturn(Optional.empty());

        // when / then
        assertThatExceptionOfType(GiftException.class)
                .isThrownBy(() -> giftService.updateGift(kidId, giftId, command))
                        .withMessage("No gift with id: " + giftId + " found in db for kid: " + kidId);

        verify(giftRepository).findByKidIdAndId(kidId, giftId);
        verifyNoMoreInteractions(giftRepository);
    }

    @Test
    void testDeleteGift_whenGiftExists_shouldDeleteGift() {
        // given
        int kidId = 1;
        int giftId = 10;

        when(giftRepository.deleteByKidIdAndId(kidId, giftId)).thenReturn(1L);

        // when
        giftService.deleteGift(kidId, giftId);

        // then
        verify(giftRepository).deleteByKidIdAndId(kidId, giftId);
    }

    @Test
    void testDeleteGift_whenGiftNotFound_shouldThrowGiftException() {
        // given
        int kidId = 1;
        int giftId = 99;

        when(giftRepository.deleteByKidIdAndId(kidId, giftId)).thenReturn(0L);

        // when / then
        assertThatExceptionOfType(GiftException.class)
                .isThrownBy(() -> giftService.deleteGift(kidId, giftId))
                .withMessage("No gift with id: " + giftId + " found in db for kid: " + kidId);

        verify(giftRepository).deleteByKidIdAndId(kidId, giftId);
    }

    private Kid buildKid(int id, Set<Gift> gifts) {
        Kid kid = new Kid();
        kid.setId(id);
        kid.setGifts(gifts);
        return kid;
    }

    private Gift buildGift(int id, String name, BigDecimal price, Kid kid) {
        Gift gift = Gift.builder()
                .name(name)
                .price(price)
                .kid(kid)
                .build();
        gift.setId(id);
        return gift;
    }
}
