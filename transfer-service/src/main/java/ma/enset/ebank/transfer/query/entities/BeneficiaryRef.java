package ma.enset.ebank.transfer.query.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

/** Local copy of the beneficiaries, built from beneficiary-service events (no synchronous call). */
@Entity
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class BeneficiaryRef {
    @Id
    private String id;
    private String fullName;
    private String rib;
}
