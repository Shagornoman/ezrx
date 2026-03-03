package com.example.ezrx.repositories.erp;

import com.example.ezrx.model.erp.Stock;
import com.example.ezrx.model.erp.StockId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockRepository extends JpaRepository<Stock, StockId> {
}
