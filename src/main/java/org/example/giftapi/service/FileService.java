package org.example.giftapi.service;

import lombok.RequiredArgsConstructor;
import org.example.giftapi.model.Kid;
import org.example.giftapi.repository.KidRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class FileService {
    private static final int LOG_EVERY = 100_000;

    private final KidRepository kidRepository;

    // logowanie i przyspieszyc proces minimum 5/6k na sekunde save , 200mb na heapie
    // na starcie zajmuje to okolo 55s 54.9/55.6s
    @Transactional
    public void upload(MultipartFile file) {
        StopWatch stopWatch = new StopWatch("kid-upload");
        long count = 0;
        stopWatch.start();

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
                count++;

                if (count % LOG_EVERY == 0) {
                    System.out.println("Took: " + stopWatch.getTotalTimeSeconds());
                }
            }
            stopWatch.stop();
            System.out.println(stopWatch.getTotalTimeSeconds());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
