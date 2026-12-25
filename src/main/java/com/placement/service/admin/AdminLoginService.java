
package com.placement.service.admin;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.placement.entity.User;
import com.placement.repository.UserRepository;

@Service
public class AdminLoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminLoginService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User loginAdmin(String email, String password) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("Invalid email or password.");
        }

        if (!"ADMIN".equals(user.getRole())) {
            throw new RuntimeException("Invalid email or password.");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email or password.");
        }

        return user;
    }
}
