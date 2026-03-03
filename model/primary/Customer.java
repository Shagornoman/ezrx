// src/main/java/com/example/ezrx/model/Customer.java
package com.example.ezrx.model.primary;


import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "customer")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {
    @Id
    @Column(name = "customer_id", nullable = false, unique = true)
    private String customerId;
    @Column(name = "customer_name")
    private String customerName;
    @Column(name = "business_name")
    private String businessName;
    @Column(name = "plot_no")
    private String plotNo;
    @Column(name = "street")
    private String street;
    @Column(name = "sec_block")
    private String secBlock;
    @Column(name = "area")
    private String area;
    @Column(name = "district")
    private String district;
     @Column(name = "upazilla")
    private String upazilla;
    @Column(name = "post_code")
    private String postCode;
    @Column(name = "nearest_landmark")
    private String nearestLandmark;
   @Column(name = "area_sft")
    private Double areaSft;

    @Column(name = "no_of_employee")
    private Integer noOfEmployee;
    @Column(name = "air_conditioned",columnDefinition = "false")
    private Boolean airConditioned;
    @Column(name = "refrigerator",columnDefinition = "false")
    private Boolean refrigerator;
    @Column(name = "power_back_up",columnDefinition = "false")
    private Boolean powerBackUp;
    @Column(name = "water_heater",columnDefinition = "false")
    private Boolean waterHeater;
    @Column(name = "sign_board_attachment_path")
    private String signBoardAttachmentPath;
    @Column(name = "validity_day")
    private String validityDay;
    @Column(name = "validity_month")
    private String validityMonth;
    @Column(name = "validity_year")
    private String validityYear;
 
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

}