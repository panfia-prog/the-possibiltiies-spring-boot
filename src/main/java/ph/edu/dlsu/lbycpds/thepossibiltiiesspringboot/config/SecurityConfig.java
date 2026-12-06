package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config;

// RegistrationService and AuthService inject the encoder, so nobody creates their own.
// Contains: A PasswordEncoder bean (BCryptPasswordEncoder). If you use Vaadin's Spring Security support, also the allowed public routes: login, both register views, forgot and reset password.

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// Tells Spring to read this class on startup for @Bean setup methods
@Configuration
// Activates Spring Security and replaces Spring Boot's default settings with our custom rules below
@EnableWebSecurity
public class SecurityConfig {

    // Creates one shared BCrypt encoder so RegistrationService, AuthService, and DataInitializer can hash/verify passwords safely.
    // Saves this PasswordEncoder in Spring so any service can inject it instead of creating a new one
    @Bean
    // builds and returns the password encoder
    public PasswordEncoder passwordEncoder() {
        // Uses BCrypt to turn passwords into irreversible hashes before saving to the database
        return new BCryptPasswordEncoder();
    }

    // Configures how incoming browser requests are handled, letting RouteGuard manage page access instead of Spring Security's default login page.
    // Registers this customized security rule chain with Spring Security
// Tells Spring Security to step aside so RouteGuard can handle login and page access instead
    // Saves these custom security rules in Spring
    @Bean
    // Sets up the web security rules for incoming requests
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // Allows all requests through (RouteGuard handles login checks and redirects)
        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                // Turns off Spring's CSRF check because Vaadin already has its own
                .csrf(csrf -> csrf.disable())
                // Allows our own app to display PDFs inside an iframe
                .headers(h -> h.frameOptions(f -> f.sameOrigin()));
        // Builds and returns the finished security rules
        return http.build();
    }
}