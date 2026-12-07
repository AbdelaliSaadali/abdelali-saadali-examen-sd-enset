package ma.enset.ebank.transfer.query.handlers;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.ebank.common.beneficiary.BeneficiaryCreatedEvent;
import ma.enset.ebank.common.beneficiary.BeneficiaryDeletedEvent;
import ma.enset.ebank.common.beneficiary.BeneficiaryUpdatedEvent;
import ma.enset.ebank.transfer.query.entities.BeneficiaryRef;
import ma.enset.ebank.transfer.query.repositories.BeneficiaryRefRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Asynchronous inter-service communication: transfer-service listens to the events
 * published by beneficiary-service on Axon Server and keeps a local summary.
 */
@Component
@AllArgsConstructor
@Slf4j
@Transactional
@ProcessingGroup("transfer-beneficiaries-projection")
public class BeneficiaryProjectionHandler {
    private final BeneficiaryRefRepository repository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent e) {
        log.info("Beneficiary {} received from beneficiary-service", e.id());
        repository.save(new BeneficiaryRef(e.id(), fullName(e.firstName(), e.lastName()), e.rib()));
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent e) {
        repository.save(new BeneficiaryRef(e.id(), fullName(e.firstName(), e.lastName()), e.rib()));
    }

    @EventHandler
    public void on(BeneficiaryDeletedEvent e) {
        repository.deleteById(e.id());
    }

    private String fullName(String firstName, String lastName) {
        return firstName == null || firstName.isBlank() ? lastName : firstName + " " + lastName;
    }
}
