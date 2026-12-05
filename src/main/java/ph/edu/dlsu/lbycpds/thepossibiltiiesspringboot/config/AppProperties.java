package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.config;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "possibilities")
public class AppProperties {

    @Setter
    private String adminRegistrationCode = "ANIMO_ADMIN";
    @Setter
    private String uploadDir = "uploads";
    @Setter
    private int maxPdfSizeMb = 20;
    @Setter
    private int resetTokenMinutes = 30;
    @Setter
    private String baseUrl = "http://localhost:8080";
    private final FirstAdmin firstAdmin = new FirstAdmin();

    public static class FirstAdmin {
        private String firstName = "Library";
        private String lastName = "Admin";
        private String email = "admin@dlsu.edu.ph";
        private String password = "ANIMO_LIB";

        public String getFirstName() {
            return firstName; }

        public void setFirstName(String v) {
            this.firstName = v; }

        public String getLastName() {
            return lastName; }

        public void setLastName(String v) {
            this.lastName = v; }

        public String getEmail() {
            return email; }

        public void setEmail(String v) {
            this.email = v; }

        public String getPassword() {
            return password; }

        public void setPassword(String v) {
            this.password = v; }
    }

    public String getAdminRegistrationCode() {
        return adminRegistrationCode; }

    public String getUploadDir() {
        return uploadDir; }

    public int getMaxPdfSizeMb() {
        return maxPdfSizeMb; }

    public int getResetTokenMinutes() {
        return resetTokenMinutes; }

    public String getBaseUrl() {
        return baseUrl; }

    public FirstAdmin getFirstAdmin() {
        return firstAdmin; }
}
