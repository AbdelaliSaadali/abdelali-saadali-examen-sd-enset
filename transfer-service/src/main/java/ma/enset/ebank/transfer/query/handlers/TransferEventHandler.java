package ma.enset.ebank.transfer.query.handlers;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.ebank.common.transfer.TransferCreatedEvent;
import ma.enset.ebank.common.transfer.TransferStatusChangedEvent;
import ma.enset.ebank.transfer.query.entities.Transfer;
import ma.enset.ebank.transfer.query.repositories.TransferRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.eventhandling.ResetHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Projection of transfer events into the read database. */
@Component
@AllArgsConstructor
@Slf4j
@Transactional
public class TransferEventHandler {
    private final TransferRepository repository;

    @EventHandler
    public void on(TransferCreatedEvent event) {
        log.info("Projecting TransferCreatedEvent {}", event.id());
        repository.save(Transfer.builder()
                .id(event.id()).beneficiaryId(event.beneficiaryId()).sourceRib(event.sourceRib())
                .amount(event.amount()).description(event.description()).date(event.date())
                .type(event.type()).status(event.status()).lastUpdate(event.date())
                .build());
    }

    @EventHandler
    public void on(TransferStatusChangedEvent event, EventMessage<TransferStatusChangedEvent> message) {
        log.info("Projecting TransferStatusChangedEvent {} {} -> {}", event.id(), event.previousStatus(), event.newStatus());
        repository.findById(event.id()).ifPresent(t -> {
            t.setStatus(event.newStatus());
            t.setStatusReason(event.reason());
            t.setLastUpdate(message.getTimestamp());
            repository.save(t);
        });
    }

    @ResetHandler
    public void reset() {
        repository.deleteAll();
    }
}
