package online_shop.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.Set;
import java.util.ResourceBundle;
import java.util.Locale;

@Service
public class FileStorageService {

    private static final ResourceBundle bundle =
            ResourceBundle.getBundle("messages", Locale.forLanguageTag("fa"));

    // مسیر ذخیره فایل‌ها در سیستم شما
    private final Path fileStorageLocation = Paths.get("uploads/products").toAbsolutePath().normalize();

    public FileStorageService() {
        try {
            // ساخت پوشه در صورت عدم وجود
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("نمیتوان پوشه ذخیره عکس‌ها را ایجاد کرد.", ex);
        }
    }

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of(".jpg", ".jpeg", ".png", ".webp");

    public String storeFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    bundle.getString("product.image.empty")
            );
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null || !originalFileName.contains(".")) {
            throw new IllegalArgumentException(
                    bundle.getString("product.image.invalid.format")
            );
        }

        String fileExtension = originalFileName
                .substring(originalFileName.lastIndexOf("."))
                .toLowerCase(java.util.Locale.ROOT);

        if (!ALLOWED_EXTENSIONS.contains(fileExtension)) {
            throw new IllegalArgumentException(
                    bundle.getString("product.image.invalid.format")
            );
        }

        try {
            String newFileName = UUID.randomUUID() + fileExtension;

            Path targetLocation = this.fileStorageLocation.resolve(newFileName);

            Files.copy(
                    file.getInputStream(),
                    targetLocation,
                    StandardCopyOption.REPLACE_EXISTING
            );

            return newFileName;

        } catch (IOException ex) {
            throw new RuntimeException("خطا در ذخیره فایل!", ex);
        }
    }
}

