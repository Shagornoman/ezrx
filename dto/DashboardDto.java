package com.example.ezrx.dto;

public class DashboardDto {
    private MtdStatsDto mtdStats;
    private TodayStatsDto todayStats;
    private YesterdayStatsDto yesterdayStats;

    public MtdStatsDto getMtdStats() {
        return mtdStats;
    }

    public void setMtdStats(MtdStatsDto mtdStats) {
        this.mtdStats = mtdStats;
    }

    public TodayStatsDto getTodayStats() {
        return todayStats;
    }

    public void setTodayStats(TodayStatsDto todayStats) {
        this.todayStats = todayStats;
    }

    public YesterdayStatsDto getYesterdayStats() {
        return yesterdayStats;
    }

    public void setYesterdayStats(YesterdayStatsDto yesterdayStats) {
        this.yesterdayStats = yesterdayStats;
    }
}