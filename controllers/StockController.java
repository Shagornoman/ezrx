package com.example.ezrx.controllers;

import com.example.ezrx.model.erp.Stock;
import com.example.ezrx.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @GetMapping("/all")
    public List<Stock> getAllStock() {
        return stockService.getAllStock();
    }
}
