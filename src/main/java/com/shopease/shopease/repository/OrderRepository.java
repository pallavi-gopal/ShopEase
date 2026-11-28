
package com.shopease.shopease.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shopease.shopease.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Fetch order items and customer when retrieving all orders
    @Override
    @EntityGraph(attributePaths = {"items", "customer"})
    List<Order> findAll();

    // Fetch orders belonging to a customer ID
    @EntityGraph(attributePaths = {"items", "customer"})
    List<Order> findByCustomerId(Long customerId);

    // Fetch a customer's orders using their email
    @EntityGraph(attributePaths = {"items", "customer"})
    List<Order> findByCustomerEmailIgnoreCaseOrderByOrderDateDesc(
            String email
    );

    // Find an order using its unique order number
    @EntityGraph(attributePaths = {"items", "customer"})
    Optional<Order> findByOrderNumber(String orderNumber);
}
