package org.example.giftapi.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.giftapi.model.command.CreateGiftCommand;
import org.example.giftapi.model.command.UpdateGiftCommand;
import org.example.giftapi.model.dto.GiftDTO;
import org.example.giftapi.search.KidSearchCriteria;
import org.example.giftapi.service.GiftService;
import org.example.giftapi.service.KidService;
import org.example.giftapi.model.command.CreateKidCommand;
import org.example.giftapi.model.dto.KidDTO;
import org.example.giftapi.model.command.UpdateKidCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/v1/kids")
@RequiredArgsConstructor
public class KidController {

    private final KidService kidService;
    private final GiftService giftService;

    @GetMapping
    public ResponseEntity<PagedModel<KidDTO>> getAllKids( KidSearchCriteria searchCriteria, @PageableDefault(size = 10) Pageable pageable) {
        Page<KidDTO> page = kidService.getAllKids(searchCriteria ,pageable);
        return new ResponseEntity<>(new PagedModel<>(page), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<KidDTO> getKid(@PathVariable int id) {
        return new ResponseEntity<>(kidService.getKidById(id), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<KidDTO> createKid(@RequestBody @Valid CreateKidCommand command) {
        return new ResponseEntity<>(kidService.create(command), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<KidDTO> updateKid(@PathVariable int id, @RequestBody @Valid UpdateKidCommand command) {
        return new ResponseEntity<>(kidService.updateKid(id, command), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteKid(@PathVariable int id) {
        kidService.deleteKid(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{kidId}/gifts")
    public ResponseEntity<List<GiftDTO>> getAllGifts(@PathVariable int kidId) {
        return new ResponseEntity<>(giftService.getAll(kidId), HttpStatus.OK);
    }

    @PostMapping("/{kidId}/gifts")
    public ResponseEntity<GiftDTO> createGift(@PathVariable int kidId, @RequestBody @Valid CreateGiftCommand command) {
        return new ResponseEntity<>(giftService.createGift(kidId, command), HttpStatus.CREATED);
    }

    @GetMapping("/{kidId}/gifts/{id}")
    public ResponseEntity<GiftDTO> getGift(@PathVariable int kidId, @PathVariable int id) {
        return new ResponseEntity<>(giftService.getGift(kidId, id), HttpStatus.OK);
    }

    @PutMapping("/{kidId}/gifts/{id}")
    public ResponseEntity<GiftDTO> updateGift(@PathVariable int kidId, @PathVariable int id, @RequestBody @Valid UpdateGiftCommand command) {
        return new ResponseEntity<>(giftService.updateGift(kidId, id, command), HttpStatus.OK);
    }

    @DeleteMapping("/{kidId}/gifts/{id}")
    public ResponseEntity<Void> deleteGift(@PathVariable int kidId, @PathVariable int id) {
        giftService.deleteGift(kidId, id);
        return ResponseEntity.noContent().build();
    }


}
