package org.example.giftapi.Present;

import lombok.RequiredArgsConstructor;
import org.example.giftapi.Present.Model.PresentDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PresentController {

    private final PresentService presentService;

    @GetMapping("/api/v1/kids/{id}/gifts")
    public ResponseEntity<List<PresentDTO>> getAll() {

    }

}
