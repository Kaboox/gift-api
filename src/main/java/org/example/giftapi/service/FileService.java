package org.example.giftapi.service;

import com.mysql.cj.jdbc.JdbcStatement;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import java.io.UncheckedIOException;
import java.sql.Connection;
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
    private final String INSERT_SQL = "insert into kid (first_name, last_name, date_of_birth, version) values(?,?,?,0)";

    private final String query = """
            LOAD DATA LOCAL INFILE 'stream.csv'
            INTO TABLE kid
            FIELDS TERMINATED BY ','
            LINES TERMINATED BY '\n'
            IGNORE 1 ROWS
            (first_name, last_name, date_of_birth)
            SET version = 0
            """;

    private final String query_gifts = """
            LOAD DATA LOCAL INFILE 'stream.csv'
            INTO TABLE gift
            FIELDS TERMINATED BY ','
            LINES TERMINATED BY '\n'
            IGNORE 1 ROWS
            (name, price, kid_id)
            """;

    private final KidRepository kidRepository;

    private final EntityManager entityManager;

    private final JdbcTemplate jdbcTemplate;

    private record KidRow(String firstName, String lastName, LocalDate dateOfBirth) {}


//    @Transactional
//    public void upload(MultipartFile file) {
//        StringBuilder report = new StringBuilder();
//        StopWatch stopWatch = new StopWatch("kid-upload");
//        stopWatch.start();
//
//        long chunkStart = System.nanoTime();
//        long count = 0;
//        List<KidRow> batch = new ArrayList<>(BATCH_SIZE);
//
//        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
//            reader.readLine();
//            String line;
//            while ((line = reader.readLine()) != null) {
//                String[] parts = line.split(",");
//                batch.add(new KidRow(parts[0], parts[1], LocalDate.parse(parts[2])));
////                Kid kidToSave = Kid.builder()
////                        .firstName(parts[0])
////                        .lastName(parts[1])
////                        .dateOfBirth(LocalDate.parse(parts[2]))
////                        .build();
////                kidRepository.save(kidToSave);
////                count++;
//
//                if (batch.size() == BATCH_SIZE) {
//                    flushBatch(batch);
//                    count += batch.size();
//                    batch.clear();
//                }
//
//                if (count % LOG_EVERY == 0) {
//                    long chunkMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - chunkStart);
//                    long usedMb = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024);
//                    report.append(String.format("%n - %d lines | batch %d ms | heap %d mb", count, chunkMs, usedMb));
//                    chunkStart = System.nanoTime();
//                }
//            }
//            if (!batch.isEmpty()) {
//                flushBatch(batch);
//                count += batch.size();
//                batch.clear();
//            }
////            entityManager.flush();
////            entityManager.clear();
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        } finally {
//        stopWatch.stop();
//        long totalMs = stopWatch.getTotalTimeMillis();
//        log.info("Report: {}ms", totalMs);
//            System.out.println(report);
//        }
//    }
//
//    private void flushBatch(List<KidRow> batch) {
//        jdbcTemplate.batchUpdate(INSERT_SQL, batch, batch.size(), ((ps, row) -> {
//            ps.setString(1, row.firstName());
//            ps.setString(2, row.lastName());
//            ps.setDate(3, java.sql.Date.valueOf(row.dateOfBirth()));
//        }));
//    }
    @Transactional
    public void upload(MultipartFile file) {
        Long insertedRows = 0L;

        try (InputStream in = new BufferedInputStream(file.getInputStream(), 64*1024)) {
            // uzywamy aktualnego polaczenia z transakcji
            insertedRows = jdbcTemplate.execute((Connection conn) -> {
                try (Statement stmt = conn.createStatement()) {
                    JdbcStatement mysqlStmt = stmt.unwrap(JdbcStatement.class);
                    mysqlStmt.setLocalInfileInputStream(in);
                    try {
                        long affected = stmt.executeUpdate(query);
                        return affected;
                    } finally {
                        mysqlStmt.setLocalInfileInputStream(null);
                    }
                }
            });
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read a file", e);
        }
    }

    @Transactional
    public void uploadGifts(MultipartFile file) {
        Long insertedRows = 0L;

        try (InputStream in = new BufferedInputStream(file.getInputStream(), 64*1024)) {
            // uzywamy aktualnego polaczenia z transakcji
            insertedRows = jdbcTemplate.execute((Connection conn) -> {
                try (Statement stmt = conn.createStatement()) {
                    JdbcStatement mysqlStmt = stmt.unwrap(JdbcStatement.class);
                    mysqlStmt.setLocalInfileInputStream(in);
                    try {
                        long affected = stmt.executeUpdate(query_gifts);
                        return affected;
                    } finally {
                        mysqlStmt.setLocalInfileInputStream(null);
                    }
                }
            });
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read a file", e);
        }
    }


}
