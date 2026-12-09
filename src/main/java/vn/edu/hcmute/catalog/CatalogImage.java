package vn.edu.hcmute.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "catalog_images")
class CatalogImage {
    @Id
    private UUID id;

    @Column(nullable = false, length = 30)
    private String contentType;

    @Lob
    @Column(nullable = false)
    private byte[] content;

    protected CatalogImage() {
    }

    CatalogImage(UUID id, String contentType, byte[] content) {
        this.id = id;
        this.contentType = contentType;
        this.content = content;
    }

    String contentType() {
        return contentType;
    }

    byte[] content() {
        return content;
    }
}
