package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import vn.iotstar.entity.Product;

public interface IProductService {

    List<Product> findAll();

    Page<Product> findAll(Pageable pageable);

    Optional<Product> findById(Long id);

    Optional<Product> findByProductName(String name);

    Optional<Product> findByProductNameIgnoreCase(String name);

    Page<Product> findByProductNameContainingIgnoreCase(String name, Pageable pageable);

    List<Product> findAllSortedByPriceAsc();

    List<Product> findByCategoryIdSortedByPriceAsc(Long categoryId);

    boolean existsByCategoryId(Long categoryId);

    <S extends Product> S save(S entity);

    void delete(Product entity);

    void deleteById(Long id);

    long count();
}
