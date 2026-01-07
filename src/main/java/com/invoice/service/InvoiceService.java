package com.invoice.service;

import com.invoice.model.Invoice;
import com.invoice.model.Item;
import com.invoice.repository.InvoiceRepository;
import org.springframework.stereotype.Service;

@Service
public class InvoiceService {

    private final InvoiceRepository repository;

    public InvoiceService(InvoiceRepository repository) {
        this.repository = repository;
    }

    public Invoice createInvoice(Invoice invoice) {
        calculateTotals(invoice);
        return repository.save(invoice);
    }

    public Invoice getInvoice(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
    }

    public void deleteInvoice(String id) {
        repository.deleteById(id);
    }

    private void calculateTotals(Invoice invoice) {
        double subTotal = 0;
        double taxTotal = 0;

        for (Item item : invoice.getItems()) {
            double itemTotal = item.getRate() * item.getQuantity();
            double tax = itemTotal * item.getTax() / 100;

            subTotal += itemTotal;
            taxTotal += tax;
        }

        invoice.setSubTotal(subTotal);
        invoice.setTotalTax(taxTotal);
        invoice.setGrandTotal(subTotal + taxTotal);
    }
}
