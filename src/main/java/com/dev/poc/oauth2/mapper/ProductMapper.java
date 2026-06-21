package com.dev.poc.oauth2.mapper;

import com.dev.poc.oauth2.dto.ProductDto;
import com.dev.poc.oauth2.model.Product;
import org.springframework.stereotype.Component;

//TODO: Use MapStruct
@Component
public class ProductMapper {

    public ProductDto toProductDto(Product product) {
        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .price(product.getPrice())
                .build();
    }

    public Product toProduct(ProductDto productDto) {
        return Product.builder()
                .id(productDto.getId())
                .name(productDto.getName())
                .price(productDto.getPrice())
                .build();
    }
}
