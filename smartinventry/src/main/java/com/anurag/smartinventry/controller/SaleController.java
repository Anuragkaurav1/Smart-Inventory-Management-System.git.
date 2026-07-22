package com.anurag.smartinventry.controller;

import com.anurag.smartinventry.service.ProductService;
import com.anurag.smartinventry.service.SaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.anurag.smartinventry.entity.Product;
import com.anurag.smartinventry.entity.Sale;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import com.itextpdf.text.pdf.PdfPTable;


@Controller
public class SaleController {

    @Autowired
    private SaleService saleService;

    @Autowired
    private ProductService productService;
    

    @GetMapping("/sales")
    public String sales(
            @RequestParam(required = false) String success,
            Model model) {

        model.addAttribute("sales", saleService.getAllSales());
        model.addAttribute("products", productService.getAllProducts());

        if(success != null){
            model.addAttribute("message","Sale Completed Successfully!");
        }

        return "sales";
    }
    @GetMapping("/sales/sell/{id}")
    public String sellPage(@PathVariable Long id,
                           @RequestParam(required = false) String error,
                           Model model) {

        Product product = productService.getProductById(id);

        model.addAttribute("product", product);

        if(error != null){
            model.addAttribute("error",
                    "Not enough stock available!");
        }

        return "sell-product";
    }
    @PostMapping("/sales/complete")
    public String completeSale(@RequestParam Long productId,
                               @RequestParam Integer quantity) {

        Product product = productService.getProductById(productId);

        if (product == null) {
            return "redirect:/products";
        }

        if (quantity <= 0) {
            return "redirect:/sales/sell/" + productId;
        }

        if (product.getQuantity() < quantity) {
            return "redirect:/sales/sell/" + productId + "?error";
        }

        Sale sale = new Sale();

        sale.setInvoiceNumber("INV-" + System.currentTimeMillis());

        sale.setQuantity(quantity);
        sale.setTotalPrice(product.getPrice() * quantity);
        sale.setProduct(product);

        sale.setProduct(product);
        sale.setQuantity(quantity);
        sale.setTotalPrice(product.getPrice() * quantity);

        saleService.saveSale(sale);

        product.setQuantity(product.getQuantity() - quantity);

        productService.saveProduct(product);

        return "redirect:/sales?success";
    }
    @GetMapping("/sales/invoice/{id}")
    public void downloadInvoice(@PathVariable Long id,
                                HttpServletResponse response) throws IOException {

        Sale sale = saleService.getSaleById(id);

        if (sale == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Invoice Not Found");
            return;
        }

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=Invoice_" + sale.getInvoiceNumber() + ".pdf");

        try {
            Document document = new Document();

            PdfWriter.getInstance(document, response.getOutputStream());

            document.open();

            Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22);
            Font heading = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font normal = FontFactory.getFont(FontFactory.HELVETICA, 12);

            Paragraph p1 = new Paragraph("SMART INVENTORY MANAGEMENT SYSTEM", title);
            p1.setAlignment(Paragraph.ALIGN_CENTER);
            document.add(p1);

            Paragraph p2 = new Paragraph("SALES INVOICE", heading);
            p2.setAlignment(Paragraph.ALIGN_CENTER);
            document.add(p2);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Invoice Number : " + sale.getInvoiceNumber(), normal));
            document.add(new Paragraph("Invoice Date   : " + sale.getSaleDate(), normal));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);

            table.addCell("Product");
            table.addCell("Quantity");
            table.addCell("Price");
            table.addCell("Total");

            table.addCell(sale.getProduct().getName());
            table.addCell(String.valueOf(sale.getQuantity()));
            table.addCell("Rs. " + sale.getProduct().getPrice());
            table.addCell("Rs. " + sale.getTotalPrice());

            document.add(table);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Grand Total : Rs. " + sale.getTotalPrice(), heading));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Thank you for your purchase!", normal));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Authorized Signature"));
            document.add(new Paragraph("________________________"));

            document.close();
        } catch (Exception e) {
            throw new IOException(e);
        }
    }
}