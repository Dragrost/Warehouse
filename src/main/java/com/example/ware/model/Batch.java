package com.example.ware.model;

import com.example.ware.dto.CreateBatchRequest;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Batch {
    private final Long id;
    private final String productName;
    private int quantity;
    private final Instant receivedAt;
    private final Instant expiresAt;
    private BatchStatus status;

    public Batch(Long id, CreateBatchRequest createBatchRequest) {
        this.id = id;
        this.productName = createBatchRequest.productName();
        this.quantity = createBatchRequest.quantity();
        this.receivedAt = Instant.from(LocalDateTime.now());
        this.expiresAt = this.receivedAt.plus(1, ChronoUnit.HOURS);
        this.status = BatchStatus.ACTIVE;
    }

    public Long getId() {
        return id;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public BatchStatus getStatus() {
        return status;
    }

    public void setStatus(BatchStatus status) {
        this.status = status;
    }
}
