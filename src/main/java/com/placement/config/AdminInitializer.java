
package com.placement.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.placement.entity.User;
import com.placement.repository.UserRepository;

@Configuration
public class AdminInitializer {

    @Bean
    public CommandLineRunner createAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String email = "admin@placement.com";

            User existingAdmin = userRepository.findByEmail(email);

            if (existingAdmin == null) {

                User admin = new User();

                admin.setName("Placement Admin");
                admin.setEmail(email);
                admin.setPassword(
                    passwordEncoder.encode("Admin@123")
                );
                admin.setRole("ADMIN");

                userRepository.save(admin);

                System.out.println("Admin account created successfully!");

            } else {
                System.out.println("Admin account already exists!");
            }
        };
    }
}
