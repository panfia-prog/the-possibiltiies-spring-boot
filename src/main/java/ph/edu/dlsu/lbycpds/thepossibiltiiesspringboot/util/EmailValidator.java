package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.util;

// Handling: Pure static methods with no Spring annotations. isDlsuEmail checks that the lowercase email ends with @dlsud.edu.ph. RegistrationService calls it.
// Contains: static boolean isValidFormat(String), static boolean isDlsuEmail(String)

import java.util.Locale;
import java.util.regex.Pattern;

public final class EmailValidator {

    public static final String DLSU_DOMAIN = "@dlsu.edu.ph";

    private static final Pattern FORMAT = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private EmailValidator() { }

    public static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isValidFormat(String email) {
        return FORMAT.matcher(normalize(email)).matches();
    }

    public static boolean isDlsuEmail(String email) {
        return normalize(email).endsWith(DLSU_DOMAIN);
    }
}

