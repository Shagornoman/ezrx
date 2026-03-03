package com.example.ezrx.controllers;

import com.example.ezrx.dto.ChangePasswordRequest;
import com.example.ezrx.dto.ForgotRequest;
import com.example.ezrx.dto.LoginRequest;
import com.example.ezrx.dto.LoginQuestion;
import com.example.ezrx.dto.RegistrationRequest;
import com.example.ezrx.dto.OtpRequest;
import com.example.ezrx.dto.RefreshRequest;
import com.example.ezrx.dto.ResetRequest;
import com.example.ezrx.dto.TokenResponse;
import com.example.ezrx.dto.LoginQuestionResponse;
import com.example.ezrx.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public void register(@RequestBody RegistrationRequest req) {
        String userId = req.getUserId();
        String password = req.getPassword();
        String question = req.getQuestion();
        if (question == null) {
            question = String.valueOf(Math.random());
        }
        if (userId == null || password == null || question == null) {
            throw new IllegalArgumentException("User ID, password, and question must not be null");
        }
     

        service.register(userId, password, question);




        service.register(req.getUserId(), req.getPassword(), req.getQuestion()); 
    }

    @PostMapping("/login/step1")
    public boolean step1(@RequestBody LoginRequest req) {
        return service.step1CheckUser(req.getUserId());
    }

    @PostMapping("/login/step2")
    public TokenResponse step2(@RequestBody LoginRequest req) {
        return service.step2Login(req.getUserId(), req.getPassword());
    }
    @PostMapping("/login/step3")
    public LoginQuestionResponse step3(@RequestBody LoginQuestion req) {
        return service.step3Login(req.getUserId(), req.getPassword(), req.getQuestion());
    }

    @PostMapping("/refresh")
    public String refresh(@RequestBody RefreshRequest req) {
        return service.refreshAccessToken(req.getRefreshToken());
    }

    @PostMapping("/forgot/verify")
    public boolean forgotVerify(@RequestBody ForgotRequest req) {
        return service.verifyQuestion(req.getUserId(), req.getAnswer());
    }

    @PostMapping("/forgot/otp")
    public String forgotOtp(@RequestBody OtpRequest req) {
        return service.verifyOtp(req.getUserId(), req.getOtp());
    }

    @PostMapping("/reset-password")
    public void resetPassword(@RequestBody ResetRequest req) {
        service.resetPassword(req.getResetToken(), req.getNewPassword());
    }

    @PostMapping("/change-password")
    public void changePassword(@RequestBody ChangePasswordRequest req) {
        service.changePassword(req.getUserId(), req.getOldPassword(), req.getNewPassword());
    }
}
