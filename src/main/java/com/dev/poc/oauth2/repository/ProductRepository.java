package com.dev.poc.oauth2.repository;

import com.dev.poc.oauth2.model.Product;
import org.springframework.stereotype.Repository;

import java.util.List;

//TODO: replace with actual jpa repository
@Repository
public class ProductRepository {

    private static final List<Product> PRODUCTS = List.of(
            Product.builder().id(1).name("Rock").price(30.0).build(),
            Product.builder().id(2).name("Paper").price(20.0).build(),
            Product.builder().id(3).name("Scissor").price(10.0).build()
    );

    public List<Product> getProducts(){
        return PRODUCTS;
    }

    public Product addProduct(Product product) {
        int maxId = PRODUCTS.stream().mapToInt(Product::getId).max().getAsInt();
        product.setId(maxId + 1);
        return product;
    }
}
