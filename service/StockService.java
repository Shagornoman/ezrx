package com.example.ezrx.service;

import com.example.ezrx.model.erp.Stock;
import com.example.ezrx.repositories.erp.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;

    public List<Stock> getAllStock() {
        return stockRepository.findAll();
    }
}
