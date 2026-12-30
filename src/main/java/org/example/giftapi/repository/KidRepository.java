package org.example.giftapi.repository;

import jakarta.persistence.LockModeType;
import org.example.giftapi.model.Kid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface KidRepository extends JpaRepository<Kid, Integer>, JpaSpecificationExecutor<Kid> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Kid> findWithLockingById(Integer id);

    @EntityGraph(attributePaths = "gifts")
    Page<Kid> findAll(Specification<Kid> specification, Pageable pageable);

//    @EntityGraph(attributePaths = "gifts")
//    List<Kid> findByIdGreaterThanOrderByIdAsc(Integer lastId, Pageable pageable);

    @EntityGraph(attributePaths = "gifts")
    Optional<Kid> findById(Integer id);

    List<Kid> findByIdGreaterThanOrderByIdAsc(Integer lastId, Pageable pageable);

}
