package com.example.ware.scheduler;

import com.example.ware.service.WarehouseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpirationScheduler {

    private static final Logger log = LoggerFactory.getLogger(ExpirationScheduler.class);

    private final WarehouseService warehouseService;

    public ExpirationScheduler(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @Scheduled(fixedDelay = 5000)
    public void expireOutdated() {
        int expired = warehouseService.expireOutdated();
        if (expired > 0) {
            log.info("Списано по сроку годности партий: {}", expired);
        }
    }
}
