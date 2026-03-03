package com.example.ezrx.service;

import com.example.ezrx.dto.TokenResponse;
import com.example.ezrx.jwt.JwtUtil;
import com.example.ezrx.model.auth.OtpVerification;
import com.example.ezrx.model.auth.PasswordResetToken;
import com.example.ezrx.model.auth.User;
import com.example.ezrx.repositories.auth.OtpVerificationRepository;
import com.example.ezrx.repositories.auth.PasswordResetTokenRepository;
import com.example.ezrx.repositories.auth.UserRepository;
import com.example.ezrx.dto.LoginQuestionResponse;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordResetTokenRepository resetRepo;
    private final OtpVerificationRepository otpRepo;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepo,
                       PasswordResetTokenRepository resetRepo,
                       OtpVerificationRepository otpRepo,
                       JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.resetRepo = resetRepo;
        this.otpRepo = otpRepo;
        this.jwtUtil = jwtUtil;
    }
    public User register(String userId, String password, String questionOne) {
        User user = User.builder()
                .userId(userId)
                .passwordHash(passwordEncoder.encode(password))
                .questionOne(questionOne)
                .isActive(true)
                .answerOne("defaultAnswer")
                .questionTwo("defaultQuestionTwo")
                .answerTwo("defaultAnswerTwo")
                .build();
        return userRepo.save(user);
    }
    public boolean step1CheckUser(String userId) {
        return userRepo.existsById(userId);
    }
    public TokenResponse step2Login(String userId, String password) {
        User user = userRepo.findById(userId).orElseThrow();
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("Invalid password");
        }
        return new TokenResponse(
                jwtUtil.generateAccessToken(userId),
                jwtUtil.generateRefreshToken(userId)
        );
    }
    public LoginQuestionResponse step3Login(String userId, String password, String questionOne) {
        User user = userRepo.findById(userId).orElseThrow();
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("Invalid password");
        }
        if (!user.getQuestionOne().equalsIgnoreCase(questionOne)) {
            throw new RuntimeException("Invalid question");
        }
        return new LoginQuestionResponse(true);
    }       
    public String refreshAccessToken(String refreshToken) {
        if (!jwtUtil.isTokenValid(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }
        String userId = jwtUtil.extractUserId(refreshToken);
        return jwtUtil.generateAccessToken(userId);
    }
    public boolean verifyQuestion(String userId, String answer) {
        User user = userRepo.findById(userId).orElseThrow();
        return user.getQuestionOne().equalsIgnoreCase(answer);
    }
    public String generateOtp(String userId) {
        String otp = String.format("%06d", new Random().nextInt(999999));
        OtpVerification ov = OtpVerification.builder()
                .user(userRepo.findById(userId).orElseThrow())
                .otp(otp)
                .expiresAt(LocalDateTime.now().plusMinutes(5))
                .verified(false)
                .build();
        otpRepo.save(ov);
        return otp;
    }
    public String verifyOtp(String userId, String otp) {
        OtpVerification ov = otpRepo.findByUserUserIdAndOtpAndVerifiedFalse(userId, otp)
                .orElseThrow(() -> new RuntimeException("Invalid OTP"));
        if (ov.getExpiresAt().isBefore(LocalDateTime.now())) throw new RuntimeException("OTP expired");
        ov.setVerified(true);
        otpRepo.save(ov);

        String resetToken = UUID.randomUUID().toString();
        PasswordResetToken prt = PasswordResetToken.builder()
                .user(userRepo.findById(userId).orElseThrow())
                .token(resetToken)
                .expiresAt(LocalDateTime.now().plusMinutes(15))
                .used(false)
                .build();
        resetRepo.save(prt);
        return resetToken;
    }
    public void resetPassword(String resetToken, String newPassword) {
        PasswordResetToken prt = resetRepo.findByToken(resetToken)
                .orElseThrow(() -> new RuntimeException("Invalid reset token"));
        if (prt.getUsed() || prt.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new RuntimeException("Token expired or used");

        User user = prt.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepo.save(user);

        prt.setUsed(true);
        resetRepo.save(prt);
    }
    public void changePassword(String userId, String oldPassword, String newPassword) {
        User user = userRepo.findById(userId).orElseThrow();
        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new RuntimeException("Old password incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepo.save(user);
    }
}

