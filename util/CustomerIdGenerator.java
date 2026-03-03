package com.example.ezrx.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CustomerIdGenerator {

    private final JdbcTemplate jdbcTemplate;

    @Value("${id.customer.prefix}")
    private String prefix;

    @Value("${id.customer.digit}")
    private int digit;

    public CustomerIdGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

 
   @Transactional
    public String generateCustomerId() {
    
        String sql = "SELECT MAX(CAST(SUBSTRING(customer_id, ?) AS BIGINT)) " +
                    " FROM customer WHERE customer_id LIKE ?";

        Long maxVal = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                prefix.length() + 1, 
                prefix + "%"         
        );

        long next = (maxVal == null) ? 1 : maxVal + 1;

        return prefix + String.format("%0" + digit + "d", next);
    }
}
