package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import vn.iotstar.entity.Product;
import vn.iotstar.repository.ProductRepository;

@Service
public class ProductServiceImpl implements IProductService {

    @Autowired
    ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public <S extends Product> S save(S entity) {
        if (entity.getProductId() == null) {
            return productRepository.save(entity);
        } else {
            Optional<Product> opt = findById(entity.getProductId());
            if (opt.isPresent()) {
                if (!StringUtils.hasText(entity.getImages())) {
                    entity.setImages(opt.get().getImages());
                }
                if (entity.getCreateDate() == null) {
                    entity.setCreateDate(opt.get().getCreateDate());
                }
            }
            return productRepository.save(entity);
        }
    }

    @Override
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Override
    public Page<Product> findAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public Optional<Product> findByProductName(String name) {
        return productRepository.findByProductName(name);
    }

    @Override
    public Optional<Product> findByProductNameIgnoreCase(String name) {
        return productRepository.findByProductNameIgnoreCase(name);
    }

    @Override
    public Page<Product> findByProductNameContainingIgnoreCase(String name, Pageable pageable) {
        return productRepository.findByProductNameContainingIgnoreCase(name, pageable);
    }

    @Override
    public List<Product> findAllSortedByPriceAsc() {
        return productRepository.findAllByOrderByUnitPriceAscProductIdAsc();
    }

    @Override
    public List<Product> findByCategoryIdSortedByPriceAsc(Long categoryId) {
        return productRepository.findByCategoryCategoryIdOrderByUnitPriceAscProductIdAsc(categoryId);
    }

    @Override
    public boolean existsByCategoryId(Long categoryId) {
        return productRepository.existsByCategoryCategoryId(categoryId);
    }

    @Override
    public void delete(Product entity) {
        productRepository.delete(entity);
    }

    @Override
    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }

    @Override
    public long count() {
        return productRepository.count();
    }
}
