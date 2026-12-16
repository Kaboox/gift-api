package org.example.giftapi.repository;

import jakarta.persistence.LockModeType;
import org.example.giftapi.model.Kid;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface KidRepository extends JpaRepository<Kid, Integer>, JpaSpecificationExecutor<Kid> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Kid> findWithLockingById(Integer id);

    // TODO zapytac czy tak moze byc? z tego co widze w tej wersji hibernate 7.4.15 dziala git
    // bez batchsize...
//    @EntityGraph(attributePaths = "gifts")
//    Page<Kid> findAll(Specification<Kid> specification, Pageable pageable);

    @EntityGraph(attributePaths = "gifts")
    Optional<Kid> findById(Integer id);
}
