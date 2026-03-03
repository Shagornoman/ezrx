package com.example.ezrx.controllers;

import com.example.ezrx.messaging.ReportProducer;
import com.example.ezrx.dto.ReportDto;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportProducer producer;

    public ReportController(ReportProducer producer) {
        this.producer = producer;
    }

    // URL: POST /api/reports/{topic}
    @PostMapping("/{topic}")
    public String publish(@PathVariable String topic, @RequestBody ReportDto dto) {

        String routingKey = "report." + topic+"."+dto.st();
        producer.send(routingKey, dto.toString()); 
        return "queued to topic: " + topic;
    }
}
