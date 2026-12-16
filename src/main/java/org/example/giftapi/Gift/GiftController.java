package org.example.giftapi.Gift;

import lombok.RequiredArgsConstructor;
import org.example.giftapi.Gift.Model.CreateGiftCommand;
import org.example.giftapi.Gift.Model.GiftDTO;
import org.example.giftapi.Gift.Model.UpdateGiftCommand;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class GiftController {

    private final GiftService giftService;

    @GetMapping("/api/v1/kids/{kidId}/gifts")
    public ResponseEntity<List<GiftDTO>> getAll(@PathVariable int kidId) {
        return new ResponseEntity<>(giftService.getAll(kidId), HttpStatus.OK);
    }

    @PostMapping("/api/v1/kids/{kidId}/gifts")
    public ResponseEntity<GiftDTO> create(@PathVariable int kidId, @RequestBody CreateGiftCommand command) {
        return new ResponseEntity<>(giftService.createGift(kidId, command), HttpStatus.CREATED);
    }

    @GetMapping("/api/v1/kids/{kidId}/gifts/{id}")
    public ResponseEntity<GiftDTO> getGift(@PathVariable int kidId, @PathVariable int id) {
        return new ResponseEntity<>(giftService.getGift(kidId, id), HttpStatus.OK);
    }

    @PutMapping("/api/v1/kids/{kidId}/gifts/{id}")
    public ResponseEntity<GiftDTO> updateGift(@PathVariable int kidId, @PathVariable int id, @RequestBody UpdateGiftCommand command) {
        return new ResponseEntity<>(giftService.updateGift(kidId, id, command), HttpStatus.OK);
    }

}
