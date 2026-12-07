package ma.enset.ebank.common.beneficiary;

import ma.enset.ebank.common.enums.PersonType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateBeneficiaryCommand(
        @TargetAggregateIdentifier String id,
        String firstName,
        String lastName,
        String rib,
        PersonType personType) {
}
