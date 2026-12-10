package vn.iotstar;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import vn.iotstar.config.StorageProperties;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;
import vn.iotstar.service.IStorageService;

@SpringBootApplication
@EnableConfigurationProperties(StorageProperties.class)
public class ProductCategoryAjaxGraphqlApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductCategoryAjaxGraphqlApplication.class, args);
    }

    @Bean
    CommandLineRunner init(
            IStorageService storageService,
            ICategoryService categoryService,
            IProductService productService) {
        return args -> {
            storageService.init();

            if (categoryService.count() == 0 && productService.count() == 0) {
                Category phone = new Category();
                phone.setCategoryName("Điện thoại");
                phone = categoryService.save(phone);

                Category laptop = new Category();
                laptop.setCategoryName("Laptop");
                laptop = categoryService.save(laptop);

                Category accessory = new Category();
                accessory.setCategoryName("Phụ kiện");
                accessory = categoryService.save(accessory);

                Timestamp now = new Timestamp(System.currentTimeMillis());

                Product p1 = new Product(null, "Chuột không dây Logitech", 25, 350000, null,
                        "Chuột văn phòng nhỏ gọn", 0, now, (short) 1, accessory);
                Product p2 = new Product(null, "Bàn phím cơ Keychron", 15, 1850000, null,
                        "Bàn phím cơ kết nối Bluetooth", 5, now, (short) 1, accessory);
                Product p3 = new Product(null, "Samsung Galaxy A55", 12, 9990000, null,
                        "Điện thoại tầm trung màn hình AMOLED", 0, now, (short) 1, phone);
                Product p4 = new Product(null, "Laptop Asus Vivobook 15", 8, 16500000, null,
                        "Laptop học tập và văn phòng", 10, now, (short) 1, laptop);
                Product p5 = new Product(null, "iPhone 15 Pro", 6, 26990000, null,
                        "Điện thoại cao cấp chip A17 Pro", 0, now, (short) 1, phone);

                for (Product p : List.of(p1, p2, p3, p4, p5)) {
                    productService.save(p);
                }
            }
        };
    }
}
