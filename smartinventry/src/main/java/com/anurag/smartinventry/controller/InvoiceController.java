package com.anurag.smartinventry.controller;

import com.anurag.smartinventry.entity.Sale;
import com.anurag.smartinventry.service.SaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@Controller
public class InvoiceController {

    public InvoiceController() {
        System.out.println("InvoiceController Loaded");
    }

    @Autowired
    private SaleService saleService;

    @GetMapping("/hello")
    public String hello() {
        return "redirect:/sales";
    }

    @GetMapping("/invoice/{id}")
    public void downloadInvoice(@PathVariable Long id) {
        Sale sale = saleService.getSaleById(id);
    }
}