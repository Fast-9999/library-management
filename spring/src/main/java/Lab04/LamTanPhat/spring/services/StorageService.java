package Lab04.LamTanPhat.spring.services;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class StorageService {

    private final Path rootLocation = Paths.get("uploads");

    public StorageService() {
        try {
            // Tạo thư mục uploads nếu chưa có
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Không thể khởi tạo thư mục lưu trữ!", e);
        }
    }

    // Hàm lưu file và trả về tên file mới
    public String store(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new RuntimeException("Không thể lưu file rỗng.");
            }

            // Tạo tên file ngẫu nhiên để tránh trùng lặp (VD: ảnh.jpg -> sdhfks-dfksdf.jpg)
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();

            // Đường dẫn đích
            Path destinationFile = this.rootLocation.resolve(
                    Paths.get(fileName)).normalize().toAbsolutePath();

            // Lưu file vào ổ cứng
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            return fileName; // Trả về tên file để lưu vào DB

        } catch (IOException e) {
            throw new RuntimeException("Lỗi khi lưu file.", e);
        }
    }
}