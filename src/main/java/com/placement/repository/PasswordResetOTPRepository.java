
package com.placement.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.placement.entity.PasswordResetOTP;

public interface PasswordResetOTPRepository
        extends JpaRepository<PasswordResetOTP, Long> {

    Optional<PasswordResetOTP> findTopByEmailOrderByIdDesc(String email);

    void deleteByEmail(String email);
}
