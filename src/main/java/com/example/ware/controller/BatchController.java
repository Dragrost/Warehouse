package com.example.ware.controller;

import com.example.ware.dto.CreateBatchRequest;
import com.example.ware.model.Batch;
import com.example.ware.service.WarehouseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/batches")
public class BatchController {

    private final WarehouseService warehouseService;

    public BatchController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    /** POST /batches, тело: {"productName": "...", "quantity": 100} -> 201 + созданная партия */
    @PostMapping
    public ResponseEntity<Batch> addBatch(@RequestBody CreateBatchRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(warehouseService.createBatch(request));
    }

    /** GET /batches/{id} -> 200 + партия */
    @GetMapping("/{id}")
    public ResponseEntity<Batch> getBatch(@PathVariable long id) {
        return ResponseEntity.status(HttpStatus.OK).body(warehouseService.getBatch(id));
    }

    /** GET /batches?productName=... -> 200 + список активных партий */
    @GetMapping
    public List<Batch> listBatches(@RequestParam(required = false) String productName) {
        return warehouseService.listActiveBatches(productName);
    }

    /** POST /batches/{id}/sell?quantity=5 -> 200 (списано) или 409 */
    @PostMapping("/{id}/sell")
    public Batch sell(@PathVariable long id, @RequestParam int quantity) {
        return warehouseService.sell(id, quantity);
    }

    /** POST /batches/expire-check -> 200 + сколько списано */
    @PostMapping("/expire-check")
    public Map<String, Integer> expireCheck() {
        return Map.of("expired", warehouseService.expireOutdated());
    }
}
