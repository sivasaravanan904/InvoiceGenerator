package com.invoice.model;

import lombok.Data;

@Data
public class Item {
    private String name;
    private int quantity;
    private double rate;
 // percentage
    private double tax; 
}
