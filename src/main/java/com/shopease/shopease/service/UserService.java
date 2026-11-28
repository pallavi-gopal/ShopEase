
package com.shopease.shopease.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shopease.shopease.entity.AppUser;
import com.shopease.shopease.repository.AppUserRepository;

@Service
public class UserService {

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AppUser registerCustomer(AppUser appUser) {

        if (appUser == null || appUser.getEmail() == null || appUser.getEmail().isBlank()
                || appUser.getPassword() == null || appUser.getPassword().isBlank()
                || appUser.getFullName() == null || appUser.getFullName().isBlank()) {
            throw new IllegalArgumentException("Full name, email and password are required.");
        }

        appUser.setFullName(appUser.getFullName().trim());
        appUser.setEmail(appUser.getEmail().trim().toLowerCase());

        if (appUser.getPassword().length() < 8) {
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        }

        if (appUserRepository.existsByEmailIgnoreCase(appUser.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered.");
        }

        appUser.setPassword(
                passwordEncoder.encode(appUser.getPassword()));

        appUser.setRole("CUSTOMER");

        return appUserRepository.save(appUser);
    }
}
