package com.example.ezrx.dto;

public class ResetRequest {
    private String userId;
    private String resetToken;
    private String newPassword;

    public String getUserId() {
        return userId;
    }

    public String getResetToken() {
        return resetToken;
    }

    public String getNewPassword() {
        return newPassword;
    }
}
