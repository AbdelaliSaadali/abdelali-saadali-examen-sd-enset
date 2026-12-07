package ma.enset.ebank.beneficiary.commands.aggregates;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.ebank.beneficiary.exceptions.BeneficiaryDeletedException;
import ma.enset.ebank.beneficiary.exceptions.InvalidBeneficiaryException;
import ma.enset.ebank.beneficiary.exceptions.InvalidRibException;
import ma.enset.ebank.common.beneficiary.*;
import ma.enset.ebank.common.enums.PersonType;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigInteger;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
@Slf4j
@NoArgsConstructor
public class BeneficiaryAggregate {
    @AggregateIdentifier
    private String id;
    private String firstName;
    private String lastName;
    private String rib;
    private PersonType personType;
    private boolean deleted;

    // ----- Decision functions (command handlers) -----

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand cmd) {
        log.info("CreateBeneficiaryCommand received: {}", cmd.id());
        checkBusinessRules(cmd.firstName(), cmd.lastName(), cmd.rib(), cmd.personType());
        apply(new BeneficiaryCreatedEvent(cmd.id(), cmd.firstName(), cmd.lastName(), cmd.rib(), cmd.personType()));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand cmd) {
        if (deleted) throw new BeneficiaryDeletedException(id);
        checkBusinessRules(cmd.firstName(), cmd.lastName(), cmd.rib(), cmd.personType());
        apply(new BeneficiaryUpdatedEvent(cmd.id(), cmd.firstName(), cmd.lastName(), cmd.rib(), cmd.personType()));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand cmd) {
        if (deleted) throw new BeneficiaryDeletedException(id);
        apply(new BeneficiaryDeletedEvent(cmd.id()));
    }

    // ----- Evolution functions (event sourcing handlers) -----

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.id();
        this.firstName = event.firstName();
        this.lastName = event.lastName();
        this.rib = event.rib();
        this.personType = event.personType();
        this.deleted = false;
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent event) {
        this.firstName = event.firstName();
        this.lastName = event.lastName();
        this.rib = event.rib();
        this.personType = event.personType();
    }

    @EventSourcingHandler
    public void on(BeneficiaryDeletedEvent event) {
        this.deleted = true;
    }

    // ----- Business rules -----

    private void checkBusinessRules(String firstName, String lastName, String rib, PersonType personType) {
        if (personType == null)
            throw new InvalidBeneficiaryException("Person type is required (PHYSIQUE or MORALE)");
        if (lastName == null || lastName.isBlank())
            throw new InvalidBeneficiaryException("Last name (or company name) is required");
        // A legal entity (MORALE) only has a company name, a natural person needs a first name.
        if (personType == PersonType.PHYSIQUE && (firstName == null || firstName.isBlank()))
            throw new InvalidBeneficiaryException("First name is required for a natural person");
        if (!isRibValid(rib))
            throw new InvalidRibException(rib);
    }

    /**
     * Simulates the call to the external REST service in charge of RIB validation.
     * A Moroccan RIB has 24 digits: bank (3) + city (3) + account (16) + key (2).
     * The RIB is valid when the whole 24-digit number modulo 97 equals 0.
     */
    private boolean isRibValid(String rib) {
        if (rib == null) return false;
        String normalized = rib.replace(" ", "");
        if (!normalized.matches("\\d{24}")) return false;
        return new BigInteger(normalized).mod(BigInteger.valueOf(97)).intValue() == 0;
    }
}
