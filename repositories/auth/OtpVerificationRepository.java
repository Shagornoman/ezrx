package com.example.ezrx.repositories.auth;

import com.example.ezrx.model.auth.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {
    Optional<OtpVerification> findByUserUserIdAndOtpAndVerifiedFalse(String userId, String otp);
}
