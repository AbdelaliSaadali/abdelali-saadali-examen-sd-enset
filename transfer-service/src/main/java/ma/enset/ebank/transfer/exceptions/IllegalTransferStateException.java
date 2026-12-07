package ma.enset.ebank.transfer.exceptions;

public class IllegalTransferStateException extends RuntimeException {
    public IllegalTransferStateException(String message) {
        super(message);
    }
}
