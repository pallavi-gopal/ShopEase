
package com.shopease.shopease.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Optional;
import java.util.ArrayList;
import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.shopease.shopease.entity.Order;
import com.shopease.shopease.entity.OrderItem;
import com.shopease.shopease.entity.Customer;
import com.shopease.shopease.entity.AppUser;

import com.shopease.shopease.repository.OrderRepository;
import com.shopease.shopease.repository.CustomerRepository;
import com.shopease.shopease.repository.AppUserRepository;

import com.shopease.shopease.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    // Place order - authenticated customer only
    @Transactional
    @PostMapping
    public ResponseEntity<?> saveOrder(
            @RequestBody Order order,
            Principal principal) {

        try {

            // STEP 1: VERIFY LOGIN

            if (principal == null) {
                return ResponseEntity.status(401)
                        .body(Map.of(
                                "message",
                                "Please log in before placing an order."
                        ));
            }

            // STEP 2: GET CUSTOMER DETAILS

            Customer incomingCustomer = order.getCustomer();

            if (incomingCustomer == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "message",
                                "Delivery information is required."
                        ));
            }

            // STEP 3: GET REGISTERED ACCOUNT

            String loggedInEmail = principal.getName();

            AppUser appUser = appUserRepository
                    .findByEmailIgnoreCase(loggedInEmail)
                    .orElse(null);

            if (appUser == null) {
                return ResponseEntity.status(401)
                        .body(Map.of(
                                "message",
                                "Customer account could not be verified."
                        ));
            }

            // STEP 4: FIND EXISTING CUSTOMER RECORD

            Customer savedCustomer =
                    customerRepository
                            .findFirstByEmailIgnoreCaseOrderByIdAsc(
                                    loggedInEmail
                            );

            if (savedCustomer == null) {
                savedCustomer = new Customer();
                savedCustomer.setEmail(loggedInEmail);
            }

            // STEP 5: PRESERVE AND UPDATE CUSTOMER DETAILS

            // Use the provided delivery name when available.
            // Otherwise, use the registered account name.

            if (hasText(incomingCustomer.getFullName())) {
                savedCustomer.setFullName(
                        incomingCustomer.getFullName().trim()
                );
            } else if (!hasText(savedCustomer.getFullName())) {
                savedCustomer.setFullName(appUser.getFullName());
            }

            savedCustomer.setEmail(loggedInEmail);

            // Do not overwrite existing delivery details with null values.

            if (hasText(incomingCustomer.getPhone())) {
                savedCustomer.setPhone(
                        incomingCustomer.getPhone().trim()
                );
            }

            if (hasText(incomingCustomer.getAddress())) {
                savedCustomer.setAddress(
                        incomingCustomer.getAddress().trim()
                );
            }

            if (hasText(incomingCustomer.getCity())) {
                savedCustomer.setCity(
                        incomingCustomer.getCity().trim()
                );
            }

            if (hasText(incomingCustomer.getPinCode())) {
                savedCustomer.setPinCode(
                        incomingCustomer.getPinCode().trim()
                );
            }

            savedCustomer = customerRepository.save(savedCustomer);

            // STEP 6: LINK ORDER TO VERIFIED CUSTOMER

            order.setCustomer(savedCustomer);
            order.setOrderDate(LocalDateTime.now());
            order.setStatus("PLACED");

            // STEP 7: VALIDATE ORDER ITEMS

            if (order.getItems() == null ||
                    order.getItems().isEmpty()) {

                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "message",
                                "Your order must contain at least one item."
                        ));
            }

            for (OrderItem item : order.getItems()) {
                item.setOrder(order);
            }

            // STEP 8: SAVE ORDER AND UPDATE STOCK

            Order savedOrder = orderService.placeOrder(order);

            // Return the fields needed by checkout.

            Map<String, Object> response = new LinkedHashMap<>();

            response.put("id", savedOrder.getId());
            response.put("orderNumber", savedOrder.getOrderNumber());
            response.put("totalAmount", savedOrder.getTotalAmount());
            response.put("paymentMethod", savedOrder.getPaymentMethod());
            response.put("status", savedOrder.getStatus());

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            e.getMessage() == null
                                    ? "Invalid order details."
                                    : e.getMessage()
                    ));
        }
    }

    // Check whether a string contains a value
    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    // Get all orders - Admin
    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    // Get order by ID
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(
            @PathVariable Long id) {

        Order order = orderService.getOrderById(id);

        if (order == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(order);
    }

    // Get orders by customer ID
    @GetMapping("/customer/{customerId}")
    public List<Order> getOrdersByCustomerId(
            @PathVariable Long customerId) {

        return orderService.getOrdersByCustomerId(customerId);
    }

    // Get orders belonging to logged-in customer
    @Transactional(readOnly = true)
    @GetMapping("/my")
    public ResponseEntity<?> getMyOrders(Principal principal) {

        if (principal == null) {
            return ResponseEntity.status(401)
                    .body(Map.of(
                            "message",
                            "Please log in to view your orders."
                    ));
        }

        List<Order> orders = orderRepository
                .findByCustomerEmailIgnoreCaseOrderByOrderDateDesc(
                        principal.getName()
                );

        List<Map<String, Object>> result = new ArrayList<>();

        for (Order order : orders) {

            Map<String, Object> summary = new LinkedHashMap<>();

            summary.put("id", order.getId());
            summary.put("orderNumber", order.getOrderNumber());
            summary.put("orderDate", order.getOrderDate());
            summary.put("totalAmount", order.getTotalAmount());
            summary.put("paymentMethod", order.getPaymentMethod());
            summary.put("status", order.getStatus());

            List<Map<String, Object>> items = new ArrayList<>();

            if (order.getItems() != null) {

                for (OrderItem item : order.getItems()) {

                    Map<String, Object> itemDetails =
                            new LinkedHashMap<>();

                    itemDetails.put("productName", item.getProductName());
                    itemDetails.put("price", item.getPrice());
                    itemDetails.put("quantity", item.getQuantity());
                    itemDetails.put("size", item.getSize());
                    itemDetails.put("color", item.getColor());

                    items.add(itemDetails);
                }
            }

            summary.put("items", items);
            result.add(summary);
        }

        return ResponseEntity.ok(result);
    }

    // Track order using order number
    @GetMapping("/track/{orderNumber}")
    public ResponseEntity<?> trackOrder(
            @PathVariable String orderNumber) {

        Optional<Order> optionalOrder =
                orderRepository.findByOrderNumber(orderNumber);

        if (optionalOrder.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Order order = optionalOrder.get();

        Map<String, Object> trackingDetails =
                new LinkedHashMap<>();

        trackingDetails.put("orderNumber", order.getOrderNumber());
        trackingDetails.put("orderDate", order.getOrderDate());
        trackingDetails.put("totalAmount", order.getTotalAmount());
        trackingDetails.put("paymentMethod", order.getPaymentMethod());
        trackingDetails.put("status", order.getStatus());

        return ResponseEntity.ok(trackingDetails);
    }

    // Update order status - Admin
    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        Order order = orderService.getOrderById(id);

        if (order == null) {
            return ResponseEntity.notFound().build();
        }

        String status = request.get("status");

        if (status == null ||
                !Arrays.asList(
                        "PLACED",
                        "SHIPPED",
                        "DELIVERED",
                        "CANCELLED"
                ).contains(status)) {

            return ResponseEntity.badRequest().build();
        }

        order.setStatus(status);

        Order updatedOrder = orderService.saveOrder(order);

        return ResponseEntity.ok(updatedOrder);
    }
}
