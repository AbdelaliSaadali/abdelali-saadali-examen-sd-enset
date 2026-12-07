package ma.enset.ebank.transfer.commands.controllers;

import lombok.AllArgsConstructor;
import ma.enset.ebank.common.enums.TransferStatus;
import ma.enset.ebank.common.transfer.CreateTransferCommand;
import ma.enset.ebank.common.transfer.UpdateTransferStatusCommand;
import ma.enset.ebank.transfer.commands.dtos.StatusRequestDTO;
import ma.enset.ebank.transfer.commands.dtos.TransferRequestDTO;
import ma.enset.ebank.transfer.exceptions.UnknownBeneficiaryException;
import ma.enset.ebank.transfer.query.repositories.BeneficiaryRefRepository;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/transfers")
@AllArgsConstructor
public class TransferCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;
    private final BeneficiaryRefRepository beneficiaryRefRepository;

    @PostMapping
    public CompletableFuture<String> create(@RequestBody TransferRequestDTO request) {
        // The beneficiary must exist in the local projection fed by beneficiary-service events.
        if (request.beneficiaryId() != null && !beneficiaryRefRepository.existsById(request.beneficiaryId()))
            throw new UnknownBeneficiaryException("Unknown beneficiary " + request.beneficiaryId());
        return commandGateway.send(new CreateTransferCommand(
                UUID.randomUUID().toString(), request.beneficiaryId(),
                request.sourceRib() == null ? null : request.sourceRib().replace(" ", ""),
                request.amount(), request.description(), request.type()));
    }

    @PutMapping("/{id}/status")
    public CompletableFuture<Void> changeStatus(@PathVariable String id, @RequestBody StatusRequestDTO request) {
        return commandGateway.send(new UpdateTransferStatusCommand(id, request.status(), request.reason()));
    }

    @PutMapping("/{id}/execute")
    public CompletableFuture<Void> execute(@PathVariable String id) {
        return commandGateway.send(new UpdateTransferStatusCommand(id, TransferStatus.EXECUTED, null));
    }

    @PutMapping("/{id}/reject")
    public CompletableFuture<Void> reject(@PathVariable String id, @RequestParam(required = false) String reason) {
        return commandGateway.send(new UpdateTransferStatusCommand(id, TransferStatus.REJECTED, reason));
    }

    @PutMapping("/{id}/cancel")
    public CompletableFuture<Void> cancel(@PathVariable String id) {
        return commandGateway.send(new UpdateTransferStatusCommand(id, TransferStatus.CANCELED, "Canceled by customer"));
    }

    /** Diagnostic endpoint: the event stream stored in Axon Server for one transfer. */
    @GetMapping("/{id}/events")
    public List<Object> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream()
                .map(e -> (Object) Map.of(
                        "sequence", e.getSequenceNumber(),
                        "type", e.getPayloadType().getSimpleName(),
                        "timestamp", e.getTimestamp().toString(),
                        "payload", e.getPayload()))
                .toList();
    }
}
