package com.example.ezrx.model.erp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductId implements Serializable {
    private Integer zid;
    private String xitem;
}
