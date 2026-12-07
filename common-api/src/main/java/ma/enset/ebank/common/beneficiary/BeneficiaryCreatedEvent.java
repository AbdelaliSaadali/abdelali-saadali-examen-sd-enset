package ma.enset.ebank.common.beneficiary;

import ma.enset.ebank.common.enums.PersonType;

public record BeneficiaryCreatedEvent(String id, String firstName, String lastName, String rib, PersonType personType) {
}
