package com.example.ware.repository;

import com.example.ware.dto.CreateBatchRequest;
import com.example.ware.model.Batch;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiFunction;

@Repository
public class InMemoryBatchRepositoryImpl implements BatchRepository {

    private final ConcurrentHashMap<Long, Batch> inMemory = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    @Override
    public Batch addBatch(CreateBatchRequest batchRequest) {
        Long nextId = idSequence.getAndIncrement();
        Batch batch = new Batch(nextId, batchRequest);
        inMemory.put(nextId, batch);
        return batch;
    }

    @Override
    public Batch findById(Long id) {
        return inMemory.get(id);
    }

    @Override
    public List<Batch> findAll() {
        return List.copyOf(inMemory.values());
    }

    @Override
    public Batch computeIfPresent(Long id, BiFunction<Long, Batch, Batch> remappingFunction) {
        return inMemory.computeIfPresent(id, remappingFunction);
    }
}
