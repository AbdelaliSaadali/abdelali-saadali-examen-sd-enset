package ma.enset.ebank.transfer.exceptions;

public class AmountTooLowException extends RuntimeException {
    public AmountTooLowException(String message) {
        super(message);
    }
}
