package com.shopease.shopease.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopease.shopease.entity.AppUser;
import com.shopease.shopease.entity.Customer;
import com.shopease.shopease.repository.AppUserRepository;
import com.shopease.shopease.service.CustomerService;


@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private AppUserRepository appUserRepository;

    @PostMapping
    public ResponseEntity<?> saveCustomer(@RequestBody Customer customer,
                                          Authentication authentication) {
        // A logged-in customer cannot place an order under another email.
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_CUSTOMER".equals(a.getAuthority()))) {
            AppUser account = appUserRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
            if (account == null) {
                return ResponseEntity.status(401).body("Customer account not found.");
            }
            customer.setEmail(account.getEmail());
            customer.setFullName(account.getFullName());
        }

        try {
            Customer savedCustomer = customerService.saveCustomer(customer);
            return ResponseEntity.ok(savedCustomer);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<Customer> getCustomerByEmail(@PathVariable String email, Principal principal) {
        // Email lookup is restricted to the signed-in account itself.
        if (principal == null || !principal.getName().equalsIgnoreCase(email)) {
            return ResponseEntity.status(403).build();
        }
        Customer customer = customerService.getCustomerByEmail(email);
        if (customer == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(customer);
    }
}
