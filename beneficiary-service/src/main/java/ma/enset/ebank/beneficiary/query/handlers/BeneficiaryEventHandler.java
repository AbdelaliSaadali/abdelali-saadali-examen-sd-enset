package ma.enset.ebank.beneficiary.query.handlers;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.ebank.beneficiary.query.entities.Beneficiary;
import ma.enset.ebank.beneficiary.query.repositories.BeneficiaryRepository;
import ma.enset.ebank.common.beneficiary.BeneficiaryCreatedEvent;
import ma.enset.ebank.common.beneficiary.BeneficiaryDeletedEvent;
import ma.enset.ebank.common.beneficiary.BeneficiaryUpdatedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Projection: keeps the read database in sync with the event store. */
@Component
@AllArgsConstructor
@Slf4j
@Transactional
public class BeneficiaryEventHandler {
    private final BeneficiaryRepository repository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent event, EventMessage<BeneficiaryCreatedEvent> message) {
        log.info("Projecting BeneficiaryCreatedEvent {}", event.id());
        repository.save(Beneficiary.builder()
                .id(event.id()).firstName(event.firstName()).lastName(event.lastName())
                .rib(event.rib()).personType(event.personType())
                .createdAt(message.getTimestamp()).updatedAt(message.getTimestamp())
                .build());
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent event, EventMessage<BeneficiaryUpdatedEvent> message) {
        log.info("Projecting BeneficiaryUpdatedEvent {}", event.id());
        repository.findById(event.id()).ifPresent(b -> {
            b.setFirstName(event.firstName());
            b.setLastName(event.lastName());
            b.setRib(event.rib());
            b.setPersonType(event.personType());
            b.setUpdatedAt(message.getTimestamp());
            repository.save(b);
        });
    }

    @EventHandler
    public void on(BeneficiaryDeletedEvent event) {
        log.info("Projecting BeneficiaryDeletedEvent {}", event.id());
        repository.deleteById(event.id());
    }

    @ResetHandler
    public void reset() {
        repository.deleteAll();
    }
}
