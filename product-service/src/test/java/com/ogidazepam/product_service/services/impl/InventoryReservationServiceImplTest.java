package com.ogidazepam.product_service.services.impl;

import com.ogidazepam.product_service.models.entities.InventoryReservation;
import com.ogidazepam.product_service.models.enums.ReservationStatus;
import com.ogidazepam.product_service.repositories.InventoryReservationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class InventoryReservationServiceImplTest {

    @Mock
    private InventoryReservationRepository inventoryReservationRepository;

    @InjectMocks
    private InventoryReservationServiceImpl reservationService;

    @Test
    void shouldConfirmSelling(){
        // Given
        InventoryReservation inventoryReservation = InventoryReservation.builder()
                .status(ReservationStatus.RESERVED)
                .orderId(1L)
                .build();

        when(inventoryReservationRepository.findAllByOrderIdAndStatus(1L, ReservationStatus.RESERVED))
                .thenReturn(List.of(inventoryReservation));

        // When
        reservationService.confirmSelling(1L);

        // Then
        assertThat(inventoryReservation.getStatus())
                .isEqualTo(ReservationStatus.DONE);
    }
}
