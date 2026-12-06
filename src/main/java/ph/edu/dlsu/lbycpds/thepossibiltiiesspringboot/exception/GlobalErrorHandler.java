package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception;

// Handling: Register it for each session in a VaadinServiceInitListener. It logs the error and shows a generic "Something went wrong" notification. @ControllerAdvice does not catch exceptions inside Vaadin views, so don't use it here.
// Contains: Implements Vaadin's ErrorHandler.

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.server.ErrorEvent;
import com.vaadin.flow.server.ErrorHandler;
import lombok.extern.slf4j.Slf4j;

// for printing error messages
@Slf4j
//shows a red pop-up message instead of crashing
public class GlobalErrorHandler implements ErrorHandler {

    @Override
    public void error(ErrorEvent event) {
        // Gets the error that was thrown
        Throwable t = event.getThrowable();
        // finds the cause of the error
        while (t.getCause() != null && !isBusinessError(t)) t = t.getCause();
        // Stores the cause so the pop-up code below can use it
        final Throwable cause = t;

        // an unexpected crash prints the full error in the console
        if (!isBusinessError(cause)) log.error("Unhandled error", event.getThrowable());

        // Gets the user's current browser tab
        UI ui = UI.getCurrent();
        // Stops here if there is no active browser tab
        if (ui == null) return;
        // displays the pop-up message on the user's screen
        ui.access(() -> {
            // Picks the exact message for known errors or a general one for crashes
            String msg = isBusinessError(cause) ? cause.getMessage() : "Something went wrong. Please try again.";
            // displays a pop-up that lasts for 4 secs in the center of the screen
            Notification n = Notification.show(msg, 4000, Notification.Position.MIDDLE);
            // makes the pop-up red
            n.addThemeVariants(NotificationVariant.LUMO_ERROR);
        });
    }

    // Checks if this error can be shown to the user
    private boolean isBusinessError(Throwable t) {
        return t instanceof ValidationException || t instanceof AccessDeniedException;
    }
}
