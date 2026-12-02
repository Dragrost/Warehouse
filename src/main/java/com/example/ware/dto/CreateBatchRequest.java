package com.example.ware.dto;

public record CreateBatchRequest(String productName, int quantity, Long ttlSeconds) {

    public CreateBatchRequest(String productName, int quantity) {
        this(productName, quantity, null);
    }
}
