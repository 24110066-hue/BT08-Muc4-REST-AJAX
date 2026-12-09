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
import vn.edu.hcmute.catalog.CatalogData.CategoryInput;
import vn.edu.hcmute.catalog.CatalogData.CategoryView;

@RestController
@RequestMapping("/api/category")
public class CategoryApiController {
    private final CatalogService catalog;

    CategoryApiController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    List<CategoryView> list() {
        return catalog.allCategories();
    }

    @GetMapping("/search")
    PageView<CategoryView> search(@RequestParam(defaultValue = "") String keyword,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "5") int size) {
        return catalog.searchCategories(keyword, page, size);
    }

    @GetMapping("/{id}")
    CategoryView detail(@PathVariable Long id) {
        return catalog.category(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<CategoryView> create(@RequestBody CategoryInput input) {
        return created(catalog.createCategory(input, null));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<CategoryView> createWithImage(@RequestPart("data") CategoryInput input,
                                             @RequestPart(value = "icon", required = false) MultipartFile image) {
        return created(catalog.createCategory(input, image));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    CategoryView update(@PathVariable Long id, @RequestBody CategoryInput input) {
        return catalog.updateCategory(id, input, null);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    CategoryView updateWithImage(@PathVariable Long id, @RequestPart("data") CategoryInput input,
                             @RequestPart(value = "icon", required = false) MultipartFile image) {
        return catalog.updateCategory(id, input, image);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        catalog.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<CategoryView> created(CategoryView result) {
        return ResponseEntity.created(URI.create("/api/category/" + result.id())).body(result);
    }
}
