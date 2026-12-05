package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config;

// RegistrationService and AuthService inject the encoder, so nobody creates their own.
// Contains: A PasswordEncoder bean (BCryptPasswordEncoder). If you use Vaadin's Spring Security support, also the allowed public routes: login, both register views, forgot and reset password.

public class SecurityConfig {
}
