package com.example.ezrx.dto;

public class ChangePasswordRequest {
    private String userId;
    private String oldPassword;
    private String newPassword;

    public String getOldPassword() {
        return oldPassword;
    }

    public String getUserId() {
        return userId;
    }
    
    public String getNewPassword() {
        return newPassword;
    }
}
