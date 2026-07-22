package com.anurag.smartinventry.controller;

import com.anurag.smartinventry.service.CategoryService;
import com.anurag.smartinventry.service.SupplierService;

import com.anurag.smartinventry.entity.Product;
import com.anurag.smartinventry.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


@Controller
@RequestMapping("/products")
public class ProductController {


    @Autowired
    private ProductService productService;
    @Autowired
    private CategoryService categoryService;

    @Autowired
    private SupplierService supplierService;

    @GetMapping("/export/excel")
    public void exportToExcel(HttpServletResponse response) throws IOException {

        response.setContentType("application/octet-stream");

        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=products.xlsx";
        response.setHeader(headerKey, headerValue);

        productService.exportToExcel(response);
    }
    @GetMapping("/export/pdf")
    public void exportPdf(HttpServletResponse response) throws Exception {

        response.setContentType("application/pdf");

        response.setHeader("Content-Disposition",
                "attachment; filename=products.pdf");

        productService.exportToPdf(response);

    }

    @GetMapping
    public String viewProducts(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(required = false) String success,

            Model model) {

        var productPage = productService.getProductsByPage(page);

        model.addAttribute("productPage", productPage);
        model.addAttribute("products", productPage.getContent());

        model.addAttribute("product", new Product());

        model.addAttribute("categories",
                categoryService.getAllCategories());

        model.addAttribute("suppliers",
                supplierService.getAllSuppliers());
        model.addAttribute("success", success);
        return "products";
    }


    @GetMapping("/filter")
    public String filterProducts(@RequestParam Long categoryId, Model model) {

        model.addAttribute("products",
                productService.getProductsByCategory(categoryId));

        model.addAttribute("categories",
                categoryService.getAllCategories());

        model.addAttribute("product", new Product());

        return "products";
    }

    @PostMapping("/save")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam("imageFile") MultipartFile file)
            throws IOException {

        if (!file.isEmpty()) {

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

            Path uploadPath = Paths.get("src/main/resources/static/images");

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Files.copy(file.getInputStream(),
                    uploadPath.resolve(fileName));

            product.setImageUrl("/images/" + fileName);
        }

        productService.saveProduct(product);

        return "redirect:/products?success=Product Saved Successfully";
    }

    @GetMapping("/edit/{id}")
    public String editProduct(@PathVariable Long id, Model model) {

        Product product = productService.getProductById(id);

        model.addAttribute("product", product);
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("categories",
                categoryService.getAllCategories());

        model.addAttribute("suppliers",
                supplierService.getAllSuppliers());

        return "products";
    }

    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {

        productService.deleteProduct(id);

        return "redirect:/products?success=Product Deleted Successfully";
    }

    @GetMapping("/search")
    public String searchProduct(@RequestParam String keyword, Model model) {

        model.addAttribute("products",
                productService.searchProducts(keyword));

        model.addAttribute("product", new Product());

        model.addAttribute("categories",
                categoryService.getAllCategories());

        model.addAttribute("suppliers",
                supplierService.getAllSuppliers());

        return "products";
    }
    @GetMapping("/stock/in/{id}")
    public String stockIn(@PathVariable Long id) {

        Product product = productService.getProductById(id);

        if (product != null) {
            product.setQuantity(product.getQuantity() + 1);
            productService.saveProduct(product);
        }

        return "redirect:/products?success=Stock Increased";
    }

    @GetMapping("/stock/out/{id}")
    public String stockOut(@PathVariable Long id) {

        Product product = productService.getProductById(id);

        if (product != null && product.getQuantity() > 0) {
            product.setQuantity(product.getQuantity() - 1);
            productService.saveProduct(product);
        }

        return "redirect:/products?success=Stock Decreased";
    }
}