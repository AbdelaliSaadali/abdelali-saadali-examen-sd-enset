package ma.enset.ebank.transfer.commands.aggregates;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.ebank.common.enums.TransferStatus;
import ma.enset.ebank.common.enums.TransferType;
import ma.enset.ebank.common.transfer.CreateTransferCommand;
import ma.enset.ebank.common.transfer.TransferCreatedEvent;
import ma.enset.ebank.common.transfer.TransferStatusChangedEvent;
import ma.enset.ebank.common.transfer.UpdateTransferStatusCommand;
import ma.enset.ebank.transfer.exceptions.AmountTooLowException;
import ma.enset.ebank.transfer.exceptions.IllegalTransferStateException;
import ma.enset.ebank.transfer.exceptions.InsufficientBalanceException;
import ma.enset.ebank.transfer.exceptions.InvalidTransferException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
@Slf4j
@NoArgsConstructor
public class TransferAggregate {
    static final BigDecimal MINIMUM_AMOUNT = new BigDecimal("100");

    @AggregateIdentifier
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private TransferType type;
    private TransferStatus status;

    // ----- Decision functions -----

    @CommandHandler
    public TransferAggregate(CreateTransferCommand cmd) {
        log.info("CreateTransferCommand received: {}", cmd.id());
        if (cmd.beneficiaryId() == null || cmd.beneficiaryId().isBlank())
            throw new InvalidTransferException("Beneficiary id is required");
        if (cmd.sourceRib() == null || !cmd.sourceRib().matches("\\d{24}"))
            throw new InvalidTransferException("Source RIB must contain 24 digits");
        if (cmd.type() == null)
            throw new InvalidTransferException("Transfer type is required (NORMAL or INSTANT)");
        if (cmd.amount() == null || cmd.amount().compareTo(MINIMUM_AMOUNT) <= 0)
            throw new AmountTooLowException(String.format(
                    "Amount must be strictly greater than %s DH (received %s)", MINIMUM_AMOUNT, cmd.amount()));
        BigDecimal balance = getBalance(cmd.sourceRib());
        if (balance.compareTo(cmd.amount()) < 0)
            throw new InsufficientBalanceException(String.format(
                    "Insufficient balance on account %s: balance=%s DH, amount=%s DH", cmd.sourceRib(), balance, cmd.amount()));

        apply(new TransferCreatedEvent(cmd.id(), cmd.beneficiaryId(), cmd.sourceRib(), cmd.amount(),
                cmd.description(), Instant.now(), cmd.type(), TransferStatus.PENDING));
        // An instant transfer is executed right away; a normal one waits in PENDING.
        if (cmd.type() == TransferType.INSTANT)
            apply(new TransferStatusChangedEvent(cmd.id(), TransferStatus.PENDING, TransferStatus.EXECUTED,
                    "Instant transfer executed immediately"));
    }

    @CommandHandler
    public void handle(UpdateTransferStatusCommand cmd) {
        if (cmd.newStatus() == null)
            throw new InvalidTransferException("New status is required");
        if (!status.canTransitionTo(cmd.newStatus()))
            throw new IllegalTransferStateException(String.format(
                    "Transition %s -> %s is not allowed (allowed from %s: %s)",
                    status, cmd.newStatus(), status, status.allowedTransitions()));
        // The balance may have changed since creation: check it again before executing.
        if (cmd.newStatus() == TransferStatus.EXECUTED && getBalance(sourceRib).compareTo(amount) < 0)
            throw new InsufficientBalanceException("Insufficient balance to execute transfer " + id);
        apply(new TransferStatusChangedEvent(id, status, cmd.newStatus(), cmd.reason()));
    }

    // ----- Evolution functions -----

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.id();
        this.beneficiaryId = event.beneficiaryId();
        this.sourceRib = event.sourceRib();
        this.amount = event.amount();
        this.type = event.type();
        this.status = event.status();
    }

    @EventSourcingHandler
    public void on(TransferStatusChangedEvent event) {
        this.status = event.newStatus();
    }

    /**
     * Simulates the call to the core-banking service that returns the balance of an account.
     * A few demo accounts have a fixed balance, any other account has 10 000 DH.
     */
    private BigDecimal getBalance(String rib) {
        Map<String, BigDecimal> accounts = Map.of(
                "007780000123456789012396", new BigDecimal("50000"),
                "181000000098765432100097", new BigDecimal("500"),
                "000000000000000000000000", BigDecimal.ZERO);
        return accounts.getOrDefault(rib, new BigDecimal("10000"));
    }
}
