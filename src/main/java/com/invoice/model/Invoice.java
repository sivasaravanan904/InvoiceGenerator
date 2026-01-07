package com.invoice.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Document(collection = "invoices")
public class Invoice {

    @Id
    private String id;

    // Company
    private String companyName;
    private String companyAddress;

    // Customer
    private String customerName;
    private String customerEmail;

    private List<Item> items;

    private double subTotal;
    private double totalTax;
    private double grandTotal;
}
