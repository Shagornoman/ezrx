package com.example.ezrx.repositories.primary;

import com.example.ezrx.dto.ReportDto;
import java.util.List;
import java.util.Optional;

public interface ReportRepository {
    void save(ReportDto dto);
    Optional<ReportDto> findById(String id);
    List<ReportDto> findAll();
}
