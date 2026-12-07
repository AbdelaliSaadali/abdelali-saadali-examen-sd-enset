package ma.enset.ebank.common.beneficiary;

import ma.enset.ebank.common.enums.PersonType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateBeneficiaryCommand(
        @TargetAggregateIdentifier String id,
        String firstName,
        String lastName,
        String rib,
        PersonType personType) {
}
