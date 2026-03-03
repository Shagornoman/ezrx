package com.example.ezrx.repositories.sales;

import com.example.ezrx.dto.MtdStatsDto;
import com.example.ezrx.dto.TodayStatsDto;
import com.example.ezrx.dto.YesterdayStatsDto;
import com.example.ezrx.repositories.primary.OrderRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Repository
public class SalesReportingRepository {

    private final JdbcTemplate jdbc;
    private final OrderRepository orderRepository;
    private final Executor salesInternalExecutor;

    public SalesReportingRepository(
            @Qualifier("salesJdbcTemplate") JdbcTemplate jdbc,
            OrderRepository orderRepository,
            @Qualifier("salesInternalExecutor") Executor salesInternalExecutor) {
        this.jdbc = jdbc;
        this.orderRepository = orderRepository;
        this.salesInternalExecutor = salesInternalExecutor;
    }

    public double getTotalNetAmount(int year, int month, String addedByUser) {
        LocalDateTime from = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime to   = from.plusMonths(1).minusNanos(1);
        Double total = orderRepository.calculateTotalAmountMonthlyUser(addedByUser, from, to);
        return total != null ? total : 0.0;
    }

    public CompletableFuture<Double> getTotalNetAmountAsync(int year, int month, String addedByUser) {
        return CompletableFuture.supplyAsync(() -> getTotalNetAmount(year, month, addedByUser), salesInternalExecutor);
    }

    public double getTotalInvoiceAmount(int year, int month) {
        String sql = "SELECT COALESCE(SUM(xtotamt),0) FROM opodtview WHERE EXTRACT(YEAR FROM xdate)=? AND EXTRACT(MONTH FROM xdate)=?";
        return jdbc.queryForObject(sql, new Object[]{year, month}, Double.class);
    }

    public CompletableFuture<Double> getTotalInvoiceAmountAsync(int year, int month) {
        return CompletableFuture.supplyAsync(() -> getTotalInvoiceAmount(year, month), salesInternalExecutor);
    }

    public double getTotalReturnAmount(int year, int month) {
        String sql = "SELECT COALESCE(SUM(xtotamt),0) FROM opodtview WHERE EXTRACT(YEAR FROM xdate)=? AND EXTRACT(MONTH FROM xdate)=?";
        return jdbc.queryForObject(sql, new Object[]{year, month}, Double.class);
    }

    public CompletableFuture<Double> getTotalReturnAmountAsync(int year, int month) {
        return CompletableFuture.supplyAsync(() -> getTotalReturnAmount(year, month), salesInternalExecutor);
    }

    public double getTotalRudAmount() {
        String sql = "SELECT 1000000";
        return jdbc.queryForObject(sql, Double.class);
    }

    public CompletableFuture<Double> getTotalRudAmountAsync() {
        return CompletableFuture.supplyAsync(this::getTotalRudAmount, salesInternalExecutor);
    }

   
    public MtdStatsDto getMtdStats(int year, int month, String addedByUser) {
        CompletableFuture<Double> netFuture = CompletableFuture.supplyAsync(
                () -> getTotalNetAmount(year, month, addedByUser), salesInternalExecutor);
        CompletableFuture<Double> invoiceFuture = CompletableFuture.supplyAsync(
                () -> getTotalInvoiceAmount(year, month), salesInternalExecutor);
        CompletableFuture<Double> returnFuture = CompletableFuture.supplyAsync(
                () -> getTotalReturnAmount(year, month), salesInternalExecutor);
        CompletableFuture<Double> rudFuture = CompletableFuture.supplyAsync(
                this::getTotalRudAmount, salesInternalExecutor);

        double target = 7000.0;
        double achievementPct = 99.0;
        double achieveAmt = 77.0;

        CompletableFuture.allOf(netFuture, invoiceFuture, returnFuture, rudFuture).join();

        MtdStatsDto dto = new MtdStatsDto();
        dto.setTotalNetAmount(netFuture.join());
        dto.setTotalInvoiceAmount(invoiceFuture.join());
        dto.setTotalReturnAmount(returnFuture.join());
        dto.setTotalTargetAmount(target);
        dto.setTotalAchievementPercentage(achievementPct);
        dto.setTotalAchiveAmount(achieveAmt);
        dto.setTotalRudAmount(rudFuture.join());
        return dto;
    }

