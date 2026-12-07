package ma.enset.ebank.common.beneficiary;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record DeleteBeneficiaryCommand(@TargetAggregateIdentifier String id) {
}
