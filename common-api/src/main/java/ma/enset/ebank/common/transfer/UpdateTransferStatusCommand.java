package ma.enset.ebank.common.transfer;

import ma.enset.ebank.common.enums.TransferStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateTransferStatusCommand(
        @TargetAggregateIdentifier String id,
        TransferStatus newStatus,
        String reason) {
}
