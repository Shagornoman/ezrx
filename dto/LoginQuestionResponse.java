package com.example.ezrx.dto;

public class LoginQuestionResponse {
    private Boolean success;
    

    public LoginQuestionResponse() {
    }

    public LoginQuestionResponse(Boolean success) {
        this.success = success;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }


}
