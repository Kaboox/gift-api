package org.example.giftapi.service;

import lombok.RequiredArgsConstructor;
import org.example.giftapi.model.Kid;
import org.example.giftapi.repository.KidRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class FileService {

    private final KidRepository kidRepository;

    // logowanie i przyspieszyc proces minimum 5/6k na sekunde save , 200mb na heapie
    @Transactional
    public void upload(MultipartFile file) {

//        BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()));
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                Kid kidToSave = Kid.builder()
                        .firstName(parts[0])
                        .lastName(parts[1])
                        .dateOfBirth(LocalDate.parse(parts[2]))
                        .build();
                kidRepository.save(kidToSave);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