    public CompletableFuture<MtdStatsDto> getMtdStatsAsync(int year, int month, String addedByUser) {
        return CompletableFuture.supplyAsync(() -> getMtdStats(year, month, addedByUser), salesInternalExecutor);
    }

    private double getTotalAmountByDate(String table, String dateCondition) {
        String sql = String.format("SELECT COALESCE(SUM(xtotamt),0) FROM %s WHERE %s", table, dateCondition);
        return jdbc.queryForObject(sql, Double.class);
    }

    private double getCountByDate(String table, String dateCondition) {
        String sql = String.format("SELECT COUNT(*) FROM %s WHERE %s", table, dateCondition);
        return jdbc.queryForObject(sql, Double.class);
    }

    public double getTotalOrdersCountToday() {
        return getCountByDate("opord", "xdate = CURRENT_DATE");
    }

    public double getTotalCashOrdersCountToday() {
        return getCountByDate("opord", "xdate = CURRENT_DATE ");
    }

    public double getTotalCreditOrdersCountToday() {
        return getCountByDate("opord", "xdate = CURRENT_DATE ");
    }

    public double getTotalDraftOrdersCountToday() {
        return getCountByDate("opord", "xdate = CURRENT_DATE ");
    }

    public TodayStatsDto getTodayStats() {
        CompletableFuture<Double> totalOrdersFuture = CompletableFuture.supplyAsync(this::getTotalOrdersCountToday, salesInternalExecutor);
        CompletableFuture<Double> cashOrdersFuture  = CompletableFuture.supplyAsync(this::getTotalCashOrdersCountToday, salesInternalExecutor);
        CompletableFuture<Double> creditOrdersFuture = CompletableFuture.supplyAsync(this::getTotalCreditOrdersCountToday, salesInternalExecutor);
        CompletableFuture<Double> draftOrdersFuture  = CompletableFuture.supplyAsync(this::getTotalDraftOrdersCountToday, salesInternalExecutor);

        CompletableFuture.allOf(totalOrdersFuture, cashOrdersFuture, creditOrdersFuture, draftOrdersFuture).join();

        TodayStatsDto dto = new TodayStatsDto();
        dto.setTotalOrdersCount(totalOrdersFuture.join());
        dto.setTotalCashOrdersCount(cashOrdersFuture.join());
        dto.setTotalCreditOrdersCount(creditOrdersFuture.join());
        dto.setTotalDraftOrdersCount(draftOrdersFuture.join());
        return dto;
    }

    public CompletableFuture<TodayStatsDto> getTodayStatsAsync() {
        return CompletableFuture.supplyAsync(this::getTodayStats, salesInternalExecutor);
    }

    
    public double getTotalNetAmountYesterday() {
        return getTotalAmountByDate("opodtview", "xdate = CURRENT_DATE - INTERVAL '1 day'");
    }

    public double getTotalInvoiceAmountYesterday() {
        return getTotalAmountByDate("opodtview", "xdate = CURRENT_DATE - INTERVAL '1 day'");
    }

    public double getTotalReturnAmountYesterday() {
        return getTotalAmountByDate("opodtview", "xdate = CURRENT_DATE - INTERVAL '1 day'");
    }

    public YesterdayStatsDto getYesterdayStats() {
        CompletableFuture<Double> netFuture = CompletableFuture.supplyAsync(this::getTotalNetAmountYesterday, salesInternalExecutor);
        CompletableFuture<Double> invoiceFuture = CompletableFuture.supplyAsync(this::getTotalInvoiceAmountYesterday, salesInternalExecutor);
        CompletableFuture<Double> returnFuture = CompletableFuture.supplyAsync(this::getTotalReturnAmountYesterday, salesInternalExecutor);

        CompletableFuture.allOf(netFuture, invoiceFuture, returnFuture).join();

        YesterdayStatsDto dto = new YesterdayStatsDto();
        dto.setTotalNetAmount(netFuture.join());
        dto.setTotalInvoiceAmount(invoiceFuture.join());
        dto.setTotalReturnAmount(returnFuture.join());
        return dto;
    }

    public CompletableFuture<YesterdayStatsDto> getYesterdayStatsAsync() {
        return CompletableFuture.supplyAsync(this::getYesterdayStats, salesInternalExecutor);
    }

}
