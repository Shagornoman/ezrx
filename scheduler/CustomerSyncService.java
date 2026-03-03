package com.example.ezrx.scheduler;

import com.example.ezrx.model.primary.Customer;
import com.example.ezrx.repositories.primary.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

@Service
public class CustomerSyncService {
    private static final Logger logger = LoggerFactory.getLogger(CustomerSyncService.class);

    @Autowired
    private CustomerRepository customerRepository;

    private final String filePath = "syncjson/customers.json.gz";
    private final Path baseDir = Paths.get("syncjson");

    @Scheduled(cron = "0 0 2 * * ?")
    @Async("syncInternalExecutor")
    public void rebuildCustomerFile() {
        logger.info("========== CUSTOMER SYNC START ==========");
        try {
            // cleanup
            if (Files.exists(baseDir)) {
                Files.walk(baseDir)
                        .filter(p -> p.toString().endsWith("customers.json.gz"))
                        .forEach(p -> {
                            try {
                                Files.delete(p);
                                logger.debug("Deleted old customer file: {}", p);
                            } catch (Exception e) {
                                logger.warn("Failed deleting {}: {}", p, e.getMessage());
                            }
                        });
            } else {
                Files.createDirectories(baseDir);
            }

            List<Customer> all = customerRepository.findAll();
            Map<String,Object> out = new HashMap<>();
            for (Customer c : all) {
                Map<String,Object> node = new HashMap<>();
                node.put("customerId", c.getCustomerId());
                node.put("customerName", c.getCustomerName());
                node.put("businessName", c.getBusinessName());
                // contactPerson/mobile/address fields removed from Customer entity
                node.put("createdAt", c.getCreatedAt());
                node.put("updatedAt", c.getUpdatedAt());
                out.put(c.getCustomerId(), node);
            }

            File file = new File(filePath);
            try (FileOutputStream fos = new FileOutputStream(file);
                 GZIPOutputStream gos = new GZIPOutputStream(fos);
                 OutputStreamWriter osw = new OutputStreamWriter(gos);
                 BufferedWriter bw = new BufferedWriter(osw)) {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(out);
                bw.write(json);
                bw.flush();
            }
            logger.info(" Customer file rebuilt ({}) with {} customers", filePath, all.size());
        } catch (Exception e) {
            logger.error(" Error rebuilding customer file: {}", e.getMessage(), e);
        }
        logger.info("========== CUSTOMER SYNC END ==========");
    }
}