package ma.enset.ebank.beneficiary.exceptions;

public class InvalidRibException extends RuntimeException {
    public InvalidRibException(String rib) {
        super(String.format("RIB %s is not valid (24 digits expected with a valid control key)", rib));
    }
}
