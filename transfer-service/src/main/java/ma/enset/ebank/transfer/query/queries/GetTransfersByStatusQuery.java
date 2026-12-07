package ma.enset.ebank.transfer.query.queries;

import ma.enset.ebank.common.enums.TransferStatus;

public record GetTransfersByStatusQuery(TransferStatus status) {
}
