package org.example.giftapi.service;

import com.mysql.cj.jdbc.JdbcStatement;
import com.opencsv.bean.HeaderColumnNameMappingStrategy;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.giftapi.model.Kid;
import org.example.giftapi.repository.KidRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLWarning;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;



@Service
@RequiredArgsConstructor
@Slf4j
public class FileService {
    private static final int LOG_EVERY = 10_000;
    private static final int BATCH_SIZE = 10_000;
    String INSERT_SQL = "insert into kid (first_name, last_name, date_of_birth, version) values(?,?,?,0)";

    private final KidRepository kidRepository;

    private final EntityManager entityManager;

    private final JdbcTemplate jdbcTemplate;

    private record KidRow(String firstName, String lastName, LocalDate dateOfBirth) {}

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

    // optimize 1st step - added batch size 1000 and
//    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kid_seq")
//    @SequenceGenerator(name = "kid_seq", sequenceName = "kid_seq", allocationSize = 1000)
//    Report: 8.5s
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

    // sprobuj stop watcha w kontrolerze dla dokladniejszego testu i sprwadzic - aktualnie okolo 6s ucieka w ostatnim commcie transakcyjnym (chyba)
   // Controller pokazuje stopwatcha - prawie 1:1 z postmanem

    // JDBC TEMPLATE BATCH
    // batch size 5k - 3s ~55mb heapa
    // batch size 10k - 2.66s - ~60mb heapa
    // FILE SIZE 1M
    // batch size 10k - 22s - ~ 150mb heapa
    @Transactional
    public void upload(MultipartFile file) {
        StringBuilder report = new StringBuilder();
        StopWatch stopWatch = new StopWatch("kid-upload");
        stopWatch.start();

        long chunkStart = System.nanoTime();
        long count = 0;
        List<KidRow> batch = new ArrayList<>(BATCH_SIZE);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                batch.add(new KidRow(parts[0], parts[1], LocalDate.parse(parts[2])));
//                Kid kidToSave = Kid.builder()
//                        .firstName(parts[0])
//                        .lastName(parts[1])
//                        .dateOfBirth(LocalDate.parse(parts[2]))
//                        .build();
//                kidRepository.save(kidToSave);
//                count++;

                if (batch.size() == BATCH_SIZE) {
                    flushBatch(batch);
                    count += batch.size();
                    batch.clear();
                }

                if (count % LOG_EVERY == 0) {
                    long chunkMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - chunkStart);
                    long usedMb = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024);
                    report.append(String.format("%n - %d lines | batch %d ms | heap %d mb", count, chunkMs, usedMb));
                    chunkStart = System.nanoTime();
                }
            }
            if (!batch.isEmpty()) {
                flushBatch(batch);
                count += batch.size();
                batch.clear();
            }
//            entityManager.flush();
//            entityManager.clear();
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
        stopWatch.stop();
        long totalMs = stopWatch.getTotalTimeMillis();
        log.info("Report: {}ms", totalMs);
            System.out.println(report);
        }
    }

    private void flushBatch(List<KidRow> batch) {
        jdbcTemplate.batchUpdate(INSERT_SQL, batch, batch.size(), ((ps, row) -> {
            ps.setString(1, row.firstName());
            ps.setString(2, row.lastName());
            ps.setDate(3, java.sql.Date.valueOf(row.dateOfBirth()));
        }));
    }
    

}
