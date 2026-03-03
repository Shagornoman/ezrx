package com.example.ezrx.repositories.primary;

import com.example.ezrx.dto.ReportDto;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryReportRepository implements ReportRepository {
    private final Map<String, ReportDto> store = new ConcurrentHashMap<>();

    @Override
    public void save(ReportDto dto) {
        store.put(dto.id(), dto);
    }

    @Override
    public Optional<ReportDto> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<ReportDto> findAll() {
        return new ArrayList<>(store.values());
    }
}
