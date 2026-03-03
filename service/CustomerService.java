package com.example.ezrx.service;

import com.example.ezrx.cache.CustomersCacheService;
import com.example.ezrx.model.primary.Customer;
import com.example.ezrx.repositories.primary.CustomerRepository;
import com.example.ezrx.util.CustomerIdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Optional;
import java.util.zip.GZIPOutputStream;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository repository;
    private final CustomerIdGenerator customerIdGenerator;
    private final com.example.ezrx.messaging.CustomerProducer customerProducer;
    private final CustomersCacheService customersCacheService;

    public CustomerService(CustomerRepository repository,
                           CustomerIdGenerator customerIdGenerator,
                           com.example.ezrx.messaging.CustomerProducer customerProducer,
                           CustomersCacheService customersCacheService) {
        this.repository = repository;
        this.customerIdGenerator = customerIdGenerator;
        this.customerProducer = customerProducer;
        this.customersCacheService = customersCacheService;
    }

    @org.springframework.transaction.annotation.Transactional
    public Customer saveOrUpdate(Customer customer) {

        if (customer.getCustomerId() == null || customer.getCustomerId().trim().isEmpty() || customer.getCustomerId().isBlank() || customer.getCustomerId().equals("")     ) {

            String newId = customerIdGenerator.generateCustomerId();
            customer.setCustomerId(newId);
            customer.setCreatedAt(java.time.LocalDateTime.now());

            Customer saved = repository.save(customer);
            log.info("Customer created: {}", saved.getCustomerId());
            customerProducer.publishCustomerEvent(saved, "CREATE");
            return saved;
        }

        return repository.findById(customer.getCustomerId())
                .map(existing -> {
                    copyNonNullFields(customer, existing);
                    existing.setUpdatedAt(java.time.LocalDateTime.now());
                    Customer saved = repository.save(existing);
                    log.info("Customer updated: {}", saved.getCustomerId());
                    customerProducer.publishCustomerEvent(saved, "UPDATE");
                    return saved;
                })
                .orElseGet(() -> {
                    log.warn("Customer ID {} provided but not found. Performing UPSERT.", customer.getCustomerId());
                    customer.setCreatedAt(java.time.LocalDateTime.now());
                    Customer saved = repository.save(customer);
                    log.info("Customer created with provided ID: {}", saved.getCustomerId());
                    return saved;
                });
    }

    public List<Customer> getAllCustomers() {
        return repository.findAll();
    }

    /**
     * Write all customers to a gzipped JSON file for download/sync.
     */
    public File generateCustomersFile() {
        String basePath = "syncjson/customers/";
        File dir = new File(basePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File file = new File(basePath + "customers.json.gz");
        try {
            List<Customer> customers = repository.findAll();
            try (FileOutputStream fos = new FileOutputStream(file);
                 GZIPOutputStream gos = new GZIPOutputStream(fos) {
                     {
                         def.setLevel(java.util.zip.Deflater.BEST_COMPRESSION);
                     }
                 }) {
                ObjectMapper mapper = new ObjectMapper();
                mapper.writeValue(gos, customers);
            }
            // update cache
            try {
                byte[] data = java.nio.file.Files.readAllBytes(file.toPath());
                customersCacheService.put(data);
            } catch (java.io.IOException io) {
                io.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return file;
    }

    public Optional<Customer> getCustomerById(String id) {
        return repository.findById(id);
    }

    /**
     * Return gzipped bytes from cache (generate if necessary).
     */
    public byte[] getCachedCustomersFileBytes() {
        byte[] cached = customersCacheService.get();
        if (cached != null) {
            return cached;
        }
        File f = generateCustomersFile();
        if (f != null && f.exists()) {
            try {
                cached = java.nio.file.Files.readAllBytes(f.toPath());
            } catch (java.io.IOException e) {
                e.printStackTrace();
            }
        }
        return cached;
    }

    public boolean deleteCustomer(String id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            log.info("Deleted Customer: {}", id);
            return true;
        }
        return false;
    }

    private void copyNonNullFields(Object source, Object target) {

        for (Field field : source.getClass().getDeclaredFields()) {
            field.setAccessible(true);

            if ("customerId".equals(field.getName())) {
                continue;
            }

            try {
                Object value = field.get(source);
                if (value != null) {
                    field.set(target, value);
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
