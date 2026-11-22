package nangorblast.common;

import java.util.Collections;
import java.util.List;

/**
 * Exception thrown when a map fails validation checks.
 */
public class InvalidMapException extends GameException {
    private final List<String> validationErrors;

    public InvalidMapException(String message) {
        super(message);
        this.validationErrors = Collections.singletonList(message);
    }

    public InvalidMapException(String message, List<String> errors) {
        super(message + ": " + String.join("; ", errors));
        this.validationErrors = errors != null ? Collections.unmodifiableList(errors) : Collections.emptyList();
    }

    public List<String> getValidationErrors() {
        return validationErrors;
    }
}
