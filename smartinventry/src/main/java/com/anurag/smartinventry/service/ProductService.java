package com.anurag.smartinventry.service;

import com.anurag.smartinventry.entity.Product;
import com.anurag.smartinventry.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;



@Service
public class ProductService {
    public long getOutOfStockCount() {
        return productRepository.countByQuantity(0);
    }

    public void exportToPdf(HttpServletResponse response) throws Exception {

        Document document = new Document(PageSize.A4);

        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD);

        font.setSize(18);

        Paragraph p = new Paragraph("Smart Inventory - Product Report", font);

        p.setAlignment(Paragraph.ALIGN_CENTER);

        document.add(p);

        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(4);

        table.addCell("ID");
        table.addCell("Product");
        table.addCell("Price");
        table.addCell("Quantity");

        List<Product> products = productRepository.findAll();

        for(Product product : products){

            table.addCell(String.valueOf(product.getId()));
            table.addCell(product.getName());
            table.addCell(String.valueOf(product.getPrice()));
            table.addCell(String.valueOf(product.getQuantity()));

        }

        document.add(table);

        document.close();
    }

    public void exportToExcel(HttpServletResponse response) throws IOException {

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Products");

        Row headerRow = sheet.createRow(0);

        headerRow.createCell(0).setCellValue("ID");
        headerRow.createCell(1).setCellValue("Product Name");
        headerRow.createCell(2).setCellValue("Price");
        headerRow.createCell(3).setCellValue("Quantity");

        List<Product> products = productRepository.findAll();

        int rowCount = 1;

        for (Product product : products) {

            Row row = sheet.createRow(rowCount++);

            row.createCell(0).setCellValue(product.getId());
            row.createCell(1).setCellValue(product.getName());
            row.createCell(2).setCellValue(product.getPrice());
            row.createCell(3).setCellValue(product.getQuantity());
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    public Page<Product> getProductsByPage(int page) {
        return productRepository.findAll(PageRequest.of(page, 5));
    }

    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }
    public List<Product> getRecentProducts() {
        return productRepository.findTop5ByOrderByIdDesc();
    }

    public double getTotalInventoryValue() {

        double total = 0;

        List<Product> products = productRepository.findAll();

        for (Product p : products) {
            total += p.getPrice() * p.getQuantity();
        }

        return total;
    }

    @Autowired
    private ProductRepository productRepository;

    // Save Product
    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    // Get All Products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get Product By ID
    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    // Delete Product
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    // Search Product By Name
    public List<Product> searchProducts(String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword);
    }
    public long getLowStockCount() {
        return productRepository.countByQuantityLessThanEqual(5);
    }
    public java.util.Map<String, Long> getCategoryWiseProducts() {

        java.util.Map<String, Long> data = new java.util.HashMap<>();

        productRepository.findAll().forEach(product -> {

            String category = "No Category";

            if (product.getCategory() != null) {
                category = product.getCategory().getCategoryName();
            }

            data.put(category,
                    data.getOrDefault(category, 0L) + 1);

        });

        return data;
    }
}