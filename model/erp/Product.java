package com.example.ezrx.model.erp;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "caitem")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@IdClass(ProductId.class)
public class Product {

    @Id
    @Column(name = "zid")
    private Integer zid;

    @Id
    @Column(name = "xitem")
    private String xitem;

    @Column(name = "xdesc")
    private String xdesc;

    @Column(name = "xstdcost")
    private java.math.BigDecimal xstdcost;

    @Column(name = "xstdprice")
    private java.math.BigDecimal xstdprice;
}
