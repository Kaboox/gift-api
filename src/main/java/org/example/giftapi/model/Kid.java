package org.example.giftapi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Kid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kid_seq")
//    @SequenceGenerator(name = "kid_seq", sequenceName = "kid_seq", allocationSize = 1000)
    private Integer id;

    private String firstName;

    private String lastName;

    private LocalDate dateOfBirth;

    @OneToMany(mappedBy = "kid")
    @BatchSize(size = 500)
    private Set<Gift> gifts;

    @Version
    private long version;
}
