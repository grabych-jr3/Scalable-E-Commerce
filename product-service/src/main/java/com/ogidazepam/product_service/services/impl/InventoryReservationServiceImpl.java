package com.ogidazepam.product_service.services.impl;

import com.ogidazepam.product_service.exceptions.ResourceNotFoundException;
import com.ogidazepam.product_service.models.entities.InventoryReservation;
import com.ogidazepam.product_service.models.enums.ReservationStatus;
import com.ogidazepam.product_service.repositories.InventoryReservationRepository;
import com.ogidazepam.product_service.services.InventoryReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryReservationServiceImpl implements InventoryReservationService {

    private final InventoryReservationRepository inventoryReservationRepository;

    @Override
    @Transactional
    public void confirmSelling(Long orderId) {
        List<InventoryReservation> reservations = inventoryReservationRepository
                .findAllByOrderIdAndStatus(orderId, ReservationStatus.RESERVED);

        for(InventoryReservation reservation : reservations){
            reservation.setStatus(ReservationStatus.DONE);
        }
    }
}
