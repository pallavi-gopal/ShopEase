
package com.shopease.shopease;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.shopease.shopease.entity.AppUser;
import com.shopease.shopease.repository.AppUserRepository;

@Configuration
public class AdminInitializer {

    @Value("${shopease.admin.password}")
    private String adminPassword;

    @Bean
    public CommandLineRunner createAdmin(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String adminEmail = "admin@shopease.com";

            if (!appUserRepository.existsByEmail(adminEmail)) {

                AppUser admin = new AppUser();

                admin.setFullName("ShopEase Admin");
                admin.setEmail(adminEmail);
                admin.setPassword(
                        passwordEncoder.encode(adminPassword)
                );
                admin.setRole("ADMIN");

                appUserRepository.save(admin);

                System.out.println(
                        "ShopEase admin account created successfully!"
                );
            }
        };
    }
}
