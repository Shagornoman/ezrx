package com.example.ezrx.service.sales;

import com.example.ezrx.dto.MtdStatsDto;
import com.example.ezrx.dto.TodayStatsDto;
import com.example.ezrx.dto.YesterdayStatsDto;
import com.example.ezrx.repositories.sales.SalesReportingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;

@Service
@Transactional(readOnly = true)
public class SalesReportingService {

    private final SalesReportingRepository repository;
    public SalesReportingService(SalesReportingRepository repository) {
        this.repository = repository;
    }

    public CompletableFuture<MtdStatsDto> getMtdStats(int year, int month) {
        return repository.getMtdStatsAsync(year, month, "psb_user");
    }

    public CompletableFuture<TodayStatsDto> getTodayStats() {
        return repository.getTodayStatsAsync();
    }

    public CompletableFuture<YesterdayStatsDto> getYesterdayStats() {
        return repository.getYesterdayStatsAsync();
    }
}
