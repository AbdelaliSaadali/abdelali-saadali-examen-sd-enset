package ma.enset.ebank.transfer.web;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.axonframework.queryhandling.QueryExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.concurrent.CompletionException;

/**
 * Business exceptions thrown inside aggregates / query handlers travel through
 * Axon Server and come back wrapped: we unwrap them into a readable JSON error.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({CommandExecutionException.class, CompletionException.class})
    public ResponseEntity<ErrorMessage> handleCommand(Exception e) {
        Throwable cause = e instanceof CompletionException && e.getCause() != null ? e.getCause() : e;
        HttpStatus status = cause instanceof AggregateNotFoundException ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(new ErrorMessage(status.value(), cause.getMessage(), Instant.now()));
    }

    @ExceptionHandler(QueryExecutionException.class)
    public ResponseEntity<ErrorMessage> handleQuery(QueryExecutionException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorMessage(404, e.getMessage(), Instant.now()));
    }

    @ExceptionHandler(ma.enset.ebank.transfer.exceptions.UnknownBeneficiaryException.class)
    public ResponseEntity<ErrorMessage> handleUnknownBeneficiary(RuntimeException e) {
        return ResponseEntity.badRequest().body(new ErrorMessage(400, e.getMessage(), Instant.now()));
    }

    @ExceptionHandler(AggregateNotFoundException.class)
    public ResponseEntity<ErrorMessage> handleNotFound(AggregateNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorMessage(404, e.getMessage(), Instant.now()));
    }
}
