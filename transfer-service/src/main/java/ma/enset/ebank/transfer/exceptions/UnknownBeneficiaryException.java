package ma.enset.ebank.transfer.exceptions;

public class UnknownBeneficiaryException extends RuntimeException {
    public UnknownBeneficiaryException(String message) {
        super(message);
    }
}
