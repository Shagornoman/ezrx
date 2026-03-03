package com.example.ezrx.controllers;

import com.example.ezrx.model.primary.Customer;
import com.example.ezrx.service.CustomerService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.core.io.InputStreamResource;

import java.io.File;
import java.io.FileInputStream;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/customers")
public class CustomerRestController {

    private final CustomerService service;
    public CustomerRestController(CustomerService service) {
        this.service = service;
    }
    @PostMapping("/save")
    public Customer saveCustomer(@RequestBody Customer customer) {
        return service.saveOrUpdate(customer);
    }
    @GetMapping("/all")
    public List<Customer> getAllCustomers() {
        return service.getAllCustomers();
    }
    @GetMapping("/{id}")
    public Optional<Customer> getCustomer(@PathVariable String id) {
        return service.getCustomerById(id);
    }
    @PutMapping("/update/{id}")
    public Customer updateCustomer(@PathVariable String id, @RequestBody Customer customer) {
        customer.setCustomerId(id);
        return service.saveOrUpdate(customer);
    }
    @DeleteMapping("/delete/{id}")
    public boolean deleteCustomer(@PathVariable String id) {
        return service.deleteCustomer(id);
    }

    @GetMapping("/download")
    public ResponseEntity<InputStreamResource> downloadCustomers() {
        File file = service.generateCustomersFile();
        if (file == null || !file.exists()) {
            return ResponseEntity.notFound().build();
        }
        try {
            InputStreamResource resource = new InputStreamResource(new FileInputStream(file));
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getName())
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(file.length())
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
