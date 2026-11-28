package internal.org.springframework.content.rest.controllers;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PessimisticLockException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.versions.LockOwnerException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice(basePackageClasses = StoreRestExceptionHandler.class)
public class StoreRestExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(StoreRestExceptionHandler.class);

    private static ResponseEntity<ExceptionMessage> conflictResponse(Exception exception) {
        HttpHeaders headers = new HttpHeaders();
        if (exception != null) {
            String message = exception.getMessage();
            logger.error(message, exception);

            if (StringUtils.hasText(message)) {
                return response(headers, new ExceptionMessage(exception));
            }
        }

        return response(headers, null);
    }

    private static ResponseEntity<ExceptionMessage> response(HttpHeaders headers, ExceptionMessage body) {

        Assert.notNull(headers, "Headers must not be null!");

        return new ResponseEntity<>(body, headers, HttpStatus.CONFLICT);
    }

    /**
     * Send a {@code 409 Conflict} in case of concurrent modification.
     *
     * @param e the exception to handle
     * @return conflict response with an exception message body when a message is available
     */
    @ExceptionHandler({
        LockOwnerException.class, OptimisticLockException.class, OptimisticLockingFailureException.class,
        PessimisticLockException.class, PessimisticLockingFailureException.class
    })
    ResponseEntity<ExceptionMessage> handleConflict(Exception e) {
        return conflictResponse(e);
    }

    @ExceptionHandler(MethodNotAllowedException.class)
    public ResponseEntity<Void> handleMethodNotAllowed() {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).build();
    }

    public static class ExceptionMessage {

        private final Throwable throwable;

        public ExceptionMessage(Throwable throwable) {
            this.throwable = throwable;
        }

        @JsonProperty("message")
        public String getMessage() {
            return throwable.getMessage();
        }

        @JsonProperty("cause")
        public ExceptionMessage getCause() {
            return throwable.getCause() != null ? new StoreRestExceptionHandler.ExceptionMessage(throwable.getCause()) : null;
        }
    }
}
