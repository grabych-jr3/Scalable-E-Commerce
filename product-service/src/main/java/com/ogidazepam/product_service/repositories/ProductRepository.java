package com.ogidazepam.product_service.repositories;

import com.ogidazepam.product_service.models.entities.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id")
    Optional<Product> findByIdWithLock(Long id);

    @Modifying
    @Query(value = """
    update product
    set quantity = quantity + t.total
    from (
        select product_id, sum(quantity) as total
        from inventory_reservation
        where expires_at < :now and status = 'RESERVED'
        group by product_id
    ) as t
    where id = t.product_id
""", nativeQuery = true)
    void restockProductQuantity(LocalDateTime now);
}
