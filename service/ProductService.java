package com.example.ezrx.service;

import com.example.ezrx.cache.ProductsCacheService;
import com.example.ezrx.dto.ProductDto;
import com.example.ezrx.repositories.erp.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.util.zip.GZIPOutputStream;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductsCacheService productsCacheService;

    public List<ProductDto> getGroupedProducts() {
        return productRepository.findGroupedItems();
    }

    /**
     * Return gzipped product bytes from cache if present, otherwise build the file and cache it.
     */
    public byte[] getCachedProductFileBytes() {
        byte[] cached = productsCacheService.get();
        if (cached != null) {
            return cached;
        }
        File f = generateProductsFile();
        if (f != null && f.exists()) {
            try {
                cached = java.nio.file.Files.readAllBytes(f.toPath());
            } catch (java.io.IOException e) {
                e.printStackTrace();
            }
        }
        return cached;
    }

    /**
     * Generate or retrieve a gzipped JSON file containing all products.
     * Stored under syncjson/products/products.json.gz.
     */
    public File generateProductsFile() {
        String basePath = "syncjson/products/";
        File dir = new File(basePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File file = new File(basePath + "products.json.gz");
        try {
            List<ProductDto> products = productRepository.findGroupedItems();
            try (FileOutputStream fos = new FileOutputStream(file);
                 GZIPOutputStream gos = new GZIPOutputStream(fos) {
                     {
                         def.setLevel(java.util.zip.Deflater.BEST_COMPRESSION);
                     }
                 }) {
                ObjectMapper mapper = new ObjectMapper();
                mapper.writeValue(gos, products);
            }
            // cache bytes for subsequent download
            try {
                byte[] data = java.nio.file.Files.readAllBytes(file.toPath());
                productsCacheService.put(data);
            } catch (java.io.IOException ioe) {
                ioe.printStackTrace();
            }
        } catch (Exception e) {
            // log error if needed
            e.printStackTrace();
            return null;
        }
        return file;
    }
}
