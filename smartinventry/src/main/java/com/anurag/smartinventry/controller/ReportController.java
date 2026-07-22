package com.anurag.smartinventry.controller;

import com.anurag.smartinventry.service.CategoryService;
import com.anurag.smartinventry.service.ProductService;
import com.anurag.smartinventry.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ReportController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private SupplierService supplierService;

    @GetMapping("/reports")
    public String reports(Model model){

        model.addAttribute("totalProducts",
                productService.getAllProducts().size());

        model.addAttribute("totalCategories",
                categoryService.getAllCategories().size());

        model.addAttribute("totalSuppliers",
                supplierService.getAllSuppliers().size());

        model.addAttribute("inventoryValue",
                productService.getTotalInventoryValue());

        model.addAttribute("lowStock",
                productService.getLowStockCount());
        model.addAttribute("outOfStock",
                productService.getOutOfStockCount());

        return "reports";
    }
}