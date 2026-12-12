package org.example.giftapi.Kid;

import org.example.giftapi.Kid.Model.Kid;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KidRepository extends JpaRepository<Kid, Integer>, JpaSpecificationExecutor<Kid> {
}
