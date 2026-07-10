package com.example.inventory.dto;

// PAIN POINT (Jakarta namespace): javax.validation.* -> jakarta.validation.*
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class OrderRequest {

    @NotBlank(message = "productCode is required")
    private String productCode;

    @Positive(message = "quantity must be positive")
    private int quantity;

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
