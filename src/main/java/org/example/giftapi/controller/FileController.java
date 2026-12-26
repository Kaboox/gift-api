package org.example.giftapi.controller;

import lombok.RequiredArgsConstructor;
import org.example.giftapi.service.FileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/files")
public class FileController {

    private final FileService fileService;

    @PostMapping
    public ResponseEntity<Void> upload(@RequestParam MultipartFile file) {
        fileService.upload(file);
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }
}
