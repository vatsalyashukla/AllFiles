package com.epam.campus;

/**
 * Hello world!
 */
public class App {

    public static void main(String[] args) {

        System.out.println("Hello World!");
        //Demonstration
        Product product1 = new Product("car",500000,"abd12");
        Product product2 = new Product("Laptop",900000,"abc34");
        ProductService productService = new ProductService(product1);
        productService.displayProduct();
        ProductService productService2 = new ProductService(product2);
        productService2.displayProduct();
        //did not handle the negative values of prices and null values for product name and product id

    }
}
