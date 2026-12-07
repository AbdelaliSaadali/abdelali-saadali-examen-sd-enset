package ma.enset.ebank.transfer;

import ma.enset.ebank.common.enums.TransferStatus;
import ma.enset.ebank.common.enums.TransferType;
import ma.enset.ebank.common.transfer.CreateTransferCommand;
import ma.enset.ebank.common.transfer.TransferCreatedEvent;
import ma.enset.ebank.common.transfer.TransferStatusChangedEvent;
import ma.enset.ebank.common.transfer.UpdateTransferStatusCommand;
import ma.enset.ebank.transfer.commands.aggregates.TransferAggregate;
import ma.enset.ebank.transfer.exceptions.AmountTooLowException;
import ma.enset.ebank.transfer.exceptions.IllegalTransferStateException;
import ma.enset.ebank.transfer.exceptions.InsufficientBalanceException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.Instant;

import static org.axonframework.test.matchers.Matchers.*;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasToString;
import static org.hamcrest.Matchers.instanceOf;

class TransferAggregateTest {
    private static final String ID = "t-1";
    private static final String BENEFICIARY = "b-1";
    private static final String RICH_ACCOUNT = "007780000123456789012396";   // simulated balance 50 000 DH
    private static final String POOR_ACCOUNT = "181000000098765432100097";   // simulated balance 500 DH

    private FixtureConfiguration<TransferAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
    }

    private TransferCreatedEvent created(TransferStatus status) {
        return new TransferCreatedEvent(ID, BENEFICIARY, RICH_ACCOUNT, new BigDecimal("1500"),
                "Loyer", Instant.now(), TransferType.NORMAL, status);
    }

    @Nested
    @DisplayName("Creation rules")
    class Creation {
        @Test
        @DisplayName("NORMAL transfer of 1500 DH -> created in PENDING")
        void createNormalTransfer() {
            fixture.givenNoPriorActivity()
                    .when(new CreateTransferCommand(ID, BENEFICIARY, RICH_ACCOUNT, new BigDecimal("1500"), "Loyer", TransferType.NORMAL))
                    .expectSuccessfulHandlerExecution()
                    .expectEventsMatching(payloadsMatching(exactSequenceOf(
                            allOf(instanceOf(TransferCreatedEvent.class),
                                    hasToString(containsString("status=PENDING"))),
                            andNoMore())));
        }

        @Test
        @DisplayName("INSTANT transfer -> created then EXECUTED immediately")
        void createInstantTransfer() {
            fixture.givenNoPriorActivity()
                    .when(new CreateTransferCommand(ID, BENEFICIARY, RICH_ACCOUNT, new BigDecimal("200"), "Cadeau", TransferType.INSTANT))
                    .expectEventsMatching(payloadsMatching(exactSequenceOf(
                            instanceOf(TransferCreatedEvent.class),
                            equalTo(new TransferStatusChangedEvent(ID, TransferStatus.PENDING,
                                    TransferStatus.EXECUTED, "Instant transfer executed immediately")),
                            andNoMore())));
        }

        @Test
        @DisplayName("Amount = 100 DH -> rejected (must be strictly greater than 100)")
        void rejectAmountEqualTo100() {
            fixture.givenNoPriorActivity()
                    .when(new CreateTransferCommand(ID, BENEFICIARY, RICH_ACCOUNT, new BigDecimal("100"), "x", TransferType.NORMAL))
                    .expectException(AmountTooLowException.class)
                    .expectNoEvents();
        }

        @Test
        @DisplayName("Amount = 50 DH -> rejected")
        void rejectAmountBelow100() {
            fixture.givenNoPriorActivity()
                    .when(new CreateTransferCommand(ID, BENEFICIARY, RICH_ACCOUNT, new BigDecimal("50"), "x", TransferType.NORMAL))
                    .expectException(AmountTooLowException.class);
        }

        @Test
        @DisplayName("Amount = 100.01 DH -> accepted")
        void acceptAmountJustAbove100() {
            fixture.givenNoPriorActivity()
                    .when(new CreateTransferCommand(ID, BENEFICIARY, RICH_ACCOUNT, new BigDecimal("100.01"), "x", TransferType.NORMAL))
                    .expectSuccessfulHandlerExecution();
        }

        @Test
        @DisplayName("Amount greater than balance (500 DH) -> InsufficientBalanceException")
        void rejectInsufficientBalance() {
            fixture.givenNoPriorActivity()
                    .when(new CreateTransferCommand(ID, BENEFICIARY, POOR_ACCOUNT, new BigDecimal("1000"), "x", TransferType.NORMAL))
                    .expectException(InsufficientBalanceException.class)
                    .expectNoEvents();
        }
    }

    @Nested
    @DisplayName("State transitions")
    class Transitions {
        @ParameterizedTest(name = "PENDING -> {0} allowed")
        @EnumSource(value = TransferStatus.class, names = {"EXECUTED", "REJECTED", "CANCELED"})
        void pendingCanMoveTo(TransferStatus target) {
            fixture.given(created(TransferStatus.PENDING))
                    .when(new UpdateTransferStatusCommand(ID, target, "test"))
                    .expectEvents(new TransferStatusChangedEvent(ID, TransferStatus.PENDING, target, "test"));
        }

        @Test
        @DisplayName("PENDING -> PENDING forbidden")
        void pendingToPendingForbidden() {
            fixture.given(created(TransferStatus.PENDING))
                    .when(new UpdateTransferStatusCommand(ID, TransferStatus.PENDING, null))
                    .expectException(IllegalTransferStateException.class);
        }

        @ParameterizedTest(name = "EXECUTED -> {0} forbidden")
        @EnumSource(TransferStatus.class)
        void executedIsTerminal(TransferStatus target) {
            fixture.given(created(TransferStatus.PENDING),
                            new TransferStatusChangedEvent(ID, TransferStatus.PENDING, TransferStatus.EXECUTED, null))
                    .when(new UpdateTransferStatusCommand(ID, target, null))
                    .expectException(IllegalTransferStateException.class)
                    .expectNoEvents();
        }

        @ParameterizedTest(name = "CANCELED -> {0} forbidden")
        @EnumSource(TransferStatus.class)
        void canceledIsTerminal(TransferStatus target) {
            fixture.given(created(TransferStatus.PENDING),
                            new TransferStatusChangedEvent(ID, TransferStatus.PENDING, TransferStatus.CANCELED, null))
                    .when(new UpdateTransferStatusCommand(ID, target, null))
                    .expectException(IllegalTransferStateException.class);
        }

        @ParameterizedTest(name = "REJECTED -> {0} forbidden")
        @EnumSource(TransferStatus.class)
        void rejectedIsTerminal(TransferStatus target) {
            fixture.given(created(TransferStatus.PENDING),
                            new TransferStatusChangedEvent(ID, TransferStatus.PENDING, TransferStatus.REJECTED, "fraud"))
                    .when(new UpdateTransferStatusCommand(ID, target, null))
                    .expectException(IllegalTransferStateException.class);
        }
    }
}
