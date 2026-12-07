package ma.enset.ebank.beneficiary;

import ma.enset.ebank.beneficiary.commands.aggregates.BeneficiaryAggregate;
import ma.enset.ebank.beneficiary.exceptions.BeneficiaryDeletedException;
import ma.enset.ebank.beneficiary.exceptions.InvalidBeneficiaryException;
import ma.enset.ebank.beneficiary.exceptions.InvalidRibException;
import ma.enset.ebank.common.beneficiary.*;
import ma.enset.ebank.common.enums.PersonType;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Given (past events) / When (command) / Then (expected events or exception). */
class BeneficiaryAggregateTest {
    private static final String ID = "b-1";
    private static final String VALID_RIB = "007780000123456789012396";
    private static final String OTHER_VALID_RIB = "181000000098765432100097";

    private FixtureConfiguration<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class);
    }

    @Test
    @DisplayName("Create a beneficiary with a valid RIB -> BeneficiaryCreatedEvent")
    void createValidBeneficiary() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Abdelali", "Saadali", VALID_RIB, PersonType.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryCreatedEvent(ID, "Abdelali", "Saadali", VALID_RIB, PersonType.PHYSIQUE));
    }

    @Test
    @DisplayName("Create a legal entity (MORALE) without first name -> accepted")
    void createLegalEntity() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, null, "ENSET SARL", VALID_RIB, PersonType.MORALE))
                .expectEvents(new BeneficiaryCreatedEvent(ID, null, "ENSET SARL", VALID_RIB, PersonType.MORALE));
    }

    @Test
    @DisplayName("Create with a wrong control key -> InvalidRibException")
    void rejectWrongRibKey() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Abdelali", "Saadali", "007780000123456789012300", PersonType.PHYSIQUE))
                .expectException(InvalidRibException.class)
                .expectNoEvents();
    }

    @Test
    @DisplayName("Create with a RIB that is not 24 digits -> InvalidRibException")
    void rejectMalformedRib() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Abdelali", "Saadali", "12AB", PersonType.PHYSIQUE))
                .expectException(InvalidRibException.class);
    }

    @Test
    @DisplayName("Natural person without first name -> InvalidBeneficiaryException")
    void rejectMissingFirstName() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, " ", "Saadali", VALID_RIB, PersonType.PHYSIQUE))
                .expectException(InvalidBeneficiaryException.class);
    }

    @Test
    @DisplayName("Update an existing beneficiary -> BeneficiaryUpdatedEvent")
    void updateBeneficiary() {
        fixture.given(new BeneficiaryCreatedEvent(ID, "Abdelali", "Saadali", VALID_RIB, PersonType.PHYSIQUE))
                .when(new UpdateBeneficiaryCommand(ID, "Abdelali", "Saadali", OTHER_VALID_RIB, PersonType.PHYSIQUE))
                .expectEvents(new BeneficiaryUpdatedEvent(ID, "Abdelali", "Saadali", OTHER_VALID_RIB, PersonType.PHYSIQUE));
    }

    @Test
    @DisplayName("Delete then update -> BeneficiaryDeletedException")
    void cannotUpdateDeletedBeneficiary() {
        fixture.given(new BeneficiaryCreatedEvent(ID, "Abdelali", "Saadali", VALID_RIB, PersonType.PHYSIQUE),
                        new BeneficiaryDeletedEvent(ID))
                .when(new UpdateBeneficiaryCommand(ID, "X", "Y", VALID_RIB, PersonType.PHYSIQUE))
                .expectException(BeneficiaryDeletedException.class);
    }

    @Test
    @DisplayName("Delete an existing beneficiary -> BeneficiaryDeletedEvent")
    void deleteBeneficiary() {
        fixture.given(new BeneficiaryCreatedEvent(ID, "Abdelali", "Saadali", VALID_RIB, PersonType.PHYSIQUE))
                .when(new DeleteBeneficiaryCommand(ID))
                .expectEvents(new BeneficiaryDeletedEvent(ID));
    }
}
