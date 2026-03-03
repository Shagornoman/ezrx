package com.example.ezrx.controllers;

import com.example.ezrx.dto.ProductDto;
import com.example.ezrx.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/products/grouped")
    public List<ProductDto> getGroupedProducts() {
        return productService.getGroupedProducts();
    }

    @GetMapping("/products/download")
    public ResponseEntity<org.springframework.core.io.ByteArrayResource> downloadProducts() {
        byte[] data = productService.getCachedProductFileBytes();
        if (data == null || data.length == 0) {
            return ResponseEntity.notFound().build();
        }
        org.springframework.core.io.ByteArrayResource resource = new org.springframework.core.io.ByteArrayResource(data);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=products.json.gz")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(data.length)
                .body(resource);
    }
}