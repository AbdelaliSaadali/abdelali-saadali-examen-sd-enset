package ma.enset.ebank.beneficiary.query.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.ebank.common.enums.PersonType;

import java.time.Instant;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Beneficiary {
    @Id
    private String id;
    private String firstName;
    private String lastName;
    @Column(length = 24)
    private String rib;
    @Enumerated(EnumType.STRING)
    private PersonType personType;
    private Instant createdAt;
    private Instant updatedAt;
}
