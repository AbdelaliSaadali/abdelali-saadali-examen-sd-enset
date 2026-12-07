package ma.enset.ebank.transfer.commands.dtos;

import ma.enset.ebank.common.enums.TransferStatus;

public record StatusRequestDTO(TransferStatus status, String reason) {
}
