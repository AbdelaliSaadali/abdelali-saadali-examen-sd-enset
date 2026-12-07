package ma.enset.ebank.transfer.query.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.ebank.common.enums.TransferStatus;
import ma.enset.ebank.common.enums.TransferType;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Transfer {
    @Id
    private String id;
    private String beneficiaryId;
    @Column(length = 24)
    private String sourceRib;
    @Column(precision = 15, scale = 2)
    private BigDecimal amount;
    private String description;
    private Instant date;
    @Enumerated(EnumType.STRING)
    private TransferType type;
    @Enumerated(EnumType.STRING)
    private TransferStatus status;
    private String statusReason;
    private Instant lastUpdate;
}
