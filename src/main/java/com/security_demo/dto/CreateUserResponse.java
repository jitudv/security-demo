package com.security_demo.dto;

public class CreateUserResponse {
    private Long userId;
    private String username;
    private String accountNumber;
    private String message;

    public CreateUserResponse() {}

    public CreateUserResponse(Long userId, String username, String accountNumber, String message) {
        this.userId = userId;
        this.username = username;
        this.accountNumber = accountNumber;
        this.message = message;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

