package com.example.ware.service;

import com.example.ware.model.Batch;
import com.example.ware.repository.InMemoryBatchRepositoryImpl;
import org.springframework.stereotype.Service;

import java.time.Instant;

import static com.example.ware.model.BatchStatus.ACTIVE;

@Service
public class WarehouseService {

    InMemoryBatchRepositoryImpl repo;

    public void sell(Long id, int qty) {
        Batch b = repo.findById(id);

        if (b.getStatus() != ACTIVE) throw new ConflictException();
        if (b.getExpiresAt().isBefore(Instant.now())) throw new ConflictException();
        if (b.getQuantity() < qty) throw new ConflictException();
        b.setQuantity(b.getQuantity() - qty);   // ← ГОНКА: check-then-act
        if (b.getQuantity() == 0) b.setStatus(SOLD_OUT);

    }
}
