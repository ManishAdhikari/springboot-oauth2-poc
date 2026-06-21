package com.dev.poc.oauth2.controller;

import com.dev.poc.oauth2.dto.ProductDto;
import com.dev.poc.oauth2.model.Product;
import com.dev.poc.oauth2.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    public static final ScopedValue<String> USER_CONTEXT = ScopedValue.newInstance();

    private final ProductService productService;

    @GetMapping("/products")
    @PreAuthorize("hasAuthority('SCOPE_https://www.googleapis.com/auth/userinfo.email')")
    public ResponseEntity<List<ProductDto>> getProducts(@AuthenticationPrincipal OAuth2User principal) throws Exception {
        Map<String, Object> attributes = Optional.ofNullable(principal).map(OAuth2User::getAttributes).orElse(Map.of());
        return ScopedValue.where(USER_CONTEXT, attributes.get("email").toString())
                .call(() -> ResponseEntity.ok(productService.getProducts()));
    }

    @GetMapping("/product/{productId}")
    @PreAuthorize("hasAuthority('SCOPE_https://www.googleapis.com/auth/userinfo.email')")
    public ResponseEntity<ProductDto> getProduct(@PathVariable("productId") int productId) {
        return ResponseEntity.ok(productService.getProduct(productId));
    }

    @PostMapping("/add/product")
    public ResponseEntity<Void> addProduct(@RequestBody ProductDto productDto){
        Product savedProduct = productService.addProduct(productDto);
        return ResponseEntity.created(URI.create(String.valueOf(savedProduct.getId()))).build();
    }
}
