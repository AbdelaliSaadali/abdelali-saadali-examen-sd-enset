package ma.enset.ebank.beneficiary.exceptions;

public class BeneficiaryDeletedException extends RuntimeException {
    public BeneficiaryDeletedException(String id) {
        super(String.format("Beneficiary %s has been deleted", id));
    }
}
