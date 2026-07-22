package com.anurag.smartinventry.controller;
import org.springframework.web.bind.annotation.ResponseBody;

import com.anurag.smartinventry.service.CategoryService;
import com.anurag.smartinventry.service.ProductService;
import com.anurag.smartinventry.service.SupplierService;
import com.anurag.smartinventry.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.beans.factory.annotation.Autowired;
import com.anurag.smartinventry.service.SaleService;

@Controller
public class HomeController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final SupplierService supplierService;
    private final UserService userService;

    public HomeController(ProductService productService,
                          CategoryService categoryService,
                          SupplierService supplierService,
                          UserService userService) {

        this.productService = productService;
        this.categoryService = categoryService;
        this.supplierService = supplierService;
        this.userService = userService;
    }

  
    @ResponseBody
    public String test() {
        return "OK";
    }
    @Autowired
    private SaleService saleService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        model.addAttribute("inventoryValue",
                productService.getTotalInventoryValue());
        model.addAttribute("recentProducts",
                productService.getRecentProducts());
        System.out.println(productService.getRecentProducts());

        model.addAttribute("totalProducts",
                productService.getAllProducts().size());

        model.addAttribute("totalCategories",
                categoryService.getAllCategories().size());

        model.addAttribute("totalSuppliers",
                supplierService.getAllSuppliers().size());

        model.addAttribute("totalUsers",
                userService.getAllUsers().size());
        model.addAttribute("lowStock",
                productService.getLowStockCount());
        model.addAttribute("categoryData",
                productService.getCategoryWiseProducts());
        model.addAttribute("totalRevenue",
                saleService.getTotalRevenue());

        model.addAttribute("totalSales",
                saleService.getTotalSales());

        model.addAttribute("todaySales",
                saleService.getTodaySales());

        model.addAttribute("topProduct",
                saleService.getTopSellingProduct());

        return "dashboard";
    }
}