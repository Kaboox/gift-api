package org.example.giftapi.controller;

import lombok.RequiredArgsConstructor;
import org.example.giftapi.service.FileService;
import org.example.giftapi.service.GiftRegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.awt.print.Pageable;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/files")
public class FileController {

    private final FileService fileService;

    private final GiftRegistrationService giftRegistrationService;


    @PostMapping
    public ResponseEntity<Void> upload(@RequestParam MultipartFile file) {
        fileService.upload(file);
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }

    @PostMapping("/gift")
    public ResponseEntity<Void> uploadGifts(@RequestParam MultipartFile file) {
        fileService.uploadGifts(file);
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }

    @GetMapping("/gift")
    public ResponseEntity<Void> process() {
        giftRegistrationService.processGift();
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }
}
