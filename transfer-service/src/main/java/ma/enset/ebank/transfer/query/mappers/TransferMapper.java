package ma.enset.ebank.transfer.query.mappers;

import lombok.AllArgsConstructor;
import ma.enset.ebank.transfer.query.dtos.TransferResponseDTO;
import ma.enset.ebank.transfer.query.entities.BeneficiaryRef;
import ma.enset.ebank.transfer.query.entities.Transfer;
import ma.enset.ebank.transfer.query.repositories.BeneficiaryRefRepository;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class TransferMapper {
    private final BeneficiaryRefRepository beneficiaryRefRepository;

    public TransferResponseDTO toDto(Transfer t) {
        String name = beneficiaryRefRepository.findById(t.getBeneficiaryId())
                .map(BeneficiaryRef::getFullName).orElse("Unknown");
        return new TransferResponseDTO(t.getId(), t.getBeneficiaryId(), name, t.getSourceRib(),
                t.getAmount(), t.getDescription(), t.getDate(), t.getType(), t.getStatus(),
                t.getStatusReason(), t.getLastUpdate());
    }
}
