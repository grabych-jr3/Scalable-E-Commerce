package com.ogidazepam.order_service.repositories;

import com.ogidazepam.order_service.models.entities.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrdersRepository extends JpaRepository<Orders, Long> {
    List<Orders> findAllByCustomerName(String username);
    Optional<Orders> findByIdAndCustomerName(Long id, String subject);
}
