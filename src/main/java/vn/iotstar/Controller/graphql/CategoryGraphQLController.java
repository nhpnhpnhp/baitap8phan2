package vn.iotstar.Controller.graphql;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;

import vn.iotstar.entity.Category;
import vn.iotstar.model.CategoryInput;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;

@Controller
public class CategoryGraphQLController {

    @Autowired
    private ICategoryService categoryService;

    @Autowired
    private IProductService productService;

    @QueryMapping
    public List<Category> categories() {
        return categoryService.findAll();
    }

    @QueryMapping
    public Category categoryById(@Argument Long id) {
        return categoryService.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy Category với ID: " + id));
    }

    @QueryMapping
    public Page<Category> searchCategories(
            @Argument String keyword,
            @Argument int page,
            @Argument int size) {
        int safePage = Math.max(page, 0);
        int safeSize = size > 0 ? size : 5;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("categoryId").ascending());
        if (StringUtils.hasText(keyword)) {
            return categoryService.findByCategoryNameContainingIgnoreCase(keyword.trim(), pageable);
        }
        return categoryService.findAll(pageable);
    }

    @MutationMapping
    public Category createCategory(@Argument CategoryInput input) {
        String name = validateCategoryInput(input, null);
        Category category = new Category();
        category.setCategoryName(name);
        if (StringUtils.hasText(input.getIcon())) {
            category.setIcon(input.getIcon().trim());
        }
        return categoryService.save(category);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id, @Argument CategoryInput input) {
        Category existing = categoryService.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy Category với ID: " + id));
        String name = validateCategoryInput(input, id);
        existing.setCategoryName(name);
        if (input.getIcon() != null) {
            String trimmedIcon = input.getIcon().trim();
            existing.setIcon(trimmedIcon.isEmpty() ? null : trimmedIcon);
        }
        return categoryService.save(existing);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        Category existing = categoryService.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy Category với ID: " + id));
        if (productService.existsByCategoryId(id)) {
            throw new IllegalArgumentException("Không thể xóa Category đang có Product liên quan");
        }
        categoryService.delete(existing);
        return true;
    }

    private String validateCategoryInput(CategoryInput input, Long excludeId) {
        if (input == null || !StringUtils.hasText(input.getCategoryName())) {
            throw new IllegalArgumentException("Tên Category không được để trống");
        }
        String name = input.getCategoryName().trim();
        if (name.length() > 255) {
            throw new IllegalArgumentException("Tên Category không được vượt quá 255 ký tự");
        }
        Optional<Category> dup = categoryService.findByCategoryNameIgnoreCase(name);
        if (dup.isPresent() && (excludeId == null || !dup.get().getCategoryId().equals(excludeId))) {
            throw new IllegalArgumentException("Tên Category đã tồn tại");
        }
        return name;
    }
}
