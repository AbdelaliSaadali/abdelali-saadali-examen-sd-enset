package ma.enset.ebank.common.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Transfer life cycle. Only a PENDING transfer can change state;
 * EXECUTED, REJECTED and CANCELED are terminal.
 */
public enum TransferStatus {
    PENDING, EXECUTED, REJECTED, CANCELED;

    public Set<TransferStatus> allowedTransitions() {
        return switch (this) {
            case PENDING -> EnumSet.of(EXECUTED, REJECTED, CANCELED);
            case EXECUTED, REJECTED, CANCELED -> EnumSet.noneOf(TransferStatus.class);
        };
    }

    public boolean canTransitionTo(TransferStatus target) {
        return allowedTransitions().contains(target);
    }
}
