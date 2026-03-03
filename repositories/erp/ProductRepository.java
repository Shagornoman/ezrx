package com.example.ezrx.repositories.erp;

import com.example.ezrx.model.erp.Product;
import com.example.ezrx.model.erp.ProductId;
import com.example.ezrx.dto.ProductDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, ProductId> {

    @Query("SELECT new com.example.ezrx.dto.ProductDto(p.xitem, p.xdesc, p.xstdcost, p.xstdprice) " +
           "FROM Product p GROUP BY p.xitem, p.xdesc, p.xstdcost, p.xstdprice")
    List<ProductDto> findGroupedItems();
}