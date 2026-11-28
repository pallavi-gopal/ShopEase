
package com.shopease.shopease;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth

                        // Public pages
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/login.html",
                                "/register.html",
                                "/track-order.html"
                        ).permitAll()

                        // Authentication and registration
                        .requestMatchers(
                                "/api/auth/register",
                                "/api/auth/login"
                        ).permitAll()

                        // Customer pages and account details
                        .requestMatchers("/my-orders.html").hasRole("CUSTOMER")
                        .requestMatchers("/api/auth/me").authenticated()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/orders/my"
                        ).hasRole("CUSTOMER")

                        // Admin pages
                        .requestMatchers(
                                "/admin-products.html",
                                "/admin-orders.html"
                        ).hasRole("ADMIN")

                        // Admin product management
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/products/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/products/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/products/**"
                        ).hasRole("ADMIN")

                        // Public product browsing
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/products",
                                "/api/products/**"
                        ).permitAll()

                        // Public order tracking
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/orders/track/**"
                        ).permitAll()

                        // Admin order management
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/orders",
                                "/api/orders/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/orders/**"
                        ).hasRole("ADMIN")

                        // Only logged-in customers can place orders
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/orders"
                        ).hasRole("CUSTOMER")

                        // Customer APIs
                        .requestMatchers(
                                "/api/customers",
                                "/api/customers/**"
                        ).permitAll()

                        .anyRequest().permitAll()
                )

                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/api/auth/login")
                        .usernameParameter("email")
                        .passwordParameter("password")

                        .successHandler((request, response, authentication) -> {

                            String role = authentication.getAuthorities()
                                    .iterator()
                                    .next()
                                    .getAuthority();

                            response.setStatus(200);
                            response.setContentType("application/json");
                            response.setCharacterEncoding("UTF-8");

                            response.getWriter().write(
                                    "{\"message\":\"Login successful\",\"role\":\""
                                            + role + "\"}"
                            );
                        })

                        .failureHandler((request, response, exception) -> {

                            response.setStatus(401);
                            response.setContentType("application/json");
                            response.setCharacterEncoding("UTF-8");

                            response.getWriter().write(
                                    "{\"message\":\"Invalid email or password\"}"
                            );
                        })

                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")

                        .logoutSuccessHandler((request, response, authentication) -> {

                            response.setStatus(200);
                            response.setContentType("application/json");

                            response.getWriter().write(
                                    "{\"message\":\"Logged out successfully\"}"
                            );
                        })
                );

        return http.build();
    }
}
