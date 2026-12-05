package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.exception;

// Handling: Register it for each session in a VaadinServiceInitListener. It logs the error and shows a generic "Something went wrong" notification. @ControllerAdvice does not catch exceptions inside Vaadin views, so don't use it here.
// Contains: Implements Vaadin's ErrorHandler.


import com.vaadin.flow.server.ErrorEvent;
import com.vaadin.flow.server.ErrorHandler;

public class GlobalErrorHandler implements ErrorHandler {

    @Override
    public void error(ErrorEvent event) {

    }
}
