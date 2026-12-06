package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception;

// Handling: Services throw it for rule violations such as a wrong email domain, a duplicate email, an expired token or a wrong admin code. Views catch it and show Notification.show(e.getMessage()).
// Contains: Extends RuntimeException, takes a user-readable message.

import lombok.Getter;

@Getter
// Custom error thrown when a user enters invalid input like a wrong password
public class ValidationException extends RuntimeException {

    // Stores which form input box had the error
    private final String field;

    // Creates an error with just a message
    public ValidationException(String message) {
        this(null, message);
    }

    // Creates an error linked to a specific input box and message
    public ValidationException(String field, String message) {
        // Passes the error message to RuntimeException
        super(message);
        // Saves the input box name
        this.field = field;
    }
}