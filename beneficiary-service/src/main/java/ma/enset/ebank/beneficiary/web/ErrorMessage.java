package ma.enset.ebank.beneficiary.web;

import java.time.Instant;

public record ErrorMessage(int status, String message, Instant timestamp) {
}
