package com.epam.campus;

public class ProductService {
    private Product product;
    public ProductService(Product product) {
        this.product = product;
    }
    public void displayProduct() {
        System.out.println(product.toString());
    }
}
