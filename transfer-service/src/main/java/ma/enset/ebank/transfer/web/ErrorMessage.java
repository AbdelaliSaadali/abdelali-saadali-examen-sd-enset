package ma.enset.ebank.transfer.web;

import java.time.Instant;

public record ErrorMessage(int status, String message, Instant timestamp) {
}
