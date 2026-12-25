
package com.placement.service.student;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.placement.entity.PasswordResetOTP;
import com.placement.repository.PasswordResetOTPRepository;
import com.placement.repository.UserRepository;
import com.placement.service.EmailService;

@Service
public class PasswordResetService {

    private final PasswordResetOTPRepository otpRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private final SecureRandom random = new SecureRandom();

    public PasswordResetService(
            PasswordResetOTPRepository otpRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {

        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public void generateOtp(String email) {

        if (!userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email not registered!");
        }

        // Generate six-digit OTP
        String otp = String.valueOf(
                100000 + random.nextInt(900000)
        );

        // Delete previous OTP
        otpRepository.deleteByEmail(email);

        PasswordResetOTP resetOTP = new PasswordResetOTP();

        resetOTP.setEmail(email);
        resetOTP.setOtp(passwordEncoder.encode(otp));
        resetOTP.setExpiryTime(LocalDateTime.now().plusMinutes(5));
        resetOTP.setVerified(false);

        otpRepository.save(resetOTP);

        // Send OTP through Brevo
        emailService.sendEmail(
            email,
            "Student Placement Portal - Password Reset OTP",
            "Your password reset OTP is: " + otp
            + "\n\nThis OTP is valid for 5 minutes."
            + "\nDo not share this OTP with anyone."
        );
    }

public boolean verifyOtp(String email, String otp) {

    PasswordResetOTP resetOTP = otpRepository
            .findTopByEmailOrderByIdDesc(email)
            .orElseThrow(() -> new RuntimeException("OTP not found!"));

    // Check OTP expiry
    if (LocalDateTime.now().isAfter(resetOTP.getExpiryTime())) {
        throw new RuntimeException("OTP expired! Please request a new OTP.");
    }

    // Check OTP correctness
    if (!passwordEncoder.matches(otp, resetOTP.getOtp())) {
        throw new RuntimeException("Invalid OTP!");
    }

    // Mark OTP as verified
    resetOTP.setVerified(true);
    otpRepository.save(resetOTP);

    return true;
}

@Transactional
public void resetPassword(String email, String newPassword) {

    PasswordResetOTP resetOTP = otpRepository
            .findTopByEmailOrderByIdDesc(email)
            .orElseThrow(() -> new RuntimeException("OTP not found!"));

    if (!resetOTP.isVerified()) {
        throw new RuntimeException("Please verify OTP first!");
    }

    if (LocalDateTime.now().isAfter(resetOTP.getExpiryTime())) {
        throw new RuntimeException("OTP expired! Please request a new OTP.");
    }

    var user = userRepository.findByEmail(email);

    if (user == null) {
        throw new RuntimeException("User not found!");
    }

    user.setPassword(passwordEncoder.encode(newPassword));

    userRepository.save(user);

    // Delete OTP after successful password reset
    otpRepository.deleteByEmail(email);
}


}
