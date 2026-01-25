package mini.projectt.BusReservation.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import io.imagekit.sdk.ImageKit;
import io.imagekit.sdk.models.FileCreateRequest;
import io.imagekit.sdk.models.results.Result;

@Service
public class ImageKitService {

    public String upload(MultipartFile file, String folder) {

        try {
            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("File is empty");
            }

            String originalName = file.getOriginalFilename();
            if (originalName == null || !originalName.contains(".")) {
                throw new IllegalArgumentException("Invalid file name");
            }

            String lower = originalName.toLowerCase();

            // ✅ allow only image types
            if (!(lower.endsWith(".jpg")
                    || lower.endsWith(".jpeg")
                    || lower.endsWith(".png"))) {
                throw new IllegalArgumentException("Only JPG, JPEG, PNG allowed");
            }

            String extension = lower.substring(lower.lastIndexOf("."));
            String safeFileName = UUID.randomUUID() + extension;

            FileCreateRequest request = new FileCreateRequest(
                    file.getBytes(),
                    safeFileName
            );

            request.setFolder(folder);                // /bus-images
            request.setUseUniqueFileName(true);       // avoid overwrite

            Result result = ImageKit.getInstance().upload(request);

            if (result == null || result.getUrl() == null) {
                throw new RuntimeException("Upload failed");
            }

            return result.getUrl();

        } catch (Exception e) {
            throw new RuntimeException("Image upload failed: " + e.getMessage(), e);
        }
    }
}
