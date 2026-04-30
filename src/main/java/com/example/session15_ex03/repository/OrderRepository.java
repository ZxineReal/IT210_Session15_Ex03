package com.example.session15_ex03.repository;

import com.example.session15_ex03.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByUserIdAndStatus(Long userId, String status, Pageable pageable);
    Page<Order> findByUserId(Long userId, Pageable pageable);
    long countByUserIdAndStatus(Long userId, String status);
}
