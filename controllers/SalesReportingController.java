package com.example.ezrx.controllers.sales;

import com.example.ezrx.dto.MtdStatsDto;
import com.example.ezrx.dto.TodayStatsDto;
import com.example.ezrx.dto.YesterdayStatsDto;
import com.example.ezrx.dto.DashboardDto;
import com.example.ezrx.service.sales.SalesReportingService;
import org.springframework.web.bind.annotation.*;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/sales")
public class SalesReportingController {

    private final SalesReportingService service;

    public SalesReportingController(SalesReportingService service) {
        this.service = service;
    }

 
    @GetMapping("/mtd")
    public MtdStatsDto getMtdStats(@RequestParam int year, @RequestParam int month) {
        // synchronous wrapper
        return service.getMtdStats(year, month).join(); 
    }

    @GetMapping("/today")
    public TodayStatsDto getTodayStats() {
        return service.getTodayStats().join(); 
    }

    @GetMapping("/yesterday")
    public YesterdayStatsDto getYesterdayStats() {
        return service.getYesterdayStats().join(); 
    }

   
    @GetMapping("/mtd-async")
    public CompletableFuture<MtdStatsDto> getMtdStatsAsync(@RequestParam int year, @RequestParam int month) {
        return service.getMtdStats(year, month);
    }

    @GetMapping("/today-async")
    public CompletableFuture<TodayStatsDto> getTodayStatsAsync() {
        return service.getTodayStats();
    }

    @GetMapping("/yesterday-async")
    public CompletableFuture<YesterdayStatsDto> getYesterdayStatsAsync() {
        return service.getYesterdayStats();
    }

    @GetMapping("/dashboard")
    public DashboardDto getDashboard() {

        CompletableFuture<MtdStatsDto> mtdFuture = service.getMtdStats(2025, 5);
        CompletableFuture<TodayStatsDto> todayFuture = service.getTodayStats();
        CompletableFuture<YesterdayStatsDto> yesterdayFuture = service.getYesterdayStats();

        CompletableFuture.allOf(mtdFuture, todayFuture, yesterdayFuture).join();

        DashboardDto dashboard = new DashboardDto();
        dashboard.setMtdStats(mtdFuture.join());
        dashboard.setTodayStats(todayFuture.join());
        dashboard.setYesterdayStats(yesterdayFuture.join());

        return dashboard;
    }
}
