package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception;

// Handling: PaperReviewService throws it when, for example, a Librarian tries to approve a paper or a Professor tries to archive one.
// Contains: Extends RuntimeException.

// Thrown when a user's role is not allowed to do something.
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) { super(message); }
}
