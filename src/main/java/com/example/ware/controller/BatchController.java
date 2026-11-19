package com.example.ware.controller;

import com.example.ware.dto.BatchResponse;
import com.example.ware.dto.CreateBatchRequest;
import com.example.ware.repository.InMemoryBatchRepositoryImpl;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BatchController {

    private InMemoryBatchRepositoryImpl repository;

    /** POST /api/items, тело: {"productName": "...", "quantity": 100} */
    @PostMapping("/batches")
    public BatchResponse addBatch(@RequestBody CreateBatchRequest request) {
        return repository.addBatch(request);
    }

    /** DELETE /api/items/1 */
    @DeleteMapping("/items/{id}")
    public void removeItem(@PathVariable long id) {
        auction.removeItem(id);
    }

    /** GET /api/items */
    @GetMapping("/items")
    public List<Item> listItems() {
        return auction.listItems();
    }

    /** GET /api/items/1/bids */
    @GetMapping("/items/{id}/bids")
    public List<Bid> listBids(@PathVariable long id) {
        return auction.listBids(id);
    }

    /** POST /api/items/1/bids, тело: {"bidder": "Иван", "amount": 1500} */
    @PostMapping("/items/{id}/bids")
    public Bid addBid(@PathVariable long id, @RequestBody NewBid request) {
        return auction.addBid(id, request.bidder(), request.amount());
    }
}
