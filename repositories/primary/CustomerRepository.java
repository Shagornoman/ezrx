package com.example.ezrx.repositories.primary;

import com.example.ezrx.model.primary.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {
   
}
