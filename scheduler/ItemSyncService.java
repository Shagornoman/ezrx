package com.example.ezrx.scheduler;

import com.example.ezrx.model.erp.Product;
import com.example.ezrx.model.erp.ProductId;
import com.example.ezrx.repositories.erp.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

@Service
public class ItemSyncService {
    private static final Logger logger = LoggerFactory.getLogger(ItemSyncService.class);

    @Autowired
    private ProductRepository productRepository;

    // keep a simple in-memory cache of the last seen product state
    private final Map<ProductId, Product> cache = new ConcurrentHashMap<>();

    // populate the cache when the service is created so that the first incremental run doesn't
    // blindly treat everything as new.
    @PostConstruct
    public void initCache() {
        try {
            List<Product> all = productRepository.findAll();
            for (Product p : all) {
                cache.put(new ProductId(p.getZid(), p.getXitem()), p);
            }
            logger.info("Item cache initialized with {} products", all.size());
        } catch (Exception e) {
            logger.warn("Failed to initialize item cache: {}", e.getMessage());
        }
    }

    private final String basePath = "syncjson/itemslist/";
    private final Path baseDir = Paths.get("syncjson");

    /**
     * Runs every ten minutes, compares the database snapshot with the in-memory cache and
     * writes only new/changed products to the daily JSON.GZ file.
     */
    @Scheduled(cron = "0 0/10 * * * ?")
    @Async("syncInternalExecutor")
    public void incrementalItemSync() {
        logger.info("========== ITEM INCREMENTAL SYNC START ==========");
        try {
            List<Product> all = productRepository.findAll();
            int written = 0;

            for (Product p : all) {
                ProductId id = new ProductId(p.getZid(), p.getXitem());
                Product existing = cache.get(id);
                if (existing == null || !p.equals(existing)) {
                    writeProductToJsonGzFile(p);
                    cache.put(id, p);
                    written++;
                }
            }

            logger.info("Item incremental sync completed, checked {} products, wrote {} updates/new", all.size(), written);
        } catch (Exception e) {
            logger.error("Error during incremental item sync: {}", e.getMessage(), e);
        }
        logger.info("========== ITEM INCREMENTAL SYNC END ==========");
    }

    private void writeProductToJsonGzFile(Product p) {
        try {
            LocalDate today = LocalDate.now();
            String ts = LocalDateTime.now().toString();

            String folderPath = basePath + today + "/";
            File folder = new File(folderPath);
            if (!folder.exists()) {
                folder.mkdirs();
                logger.debug("Created folder: {}", folderPath);
            }

            String fileName = "items_" + today + ".json.gz";
            File jsonGzFile = new File(folderPath + fileName);

            Map<String, Object> jsonData = new HashMap<>();
            if (jsonGzFile.exists()) {
                try (GZIPInputStream gis = new GZIPInputStream(new FileInputStream(jsonGzFile));
                     InputStreamReader isr = new InputStreamReader(gis);
                     BufferedReader br = new BufferedReader(isr)) {

                    StringBuilder content = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        content.append(line);
                    }
                    if (content.length() > 0) {
                        jsonData = new com.fasterxml.jackson.databind.ObjectMapper().readValue(content.toString(), Map.class);
                    }
                    logger.debug("Read existing item JSON from file: {}", jsonGzFile.getAbsolutePath());
                }
            }

            Map<String, Object> entry = new HashMap<>();
            entry.put("zid", p.getZid());
            entry.put("xitem", p.getXitem());
            entry.put("xdesc", p.getXdesc());
            entry.put("xstdcost", p.getXstdcost() != null ? p.getXstdcost().toString() : null);
            entry.put("xstdprice", p.getXstdprice());

            jsonData.put(ts, entry);

            try (FileOutputStream fos = new FileOutputStream(jsonGzFile);
                 GZIPOutputStream gos = new GZIPOutputStream(fos);
                 OutputStreamWriter osw = new OutputStreamWriter(gos);
                 BufferedWriter bw = new BufferedWriter(osw)) {
                String jsonContent = new com.fasterxml.jackson.databind.ObjectMapper()
                        .writerWithDefaultPrettyPrinter()
                        .writeValueAsString(jsonData);
                bw.write(jsonContent);
                bw.flush();
                logger.debug("Appended item to JSON.GZ file: {}", jsonGzFile.getAbsolutePath());
            }

        } catch (IOException e) {
            logger.error("Error writing item to JSON.GZ file (item {}): {}", p.getXitem(), e.getMessage(), e);
        }
    }

    /**
     * Daily rebuild that deletes any existing item files and writes a fresh snapshot.
     * Also refreshes the in-memory cache so the incremental job starts with the new baseline.
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Async("syncInternalExecutor")
    public void rebuildItemFile() {
        logger.info("========== ITEM DAILY SYNC START ==========");
        try {
            if (Files.exists(baseDir)) {
                Files.walk(baseDir)
                        .filter(p -> p.toString().contains("items_") && p.toString().endsWith(".json.gz"))
                        .forEach(p -> {
                            try {
                                Files.delete(p);
                                logger.debug("Deleted old item file: {}", p);
                            } catch (Exception e) {
                                logger.warn("Failed deleting {}: {}", p, e.getMessage());
                            }
                        });
            } else {
                Files.createDirectories(baseDir);
            }

            List<Product> all = productRepository.findAll();
            Map<String, Object> out = new HashMap<>();
            for (Product p : all) {
                Map<String, Object> node = new HashMap<>();
                node.put("zid", p.getZid());
                node.put("xitem", p.getXitem());
                node.put("xdesc", p.getXdesc());
                node.put("xstdcost", p.getXstdcost() != null ? p.getXstdcost().toString() : null);
                node.put("xstdprice", p.getXstdprice());
                out.put(p.getZid() + "_" + p.getXitem(), node);
            }

            LocalDate today = LocalDate.now();
            String fileName = basePath + "" + today + "/items_" + today + ".json.gz";
            File file = new File(fileName);
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            try (FileOutputStream fos = new FileOutputStream(file);
                 GZIPOutputStream gos = new GZIPOutputStream(fos);
                 OutputStreamWriter osw = new OutputStreamWriter(gos);
                 BufferedWriter bw = new BufferedWriter(osw)) {
                String json = new com.fasterxml.jackson.databind.ObjectMapper()
                        .writerWithDefaultPrettyPrinter()
                        .writeValueAsString(out);
                bw.write(json);
                bw.flush();
            }

            // refresh cache
            cache.clear();
            for (Product p : all) {
                cache.put(new ProductId(p.getZid(), p.getXitem()), p);
            }

            logger.info(" Item file rebuilt ({}) with {} products", fileName, all.size());
        } catch (Exception e) {
            logger.error(" Error rebuilding item file: {}", e.getMessage(), e);
        }
        logger.info("========== ITEM DAILY SYNC END ==========");
    }
}
