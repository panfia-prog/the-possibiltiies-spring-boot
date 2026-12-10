package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

// App Properties
// setup

@Component
@ConfigurationProperties(prefix = "possibilities")
@Data
public class AppProperties {
    private String adminRegistrationCode = "ADMIN_DLSU";
    private String uploadDir = "uploads";
    private int maxPdfSizeMb = 20;
    private int resetTokenMinutes = 30;
    private String baseUrl = "http://localhost:8080";

}
