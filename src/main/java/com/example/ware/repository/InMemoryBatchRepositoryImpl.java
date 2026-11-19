package com.example.ware.repository;

import com.example.ware.dto.BatchResponse;
import com.example.ware.dto.CreateBatchRequest;
import com.example.ware.model.Batch;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryBatchRepositoryImpl implements BatchRepository {
    Map<Long, Batch> inMemory = new HashMap<>();
    AtomicLong id = new AtomicLong(1);

    @Override
    public Batch findById(Long id) {
        return inMemory.get(id);
    }

    @Override
    public BatchResponse addBatch(CreateBatchRequest batchRequest) {
        Long nextId = id.getAndIncrement();
        inMemory.put(nextId, new Batch(nextId, batchRequest));
        return
    }
}
