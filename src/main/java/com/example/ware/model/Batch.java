package com.example.ware.model;

import com.example.ware.dto.CreateBatchRequest;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class Batch {
    private final Long id;
    private final String productName;
    private final int quantity;
    private final Instant receivedAt;
    private final Instant expiresAt;
    private final BatchStatus status;

    private static final long DEFAULT_TTL_SECONDS = 3600;

    public Batch(Long id, CreateBatchRequest createBatchRequest) {
        this(id, createBatchRequest.productName(), createBatchRequest.quantity(),
                Instant.now(),
                Instant.now().plus(createBatchRequest.ttlSeconds() != null
                        ? createBatchRequest.ttlSeconds() : DEFAULT_TTL_SECONDS, ChronoUnit.SECONDS),
                BatchStatus.ACTIVE);
    }

    private Batch(Long id, String productName, int quantity,
                  Instant receivedAt, Instant expiresAt, BatchStatus status) {
        this.id = id;
        this.productName = productName;
        this.quantity = quantity;
        this.receivedAt = receivedAt;
        this.expiresAt = expiresAt;
        this.status = status;
    }

    public Batch afterSell(int qty) {
        int left = quantity - qty;
        return new Batch(id, productName, left, receivedAt, expiresAt,
                left == 0 ? BatchStatus.SOLD_OUT : status);
    }

    public Batch expired() {
        return new Batch(id, productName, 0, receivedAt, expiresAt, BatchStatus.EXPIRED);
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

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public BatchStatus getStatus() {
        return status;
    }
}
