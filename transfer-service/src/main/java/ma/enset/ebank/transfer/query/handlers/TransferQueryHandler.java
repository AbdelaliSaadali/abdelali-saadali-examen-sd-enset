package ma.enset.ebank.transfer.query.handlers;

import lombok.AllArgsConstructor;
import ma.enset.ebank.transfer.exceptions.TransferNotFoundException;
import ma.enset.ebank.transfer.query.dtos.TransferResponseDTO;
import ma.enset.ebank.transfer.query.mappers.TransferMapper;
import ma.enset.ebank.transfer.query.queries.GetAllTransfersQuery;
import ma.enset.ebank.transfer.query.queries.GetTransferByIdQuery;
import ma.enset.ebank.transfer.query.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.ebank.transfer.query.queries.GetTransfersByStatusQuery;
import ma.enset.ebank.transfer.query.repositories.TransferRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class TransferQueryHandler {
    private final TransferRepository repository;
    private final TransferMapper mapper;

    @QueryHandler
    public List<TransferResponseDTO> on(GetAllTransfersQuery query) {
        return repository.findAllByOrderByDateDesc().stream().map(mapper::toDto).toList();
    }

    @QueryHandler
    public TransferResponseDTO on(GetTransferByIdQuery query) {
        return repository.findById(query.id()).map(mapper::toDto)
                .orElseThrow(() -> new TransferNotFoundException("Transfer " + query.id() + " not found"));
    }

    @QueryHandler
    public List<TransferResponseDTO> on(GetTransfersByBeneficiaryQuery query) {
        return repository.findByBeneficiaryIdOrderByDateDesc(query.beneficiaryId()).stream().map(mapper::toDto).toList();
    }

    @QueryHandler
    public List<TransferResponseDTO> on(GetTransfersByStatusQuery query) {
        return repository.findByStatusOrderByDateDesc(query.status()).stream().map(mapper::toDto).toList();
    }
}
