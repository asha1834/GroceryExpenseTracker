package com.grocery.model;

import java.sql.Date;

public class GroceryItem {

    private int id;
    private String name;
    private int qty;
    private double price;
    private double total;
    private String category;
    private Date expiry;

    public GroceryItem() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Date getExpiry() { return expiry; }
    public void setExpiry(Date expiry) { this.expiry = expiry; }
}
