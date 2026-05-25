package com.epam.campus;

public class Product {
    //class attributes
    private String productName;
    private double price;
    private String productId;

    @Override
    public String toString() {
        return "productName=" + productName + ", price=" + price + ", productId=" + productId;

    }

    //non-parameterized constructor
    public Product(){}
    //parameterized constructor
    public Product(String productName, double price, String productId) {
        this.productName = productName;
        this.price = price;
        this.productId = productId;
    }
    //getters and setters
    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }
}
