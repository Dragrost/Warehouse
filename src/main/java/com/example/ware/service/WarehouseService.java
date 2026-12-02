package com.example.ware.service;

import com.example.ware.dto.CreateBatchRequest;
import com.example.ware.exception.ConflictException;
import com.example.ware.exception.NotFoundException;
import com.example.ware.model.Batch;
import com.example.ware.repository.BatchRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.example.ware.model.BatchStatus.ACTIVE;

@Service
public class WarehouseService {

    private final BatchRepository repo;

    public WarehouseService(BatchRepository repo) {
        this.repo = repo;
    }

    public Batch createBatch(CreateBatchRequest request) {
        return repo.addBatch(request);
    }

    public Batch getBatch(long id) {
        Batch batch = repo.findById(id);
        if (batch == null) {
            throw new NotFoundException("Партия с id=" + id + " не найдена");
        }
        return batch;
    }

    public List<Batch> listActiveBatches(String productName) {
        return repo.findAll().stream()
                .filter(b -> b.getStatus() == ACTIVE)
                .filter(b -> productName == null || b.getProductName().equals(productName))
                .toList();
    }

    public Batch sell(long id, int qty) {
        Batch updated = repo.computeIfPresent(id, (k, b) -> {
            if (b.getStatus() != ACTIVE) throw new ConflictException("Партия не активна: " + b.getStatus());
            if (b.getExpiresAt().isBefore(Instant.now())) throw new ConflictException("Срок годности истёк");
            if (b.getQuantity() < qty) throw new ConflictException("Недостаточно товара: осталось " + b.getQuantity());
            return b.afterSell(qty);
        });
        if (updated == null) {
            throw new NotFoundException("Партия с id=" + id + " не найдена");
        }
        return updated;
    }

    public int expireOutdated() {
        Instant now = Instant.now();
        int expired = 0;
        for (Batch b : repo.findAll()) {
            AtomicBoolean flipped = new AtomicBoolean();
            repo.computeIfPresent(b.getId(), (k, current) -> {
                if (current.getStatus() == ACTIVE && !current.getExpiresAt().isAfter(now)) {
                    flipped.set(true);
                    return current.expired();
                }
                return current;
            });
            if (flipped.get()) {
                expired++;
            }
        }
        return expired;
    }
}
