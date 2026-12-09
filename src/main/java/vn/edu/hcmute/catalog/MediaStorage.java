package vn.edu.hcmute.catalog;

import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Component
class MediaStorage {
    private static final String PREFIX = "/media/";
    private final EntityManager entityManager;

    MediaStorage(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    String replace(String previous, String rawUrl, Boolean removeImage, MultipartFile file) {
        String url = CatalogService.imageUrl(rawUrl);
        if (file != null && !file.isEmpty()) {
            if (url != null || Boolean.TRUE.equals(removeImage)) {
                throw CatalogException.invalid("Chọn một cách cập nhật ảnh.");
            }
            String attachment = save(file);
            remove(previous);
            return attachment;
        }
        if (url != null || Boolean.TRUE.equals(removeImage)) {
            remove(previous);
            return url;
        }
        return previous;
    }

    @Transactional(readOnly = true)
    public CatalogImage read(UUID id) {
        CatalogImage image = entityManager.find(CatalogImage.class, id);
        if (image == null) {
            throw CatalogException.missing("Không tìm thấy ảnh.");
        }
        return image;
    }

    void remove(String url) {
        if (url != null && url.startsWith(PREFIX)) {
            CatalogImage image = entityManager.find(CatalogImage.class, UUID.fromString(url.substring(PREFIX.length())));
            if (image != null) {
                entityManager.remove(image);
            }
        }
    }

    private String save(MultipartFile file) {
        if (file.getSize() > 2 * 1024 * 1024) {
            throw CatalogException.invalid("Ảnh tối đa 2 MB.");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw CatalogException.invalid("Không đọc được tệp ảnh.");
        }
        String contentType = imageType(bytes);
        UUID id = UUID.randomUUID();
        entityManager.persist(new CatalogImage(id, contentType, bytes));
        return PREFIX + id;
    }

    private static String imageType(byte[] bytes) {
        if (bytes.length >= 20 && (bytes[0] & 0xff) == 0x89 && bytes[1] == 'P'
                && bytes[2] == 'N' && bytes[3] == 'G' && bytes[4] == 13
                && bytes[5] == 10 && bytes[6] == 26 && bytes[7] == 10) {
            return "image/png";
        }
        if (bytes.length >= 4 && (bytes[0] & 0xff) == 0xff
                && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff) {
            return "image/jpeg";
        }
        throw CatalogException.invalid("Hãy chọn một tệp ảnh PNG hoặc JPG.");
    }
}
