package ma.enset.ebank.beneficiary.commands.controllers;

import lombok.AllArgsConstructor;
import ma.enset.ebank.beneficiary.commands.dtos.BeneficiaryRequestDTO;
import ma.enset.ebank.common.beneficiary.CreateBeneficiaryCommand;
import ma.enset.ebank.common.beneficiary.DeleteBeneficiaryCommand;
import ma.enset.ebank.common.beneficiary.UpdateBeneficiaryCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/beneficiaries")
@AllArgsConstructor
public class BeneficiaryCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping
    public CompletableFuture<String> create(@RequestBody BeneficiaryRequestDTO request) {
        return commandGateway.send(new CreateBeneficiaryCommand(
                UUID.randomUUID().toString(),
                request.firstName(), request.lastName(),
                request.rib() == null ? null : request.rib().replace(" ", ""),
                request.personType()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<Void> update(@PathVariable String id, @RequestBody BeneficiaryRequestDTO request) {
        return commandGateway.send(new UpdateBeneficiaryCommand(
                id, request.firstName(), request.lastName(),
                request.rib() == null ? null : request.rib().replace(" ", ""),
                request.personType()));
    }

    @DeleteMapping("/{id}")
    public CompletableFuture<Void> delete(@PathVariable String id) {
        return commandGateway.send(new DeleteBeneficiaryCommand(id));
    }

    /** Diagnostic endpoint: the event stream stored in Axon Server for one aggregate. */
    @GetMapping("/{id}/events")
    public List<Object> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream()
                .map(e -> (Object) java.util.Map.of(
                        "sequence", e.getSequenceNumber(),
                        "type", e.getPayloadType().getSimpleName(),
                        "timestamp", e.getTimestamp().toString(),
                        "payload", e.getPayload()))
                .toList();
    }
}
