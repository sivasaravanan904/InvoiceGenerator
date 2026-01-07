package com.invoice.controller;

import com.invoice.model.Invoice;
import com.invoice.service.InvoiceService;
import com.invoice.util.PdfGenerator;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService service;

    public InvoiceController(InvoiceService service) {
        this.service = service;
    }

    @PostMapping
    public Invoice create(@RequestBody Invoice invoice) {
        return service.createInvoice(invoice);
    }

    @GetMapping("/{id}")
    public Invoice get(@PathVariable String id) {
        return service.getInvoice(id);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable String id) {
        service.deleteInvoice(id);
        return "Invoice deleted successfully";
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable String id) {
        Invoice invoice = service.getInvoice(id);
        ByteArrayInputStream pdf = PdfGenerator.generateInvoicePdf(invoice);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf.readAllBytes());
    }
}
