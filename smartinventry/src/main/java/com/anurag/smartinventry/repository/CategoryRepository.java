package com.anurag.smartinventry.repository;

import com.anurag.smartinventry.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category,Long> {

}