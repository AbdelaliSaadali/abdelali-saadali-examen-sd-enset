package ma.enset.ebank.common.beneficiary;

import ma.enset.ebank.common.enums.PersonType;

public record BeneficiaryUpdatedEvent(String id, String firstName, String lastName, String rib, PersonType personType) {
}
