package com.ogidazepam.product_service.repositories;

import com.ogidazepam.product_service.models.enums.ReservationStatus;
import com.ogidazepam.product_service.models.entities.InventoryReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, Long> {
    Optional<InventoryReservation> findByOrderIdAndStatus(Long orderId, ReservationStatus status);

    @Modifying
    @Query("""
    update InventoryReservation r
    set r.status = com.ogidazepam.product_service.models.enums.ReservationStatus.EXPIRED
    where r.status = :status and r.expiresAt < :now
""")
    void expireReservation(ReservationStatus status, LocalDateTime now);
}
