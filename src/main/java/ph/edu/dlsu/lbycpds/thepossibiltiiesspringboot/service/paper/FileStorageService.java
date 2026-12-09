package ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.service.paper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ph.edu.dlsu.lbycpds.thepossibiltiiesspringboot.model.Paper;

@Service
public class FileStorageService {
    private final Path uploadRoot;
    private final long maxBytes;

    public FileStorageService(
            @Value("${app.upload-dir:uploads/papers}") String uploadDir,
            @Value("${app.upload-dir:uploads/comments}") String uploadDirComment,
            @Value("${app.max-pdf-size-mb:25}") long maxPdfSizeMb) throws IOException {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.maxBytes = Math.max(1L, maxPdfSizeMb) * 1024L * 1024L;
        Files.createDirectories(this.uploadRoot);
    }

    public boolean existsByCallNumber(String callNumber) {
        if (callNumber == null || callNumber.isBlank()) {
            return false;
        }
        try {
            Path target = resolveCallNumberPath(callNumber);
            return Files.exists(target);
        } catch (IllegalArgumentException | SecurityException e) {
            return false;
        }
    }

    public String save(
            String callNumber,
            String originalFileName,
            String mimeType,
            long fileSize,
            InputStream content) throws IOException {
        boolean isPdfName = originalFileName != null && originalFileName.toLowerCase(Locale.ROOT).endsWith(".pdf");
        boolean isPdfMime = mimeType == null || mimeType.equalsIgnoreCase("application/pdf");
        if (!isPdfName || !isPdfMime) {
            throw new IllegalArgumentException("Only PDF files are allowed.");
        }
        if (fileSize < 0 || fileSize > maxBytes) {
            throw new IllegalArgumentException("PDF exceeds the maximum allowed size.");
        }

        Path target = resolveCallNumberPath(callNumber);
        try (InputStream in = content) {
            long copied = Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            if (copied > maxBytes) {
                Files.deleteIfExists(target);
                throw new IllegalArgumentException("PDF exceeds the maximum allowed size.");
            }
        }
        return target.toString();
    }

    public String saveComment(
            String callNumber,
            String originalFileName,
            String mimeType,
            long fileSize,
            InputStream content) throws IOException {
        boolean isPdfName = originalFileName != null && originalFileName.toLowerCase(Locale.ROOT).endsWith(".pdf");
        boolean isPdfMime = mimeType == null || mimeType.equalsIgnoreCase("application/pdf");
        if (!isPdfName || !isPdfMime) {
            throw new IllegalArgumentException("Only PDF files are allowed.");
        }
        if (fileSize < 0 || fileSize > maxBytes) {
            throw new IllegalArgumentException("PDF exceeds the maximum allowed size.");
        }

        Path target = resolveCallNumberPath(callNumber);
        try (InputStream in = content) {
            long copied = Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            if (copied > maxBytes) {
                Files.deleteIfExists(target);
                throw new IllegalArgumentException("PDF exceeds the maximum allowed size.");
            }
        }
        return target.toString();
    }

    public String saveCommentForPaper(
            Paper paper,
            String originalFileName,
            String mimeType,
            long fileSize,
            InputStream content) throws IOException {
        if (paper == null) {
            throw new IllegalArgumentException("Paper is required.");
        }
        String key = (paper.getCallNumber() != null && !paper.getCallNumber().isBlank())
                ? paper.getCallNumber() + "-comment"
                : "paper-" + paper.getId() + "-comment";
        return saveComment(key, originalFileName, mimeType, fileSize, content);
    }

    public InputStream load(String storedPath) throws IOException {
        if (storedPath == null || storedPath.isBlank()) {
            throw new IOException("No PDF path recorded.");
        }
        Path path = Paths.get(storedPath).toAbsolutePath().normalize();
        if (!path.startsWith(uploadRoot) || !Files.exists(path)) {
            throw new IOException("PDF file not found.");
        }
        return Files.newInputStream(path);
    }

    private Path resolveCallNumberPath(String callNumber) {
        if (callNumber == null || callNumber.isBlank()) {
            throw new IllegalArgumentException("Call number is required.");
        }
        String sanitized = callNumber.trim().replaceAll("[^A-Za-z0-9._-]", "_");
        if (sanitized.isBlank() || ".".equals(sanitized) || "..".equals(sanitized)) {
            throw new IllegalArgumentException("Invalid call number.");
        }
        Path target = uploadRoot.resolve(sanitized + ".pdf").normalize();
        if (!target.startsWith(uploadRoot)) {
            throw new SecurityException("Invalid target path.");
        }
        return target;
    }
}