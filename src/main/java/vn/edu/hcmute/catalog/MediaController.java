package vn.edu.hcmute.catalog;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class MediaController {
    private final MediaStorage media;

    MediaController(MediaStorage media) {
        this.media = media;
    }

    @GetMapping("/media/{id}")
    ResponseEntity<byte[]> image(@PathVariable UUID id) {
        CatalogImage image = media.read(id);
        return ResponseEntity.ok().cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS))
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.parseMediaType(image.contentType()))
                .body(image.content());
    }
}
