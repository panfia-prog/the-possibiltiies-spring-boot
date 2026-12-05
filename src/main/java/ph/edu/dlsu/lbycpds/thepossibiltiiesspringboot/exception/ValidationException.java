package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception;

// Handling: Services throw it for rule violations such as a wrong email domain, a duplicate email, an expired token or a wrong admin code. Views catch it and show Notification.show(e.getMessage()).
// Contains: Extends RuntimeException, takes a user-readable message.

public class ValidationException extends RuntimeException {
}
