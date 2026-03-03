package com.example.ezrx.model.erp;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "imtrn")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@IdClass(StockId.class)
public class Stock {

    @Id
    @Column(name = "zid")
    private Integer zid;

    @Id
    @Column(name = "xitem")
    private String xitem;

    @Id
    @Column(name = "xwh")
    private String xwh;

    @Column(name = "xqty")
    private BigDecimal xqty;
}
