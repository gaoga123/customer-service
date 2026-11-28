
package com.tpfintech.tpcuentas.dto;

import java.time.LocalDate;

public class ProductContractResponse {

    private Long id;
    private Long customerId;
    private Long productId;
    private String productName;
    private LocalDate contractDate;
    private String status;

    public ProductContractResponse() {
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public LocalDate getContractDate() {
        return contractDate;
    }

    public String getStatus() {
        return status;
    }
}
