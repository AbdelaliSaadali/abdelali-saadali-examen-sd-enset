package ma.enset.ebank.common.transfer;

import ma.enset.ebank.common.enums.TransferStatus;

public record TransferStatusChangedEvent(
        String id,
        TransferStatus previousStatus,
        TransferStatus newStatus,
        String reason) {
}
