
package com.shopease.shopease.service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopease.shopease.entity.Order;
import com.shopease.shopease.entity.OrderItem;
import com.shopease.shopease.entity.Product;
import com.shopease.shopease.repository.OrderRepository;
import com.shopease.shopease.repository.ProductRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    // Place order and reduce product stock
    @Transactional
    public Order placeOrder(Order order) {

        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                "Order must contain products.");
        }

        // Combine quantities for repeated product IDs
        Map<Long, Integer> requestedQuantities = new HashMap<>();

        for (OrderItem item : order.getItems()) {

            Long productId = item.getProductId();
            int quantity = item.getQuantity();

            if (productId == null) {
                throw new IllegalArgumentException(
                    "Product ID is missing.");
            }

            if (quantity <= 0) {
                throw new IllegalArgumentException(
                    "Invalid product quantity.");
            }

            requestedQuantities.merge(
                productId, quantity, Integer::sum);
        }

        // Validate all products before reducing any stock
        for (Map.Entry<Long, Integer> entry :
                requestedQuantities.entrySet()) {

            Product product = productRepository
                .findById(entry.getKey())
                .orElseThrow(() -> new IllegalArgumentException(
                    "Product not found: " + entry.getKey()));

            if (!product.isActive()) {
                throw new IllegalArgumentException(
                    "Product is unavailable: " + product.getName());
            }

            if (product.getStock() < entry.getValue()) {
                throw new IllegalArgumentException(
                    "Insufficient stock for " + product.getName()
                    + ". Available stock: " + product.getStock());
            }
        }

        // Use product details from the database, never trust prices sent by the browser.
        double calculatedTotal = 0;
        for (OrderItem item : order.getItems()) {
            Product product = productRepository
                .findById(item.getProductId())
                .orElseThrow(() -> new IllegalArgumentException(
                    "Product not found: " + item.getProductId()));

            item.setProductName(product.getName());
            item.setPrice(product.getPrice());
            calculatedTotal += product.getPrice() * item.getQuantity();
            item.setOrder(order);
        }
        order.setTotalAmount(calculatedTotal);

        // Reduce stock only after every requested product has passed validation.
        for (Map.Entry<Long, Integer> entry :
                requestedQuantities.entrySet()) {

            Product product = productRepository
                .findById(entry.getKey())
                .orElseThrow(() -> new IllegalArgumentException(
                    "Product not found: " + entry.getKey()));

            product.setStock(product.getStock() - entry.getValue());
            productRepository.save(product);
        }

        return orderRepository.save(order);
    }

    // Save or update an order
    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }

    // Get all orders
    public List<Order> getAllOrders() {	
        return orderRepository.findAll();
    }

    // Get order by ID
    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    // Get orders belonging to a customer
    public List<Order> getOrdersByCustomerId(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }
}
