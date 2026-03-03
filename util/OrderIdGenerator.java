package com.example.ezrx.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderIdGenerator {

    private final JdbcTemplate jdbcTemplate;

    @Value("${id.order.prefix}")
    private String prefix;

    @Value("${id.order.digit}")
    private int digit;

    public OrderIdGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @Transactional
    public String generateOrderId() {
        int totalLength = prefix.length() + digit;

        String sql = """
            SELECT MAX(order_id)
            FROM orders
            WHERE order_id LIKE ?
              AND LENGTH(order_id) = ?
        """;

        String maxId = jdbcTemplate.queryForObject(
                sql,
                String.class,  
                prefix + "%",   
                totalLength    
        );

        if (maxId == null) {
           
            return prefix + String.format("%0" + digit + "d", 1);
        }

       
        long next = Long.parseLong(maxId.substring(prefix.length())) + 1;

      
        return prefix + String.format("%0" + digit + "d", next);
    }
}
