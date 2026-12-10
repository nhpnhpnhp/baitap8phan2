package vn.iotstar.Controller.graphql;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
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
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.ProductInput;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;

@Controller
public class ProductGraphQLController {

    @Autowired
    private IProductService productService;

    @Autowired
    private ICategoryService categoryService;

    @QueryMapping
    public List<Product> productsSortedByPrice() {
        return productService.findAllSortedByPriceAsc();
    }

    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        if (categoryService.findById(categoryId).isEmpty()) {
            throw new NoSuchElementException("Không tìm thấy Category với ID: " + categoryId);
        }
        return productService.findByCategoryIdSortedByPriceAsc(categoryId);
    }

    @QueryMapping
    public Page<Product> searchProducts(
            @Argument String keyword,
            @Argument int page,
            @Argument int size) {
        int safePage = Math.max(page, 0);
        int safeSize = size > 0 ? size : 5;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("productId").ascending());
        if (StringUtils.hasText(keyword)) {
            return productService.findByProductNameContainingIgnoreCase(keyword.trim(), pageable);
        }
        return productService.findAll(pageable);
    }

    @QueryMapping
    public Product productById(@Argument Long id) {
        return productService.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy Product với ID: " + id));
    }

    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        Category category = validateAndGetCategory(input, null);
        Product product = new Product();
        applyInput(product, input, category);
        product.setCreateDate(new Timestamp(System.currentTimeMillis()));
        return productService.save(product);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
        Product existing = productService.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy Product với ID: " + id));
        Category category = validateAndGetCategory(input, id);
        applyInput(existing, input, category);
        return productService.save(existing);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        Product existing = productService.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy Product với ID: " + id));
        productService.delete(existing);
        return true;
    }

    @SchemaMapping(typeName = "Product", field = "createDate")
    public String createDate(Product product) {
        if (product.getCreateDate() == null) {
            return null;
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(product.getCreateDate());
    }

    private Category validateAndGetCategory(ProductInput input, Long excludeId) {
        if (input == null || !StringUtils.hasText(input.getProductName())) {
            throw new IllegalArgumentException("Tên Product không được để trống");
        }
        String name = input.getProductName().trim();
        if (name.length() > 500) {
            throw new IllegalArgumentException("Tên Product không được vượt quá 500 ký tự");
        }
        if (input.getUnitPrice() == null || input.getUnitPrice() < 0) {
            throw new IllegalArgumentException("Giá Product phải >= 0");
        }
        if (input.getQuantity() == null || input.getQuantity() < 0) {
            throw new IllegalArgumentException("Số lượng Product phải >= 0");
        }
        if (input.getDiscount() != null && input.getDiscount() < 0) {
            throw new IllegalArgumentException("Giảm giá phải >= 0");
        }
        if (input.getCategoryId() == null) {
            throw new IllegalArgumentException("Vui lòng chọn Category");
        }
        Optional<Product> dup = productService.findByProductNameIgnoreCase(name);
        if (dup.isPresent() && (excludeId == null || !dup.get().getProductId().equals(excludeId))) {
            throw new IllegalArgumentException("Tên Product đã tồn tại");
        }
        return categoryService.findById(input.getCategoryId())
                .orElseThrow(() -> new NoSuchElementException("Category không tồn tại với ID: " + input.getCategoryId()));
    }

    private void applyInput(Product product, ProductInput input, Category category) {
        product.setProductName(input.getProductName().trim());
        product.setQuantity(input.getQuantity());
        product.setUnitPrice(input.getUnitPrice());
        product.setDiscount(input.getDiscount() != null ? input.getDiscount() : 0);
        product.setDescription(input.getDescription() != null ? input.getDescription().trim() : "");
        product.setStatus(input.getStatus() != null ? input.getStatus().shortValue() : (short) 1);
        product.setCategory(category);
        if (input.getImages() != null) {
            String trimmedImg = input.getImages().trim();
            product.setImages(trimmedImg.isEmpty() ? null : trimmedImg);
        }
    }
}
