package vn.iotstar.Controller.api;

import java.sql.Timestamp;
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
import vn.iotstar.entity.Product;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;
import vn.iotstar.service.IStorageService;

@RestController
@RequestMapping(path = "/api/product")
public class ProductApiController {

    @Autowired
    private IProductService productService;

    @Autowired
    private ICategoryService categoryService;

    @Autowired
    private IStorageService storageService;

    @GetMapping
    public ResponseEntity<Response> getAllProduct() {
        return new ResponseEntity<>(
                new Response(true, "Thành công", productService.findAll()), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Response> getProductByPath(@PathVariable("id") Long id) {
        return findProductResponse(id);
    }

    @PostMapping(path = "/getProduct")
    public ResponseEntity<Response> getProduct(@RequestParam("id") Long id) {
        return findProductResponse(id);
    }

    private ResponseEntity<Response> findProductResponse(Long id) {
        Optional<Product> opt = productService.findById(id);
        if (opt.isPresent()) {
            return new ResponseEntity<>(new Response(true, "Thành công", opt.get()), HttpStatus.OK);
        }
        return new ResponseEntity<>(new Response(false, "Không tìm thấy Product", null), HttpStatus.NOT_FOUND);
    }

    @PostMapping(path = "/addProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> addProduct(
            @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", required = false, defaultValue = "0") Double discount,
            @RequestParam(value = "description", required = false, defaultValue = "") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "status", required = false, defaultValue = "1") Short status) {

        String trimmedName = productName != null ? productName.trim() : "";
        Response validationError = validateProductParams(trimmedName, unitPrice, discount, quantity);
        if (validationError != null) {
            return new ResponseEntity<>(validationError, HttpStatus.BAD_REQUEST);
        }

        Optional<Product> dup = productService.findByProductNameIgnoreCase(trimmedName);
        if (dup.isPresent()) {
            return new ResponseEntity<>(
                    new Response(false, "Sản phẩm này đã tồn tại trong hệ thống", dup.get()),
                    HttpStatus.BAD_REQUEST);
        }

        Optional<Category> optCate = categoryService.findById(categoryId);
        if (optCate.isEmpty()) {
            return new ResponseEntity<>(
                    new Response(false, "Category không tồn tại", null), HttpStatus.BAD_REQUEST);
        }

        Product product = new Product();
        product.setProductName(trimmedName);
        product.setUnitPrice(unitPrice);
        product.setDiscount(discount != null ? discount : 0);
        product.setDescription(description != null ? description.trim() : "");
        product.setQuantity(quantity);
        product.setStatus(status != null ? status : (short) 1);
        product.setCategory(optCate.get());
        product.setCreateDate(new Timestamp(System.currentTimeMillis()));

        if (imageFile != null && !imageFile.isEmpty()) {
            String storedName = storageService.getSorageFilename(imageFile, UUID.randomUUID().toString());
            storageService.store(imageFile, storedName);
            product.setImages(storedName);
        }

        Product saved = productService.save(product);
        return new ResponseEntity<>(new Response(true, "Thêm Thành công", saved), HttpStatus.OK);
    }

    @PutMapping(path = "/updateProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> updateProduct(
            @RequestParam("productId") Long productId,
            @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", required = false, defaultValue = "0") Double discount,
            @RequestParam(value = "description", required = false, defaultValue = "") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "status", required = false, defaultValue = "1") Short status) {

        Optional<Product> optProduct = productService.findById(productId);
        if (optProduct.isEmpty()) {
            return new ResponseEntity<>(
                    new Response(false, "Không tìm thấy Product", null), HttpStatus.NOT_FOUND);
        }

        String trimmedName = productName != null ? productName.trim() : "";
        Response validationError = validateProductParams(trimmedName, unitPrice, discount, quantity);
        if (validationError != null) {
            return new ResponseEntity<>(validationError, HttpStatus.BAD_REQUEST);
        }

        Optional<Product> dup = productService.findByProductNameIgnoreCase(trimmedName);
        if (dup.isPresent() && !dup.get().getProductId().equals(productId)) {
            return new ResponseEntity<>(
                    new Response(false, "Tên sản phẩm đã tồn tại", null), HttpStatus.BAD_REQUEST);
        }

        Optional<Category> optCate = categoryService.findById(categoryId);
        if (optCate.isEmpty()) {
            return new ResponseEntity<>(
                    new Response(false, "Category không tồn tại", null), HttpStatus.BAD_REQUEST);
        }

        Product product = optProduct.get();
        product.setProductName(trimmedName);
        product.setUnitPrice(unitPrice);
        product.setDiscount(discount != null ? discount : 0);
        product.setDescription(description != null ? description.trim() : "");
        product.setQuantity(quantity);
        product.setStatus(status != null ? status : (short) 1);
        product.setCategory(optCate.get());

        if (imageFile != null && !imageFile.isEmpty()) {
            String storedName = storageService.getSorageFilename(imageFile, UUID.randomUUID().toString());
            storageService.store(imageFile, storedName);
            product.setImages(storedName);
        }

        Product saved = productService.save(product);
        return new ResponseEntity<>(new Response(true, "Cập nhật Thành công", saved), HttpStatus.OK);
    }

    @DeleteMapping(path = "/deleteProduct")
    public ResponseEntity<Response> deleteProduct(@RequestParam("productId") Long productId) {
        Optional<Product> optProduct = productService.findById(productId);
        if (optProduct.isEmpty()) {
            return new ResponseEntity<>(
                    new Response(false, "Không tìm thấy Product", null), HttpStatus.NOT_FOUND);
        }
        productService.delete(optProduct.get());
        return new ResponseEntity<>(new Response(true, "Xóa Thành công", optProduct.get()), HttpStatus.OK);
    }

    private Response validateProductParams(String trimmedName, Double unitPrice, Double discount, Integer quantity) {
        if (!StringUtils.hasText(trimmedName) || trimmedName.length() > 500) {
            return new Response(false, "Tên sản phẩm không được trống và tối đa 500 ký tự", null);
        }
        if (unitPrice == null || unitPrice < 0) {
            return new Response(false, "Giá sản phẩm phải >= 0", null);
        }
        if (discount != null && discount < 0) {
            return new Response(false, "Giảm giá phải >= 0", null);
        }
        if (quantity == null || quantity < 0) {
            return new Response(false, "Số lượng phải >= 0", null);
        }
        return null;
    }
}
