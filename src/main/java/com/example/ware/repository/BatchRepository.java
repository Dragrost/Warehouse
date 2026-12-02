package com.example.ware.repository;

import com.example.ware.dto.CreateBatchRequest;
import com.example.ware.model.Batch;

import java.util.List;
import java.util.function.BiFunction;

public interface BatchRepository {
    Batch addBatch(CreateBatchRequest batchRequest);
    Batch findById(Long id);
    List<Batch> findAll();
    Batch computeIfPresent(Long id, BiFunction<Long, Batch, Batch> remappingFunction);
}
