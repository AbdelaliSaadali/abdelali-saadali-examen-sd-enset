package ma.enset.ebank.beneficiary.query.handlers;

import lombok.AllArgsConstructor;
import ma.enset.ebank.beneficiary.exceptions.BeneficiaryNotFoundException;
import ma.enset.ebank.beneficiary.query.dtos.BeneficiaryResponseDTO;
import ma.enset.ebank.beneficiary.query.mappers.BeneficiaryMapper;
import ma.enset.ebank.beneficiary.query.queries.GetAllBeneficiariesQuery;
import ma.enset.ebank.beneficiary.query.queries.GetBeneficiaryByIdQuery;
import ma.enset.ebank.beneficiary.query.queries.SearchBeneficiariesQuery;
import ma.enset.ebank.beneficiary.query.repositories.BeneficiaryRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class BeneficiaryQueryHandler {
    private final BeneficiaryRepository repository;
    private final BeneficiaryMapper mapper;

    @QueryHandler
    public List<BeneficiaryResponseDTO> on(GetAllBeneficiariesQuery query) {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    @QueryHandler
    public BeneficiaryResponseDTO on(GetBeneficiaryByIdQuery query) {
        return repository.findById(query.id()).map(mapper::toDto)
                .orElseThrow(() -> new BeneficiaryNotFoundException(query.id()));
    }

    @QueryHandler
    public List<BeneficiaryResponseDTO> on(SearchBeneficiariesQuery query) {
        return repository.search("%" + query.keyword() + "%").stream().map(mapper::toDto).toList();
    }
}
