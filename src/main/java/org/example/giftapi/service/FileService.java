package org.example.giftapi.service;

import com.opencsv.bean.HeaderColumnNameMappingStrategy;
import jakarta.persistence.EntityManager;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.SequenceGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import java.util.Set;
import java.util.concurrent.TimeUnit;



@Service
@RequiredArgsConstructor
@Slf4j
public class FileService {
    private static final int LOG_EVERY = 10_000;

    private final KidRepository kidRepository;

    private final EntityManager entityManager;

    // logowanie i przyspieszyc proces minimum 5/6k na sekunde save , 200mb na heapie
    // przed optymalizacja
    // na starcie zajmuje to okolo 55s 54.9/55.6s/57.5s
//    - 10000 lines | batch 6265 ms | heap 77 mb
// - 20000 lines | batch 5744 ms | heap 68 mb
// - 30000 lines | batch 5694 ms | heap 94 mb
// - 40000 lines | batch 5668 ms | heap 107 mb
// - 50000 lines | batch 5685 ms | heap 112 mb
// - 60000 lines | batch 5676 ms | heap 181 mb
// - 70000 lines | batch 5551 ms | heap 81 mb
// - 80000 lines | batch 5475 ms | heap 148 mb
// - 90000 lines | batch 5505 ms | heap 220 mb
// - 100000 lines | batch 5546 ms | heap 125 mb

    // optimize 1st step - added batch size 1000 and - 62.5k records / second
//    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kid_seq")
//    @SequenceGenerator(name = "kid_seq", sequenceName = "kid_seq", allocationSize = 1000)
//    Report: 1668ms
//     - 10000 lines | batch 270 ms | heap 46 mb
// - 20000 lines | batch 195 ms | heap 48 mb
// - 30000 lines | batch 161 ms | heap 52 mb
// - 40000 lines | batch 152 ms | heap 57 mb
// - 50000 lines | batch 149 ms | heap 63 mb
// - 60000 lines | batch 150 ms | heap 73 mb
// - 70000 lines | batch 139 ms | heap 76 mb
// - 80000 lines | batch 150 ms | heap 82 mb
// - 90000 lines | batch 141 ms | heap 95 mb
// - 100000 lines | batch 156 ms | heap 90 mb

    // TODO sprobuj stop watcha w kontrolerze dla dokladniejszego testu i sprwadzic - aktualnie okolo 6s ucieka w ostatnim commcie transakcyjnym (chyba)
    @Transactional
    public void upload(MultipartFile file) {
        StringBuilder report = new StringBuilder();
        StopWatch stopWatch = new StopWatch("kid-upload");
        stopWatch.start();

        long chunkStart = System.nanoTime();
        long count = 0;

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

                if (count == 1000) {
                    entityManager.flush();
                    entityManager.clear();
                }

                if (count % LOG_EVERY == 0) {
                    long chunkMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - chunkStart);
                    long usedMb = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024);
                    report.append(String.format("%n - %d lines | batch %d ms | heap %d mb", count, chunkMs, usedMb));
                    chunkStart = System.nanoTime();
                }
            }
            entityManager.flush();
            entityManager.clear();
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
        stopWatch.stop();
        long totalMs = stopWatch.getTotalTimeMillis();
        log.info("Report: {}ms", totalMs);
            System.out.println(report);
        }
    }

}
