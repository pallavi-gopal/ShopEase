package com.shopease.shopease.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopease.shopease.entity.Customer;
import com.shopease.shopease.repository.CustomerRepository;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    /**
     * Create or update the delivery/contact record for an email address.
     * Login credentials are stored only in AppUser and are never duplicated
     * in the customers table.
     */
    @Transactional
    public Customer saveCustomer(Customer customer) {
        if (customer == null || customer.getEmail() == null
                || customer.getEmail().isBlank()) {
            throw new IllegalArgumentException("A valid customer email is required.");
        }

        String email = customer.getEmail().trim().toLowerCase();
        Customer saved = customerRepository.findFirstByEmailIgnoreCaseOrderByIdAsc(email);

        if (saved == null) {
            saved = new Customer();
            saved.setEmail(email);
        }

        saved.setFullName(customer.getFullName());
        saved.setPhone(customer.getPhone());
        saved.setAddress(customer.getAddress());
        saved.setCity(customer.getCity());
        saved.setPinCode(customer.getPinCode());

        return customerRepository.save(saved);
    }

    public Customer getCustomerByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return customerRepository.findFirstByEmailIgnoreCaseOrderByIdAsc(email.trim());
    }
}
