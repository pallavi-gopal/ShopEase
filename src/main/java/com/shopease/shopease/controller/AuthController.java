package com.shopease.shopease.controller;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopease.shopease.entity.AppUser;
import com.shopease.shopease.repository.AppUserRepository;
import com.shopease.shopease.service.UserService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private AppUserRepository appUserRepository;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AppUser appUser) {
        try {
            AppUser savedUser = userService.registerCustomer(appUser);
            savedUser.setPassword(null);
            return ResponseEntity.ok(savedUser);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /** Returns the signed-in account without exposing its password hash. */
    @GetMapping("/me")
    public ResponseEntity<?> currentUser(Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Not logged in"));
        }

        AppUser user = appUserRepository.findByEmailIgnoreCase(principal.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Account not found"));
        }

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("id", user.getId());
        details.put("fullName", user.getFullName());
        details.put("email", user.getEmail());
        details.put("role", user.getRole());
        return ResponseEntity.ok(details);
    }
}
