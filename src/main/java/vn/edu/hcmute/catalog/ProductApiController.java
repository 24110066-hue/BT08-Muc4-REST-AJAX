package vn.edu.hcmute.catalog;

import java.net.URI;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.hcmute.catalog.CatalogData.PageView;
import vn.edu.hcmute.catalog.CatalogData.ProductInput;
import vn.edu.hcmute.catalog.CatalogData.ProductView;

@RestController
@RequestMapping("/api/product")
public class ProductApiController {
    private final CatalogService catalog;

    ProductApiController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    List<ProductView> list() {
        return catalog.allProducts();
    }

    @GetMapping("/search")
    PageView<ProductView> search(@RequestParam(defaultValue = "") String keyword,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "5") int size) {
        return catalog.searchProducts(keyword, page, size);
    }

    @GetMapping("/{id}")
    ProductView detail(@PathVariable Long id) {
        return catalog.product(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProductView> create(@RequestBody ProductInput input) {
        return created(catalog.createProduct(input, null));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<ProductView> createWithImage(@RequestPart("data") ProductInput input,
                                             @RequestPart(value = "imageFile", required = false) MultipartFile image) {
        return created(catalog.createProduct(input, image));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    ProductView update(@PathVariable Long id, @RequestBody ProductInput input) {
        return catalog.updateProduct(id, input, null);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ProductView updateWithImage(@PathVariable Long id, @RequestPart("data") ProductInput input,
                             @RequestPart(value = "imageFile", required = false) MultipartFile image) {
        return catalog.updateProduct(id, input, image);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        catalog.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<ProductView> created(ProductView result) {
        return ResponseEntity.created(URI.create("/api/product/" + result.id())).body(result);
    }
}
