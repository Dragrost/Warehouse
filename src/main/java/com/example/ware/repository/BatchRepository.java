package com.example.ware.repository;


import com.example.ware.dto.CreateBatchRequest;
import com.example.ware.model.Batch;

public interface BatchRepository {
    Batch findById(Long id);
    void addBatch(CreateBatchRequest batchRequest);
}
