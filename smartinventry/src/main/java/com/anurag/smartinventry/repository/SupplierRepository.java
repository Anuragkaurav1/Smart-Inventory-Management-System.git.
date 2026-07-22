package com.anurag.smartinventry.repository;

import com.anurag.smartinventry.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

}