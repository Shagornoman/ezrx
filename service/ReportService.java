package com.example.ezrx.service;

import com.example.ezrx.dto.ReportDto;
import com.example.ezrx.messaging.ReportProducer;
import org.springframework.stereotype.Service;

@Service
public class ReportService {
    private final ReportProducer producer;

    public ReportService(ReportProducer producer) {
        this.producer = producer;
    }

    public void publish(String domain, String region, ReportDto dto) {
        String routingKey = "report." + domain;
        String payload = toCompactJson(dto);
        producer.send(routingKey, payload);
    }

    private String toCompactJson(ReportDto dto) {
        return String.format(
            "{\"id\":\"%s\",\"nm\":\"%s\",\"cty\":\"%s\",\"st\":\"%s\",\"ts\":%d}",
            dto.id(), dto.nm(), dto.cty(), dto.st(), dto.ts()
        );
    }
}
