package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception;

// Handling: Register it for each session in a VaadinServiceInitListener. It logs the error and shows a generic "Something went wrong" notification. @ControllerAdvice does not catch exceptions inside Vaadin views, so don't use it here.
// Contains: Implements Vaadin's ErrorHandler.

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.server.ErrorEvent;
import com.vaadin.flow.server.ErrorHandler;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class GlobalErrorHandler implements ErrorHandler {

    @Override
    public void error(ErrorEvent event) {
        Throwable t = event.getThrowable();
        while (t.getCause() != null && !isBusinessError(t)) t = t.getCause();
        final Throwable cause = t;

        if (!isBusinessError(cause)) log.error("Unhandled error", event.getThrowable());

        UI ui = UI.getCurrent();
        if (ui == null) return;
        ui.access(() -> {
            String msg = isBusinessError(cause) ? cause.getMessage() : "Something went wrong. Please try again.";
            Notification n = Notification.show(msg, 4000, Notification.Position.MIDDLE);
            n.addThemeVariants(NotificationVariant.LUMO_ERROR);
        });
    }

    private boolean isBusinessError(Throwable t) {
        return t instanceof ValidationException || t instanceof AccessDeniedException;
    }
}
