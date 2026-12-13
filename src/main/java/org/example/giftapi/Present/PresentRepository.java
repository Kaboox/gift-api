package org.example.giftapi.Present;

import org.example.giftapi.Present.Model.Present;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PresentRepository extends JpaRepository<Present, Integer> {
}
