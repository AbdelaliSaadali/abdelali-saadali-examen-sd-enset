package ma.enset.ebank.common.transfer;

import ma.enset.ebank.common.enums.TransferStatus;
import ma.enset.ebank.common.enums.TransferType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferCreatedEvent(
        String id,
        String beneficiaryId,
        String sourceRib,
        BigDecimal amount,
        String description,
        Instant date,
        TransferType type,
        TransferStatus status) {
}
