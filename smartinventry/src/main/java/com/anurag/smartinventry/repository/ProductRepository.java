package com.anurag.smartinventry.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.anurag.smartinventry.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByNameContainingIgnoreCase(String name);


    long countByQuantityLessThanEqual(Integer quantity);
    List<Product> findTop5ByOrderByIdDesc();
    List<Product> findByCategoryId(Long categoryId);
    Page<Product> findAll(Pageable pageable);
    long countByQuantity(Integer quantity);

}