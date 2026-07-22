package com.anurag.smartinventry.service;

import com.anurag.smartinventry.entity.Sale;
import com.anurag.smartinventry.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SaleService {

    @Autowired
    private SaleRepository saleRepository;

    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }

    public Sale saveSale(Sale sale) {
        return saleRepository.save(sale);
    }
    public Sale getSaleById(Long id){

        return saleRepository.findById(id).orElse(null);

    }
    public Double getTotalRevenue() {
        return saleRepository.getTotalRevenue();
    }

    public long getTotalSales() {
        return saleRepository.count();
    }

    public long getTodaySales() {
        return saleRepository.getTodaySales();
    }

    public String getTopSellingProduct() {
        String product = saleRepository.getTopSellingProduct();
        return product == null ? "No Sales Yet" : product;
    }
}