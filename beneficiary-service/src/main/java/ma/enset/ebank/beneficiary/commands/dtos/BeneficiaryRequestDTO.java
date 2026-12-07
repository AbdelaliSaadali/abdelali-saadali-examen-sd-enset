package ma.enset.ebank.beneficiary.commands.dtos;

import ma.enset.ebank.common.enums.PersonType;

public record BeneficiaryRequestDTO(String firstName, String lastName, String rib, PersonType personType) {
}
