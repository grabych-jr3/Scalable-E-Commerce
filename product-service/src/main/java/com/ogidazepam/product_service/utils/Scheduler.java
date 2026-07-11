package com.ogidazepam.product_service.utils;

import com.ogidazepam.product_service.models.entities.InventoryReservation;
import com.ogidazepam.product_service.models.entities.Product;
import com.ogidazepam.product_service.models.enums.ReservationStatus;
import com.ogidazepam.product_service.repositories.InventoryReservationRepository;
import com.ogidazepam.product_service.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;


@Slf4j
@Component
@RequiredArgsConstructor
public class Scheduler {

    private final ProductRepository productRepository;
    private final InventoryReservationRepository inventoryReservationRepository;

    @Scheduled(cron = "0 */15 * * * *")
    @Transactional
    public void processExpiredReservations() {
        productRepository.restockProductQuantity(LocalDateTime.now());
        inventoryReservationRepository.expireReservation(ReservationStatus.RESERVED, LocalDateTime.now());
    }
}
