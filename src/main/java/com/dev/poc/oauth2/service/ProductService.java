package com.dev.poc.oauth2.service;

import com.dev.poc.oauth2.dto.ProductDto;
import com.dev.poc.oauth2.mapper.ProductMapper;
import com.dev.poc.oauth2.model.Product;
import com.dev.poc.oauth2.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.dev.poc.oauth2.controller.ProductController.USER_CONTEXT;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductMapper productMapper;
    private final ProductRepository productRepository;

    public List<ProductDto> getProducts() {
        log.info("Logged in user: {}", USER_CONTEXT.get());
        return productRepository.getProducts().stream()
                .map(productMapper::toProductDto)
                .toList();
    }

    public ProductDto getProduct(int productId) {
        return productRepository.getProducts().stream()
                .filter(p -> productId == p.getId())
                .findFirst()
                .map(productMapper::toProductDto)
                .orElse(ProductDto.builder().id(-1).name("N/A").price(-0.0).build());
    }

    public Product addProduct(ProductDto productDto) {
        return productRepository.addProduct(productMapper.toProduct(productDto));
    }
}
