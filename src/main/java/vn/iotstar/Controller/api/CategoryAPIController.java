package vn.iotstar.Controller.api;

import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.entity.Category;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;
import vn.iotstar.service.IStorageService;

@RestController
@RequestMapping(path = "/api/category")
public class CategoryAPIController {

    @Autowired
    private ICategoryService categoryService;

    @Autowired
    private IProductService productService;

    @Autowired
    private IStorageService storageService;

    @GetMapping
    public ResponseEntity<Response> getAllCategory() {
        return new ResponseEntity<>(
                new Response(true, "Thành công", categoryService.findAll()), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Response> getCategoryByPath(@PathVariable("id") Long id) {
        return findCategoryResponse(id);
    }

    @PostMapping(path = "/getCategory")
    public ResponseEntity<Response> getCategory(@RequestParam("id") Long id) {
        return findCategoryResponse(id);
    }

    private ResponseEntity<Response> findCategoryResponse(Long id) {
        Optional<Category> category = categoryService.findById(id);
        if (category.isPresent()) {
            return new ResponseEntity<>(new Response(true, "Thành công", category.get()), HttpStatus.OK);
        }
        return new ResponseEntity<>(new Response(false, "Không tìm thấy Category", null), HttpStatus.NOT_FOUND);
    }

    @PostMapping(path = "/addCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> addCategory(
            @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        String trimmedName = categoryName != null ? categoryName.trim() : "";
        if (!StringUtils.hasText(trimmedName) || trimmedName.length() > 255) {
            return new ResponseEntity<>(
                    new Response(false, "Tên Category không được trống và tối đa 255 ký tự", null),
                    HttpStatus.BAD_REQUEST);
        }

        Optional<Category> optCategory = categoryService.findByCategoryNameIgnoreCase(trimmedName);
        if (optCategory.isPresent()) {
            return new ResponseEntity<>(
                    new Response(false, "Category đã tồn tại trong hệ thống", optCategory.get()),
                    HttpStatus.BAD_REQUEST);
        }

        Category category = new Category();
        if (icon != null && !icon.isEmpty()) {
            String storedName = storageService.getSorageFilename(icon, UUID.randomUUID().toString());
            storageService.store(icon, storedName);
            category.setIcon(storedName);
        }
        category.setCategoryName(trimmedName);
        categoryService.save(category);
        return new ResponseEntity<>(new Response(true, "Thêm Thành công", category), HttpStatus.OK);
    }

    @PutMapping(path = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> updateCategory(
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return new ResponseEntity<>(
                    new Response(false, "Không tìm thấy Category", null), HttpStatus.NOT_FOUND);
        }

        String trimmedName = categoryName != null ? categoryName.trim() : "";
        if (!StringUtils.hasText(trimmedName) || trimmedName.length() > 255) {
            return new ResponseEntity<>(
                    new Response(false, "Tên Category không được trống và tối đa 255 ký tự", null),
                    HttpStatus.BAD_REQUEST);
        }

        Optional<Category> duplicate = categoryService.findByCategoryNameIgnoreCase(trimmedName);
        if (duplicate.isPresent() && !duplicate.get().getCategoryId().equals(categoryId)) {
            return new ResponseEntity<>(
                    new Response(false, "Tên Category đã tồn tại", null), HttpStatus.BAD_REQUEST);
        }

        Category category = optCategory.get();
        if (icon != null && !icon.isEmpty()) {
            String storedName = storageService.getSorageFilename(icon, UUID.randomUUID().toString());
            storageService.store(icon, storedName);
            category.setIcon(storedName);
        }
        category.setCategoryName(trimmedName);
        categoryService.save(category);
        return new ResponseEntity<>(new Response(true, "Cập nhật Thành công", category), HttpStatus.OK);
    }

    @DeleteMapping(path = "/deleteCategory")
    public ResponseEntity<Response> deleteCategory(@RequestParam("categoryId") Long categoryId) {
        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return new ResponseEntity<>(
                    new Response(false, "Không tìm thấy Category", null), HttpStatus.NOT_FOUND);
        }
        if (productService.existsByCategoryId(categoryId)) {
            return new ResponseEntity<>(
                    new Response(false, "Không thể xóa Category đang có Product liên quan", null),
                    HttpStatus.BAD_REQUEST);
        }
        categoryService.delete(optCategory.get());
        return new ResponseEntity<>(new Response(true, "Xóa Thành công", optCategory.get()), HttpStatus.OK);
    }
}
