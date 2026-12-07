package ma.enset.ebank.beneficiary.query.dtos;

import ma.enset.ebank.common.enums.PersonType;

import java.time.Instant;

public record BeneficiaryResponseDTO(
        String id, String firstName, String lastName, String rib,
        PersonType personType, Instant createdAt, Instant updatedAt) {
}
