package com.prachi.banking.dto;

public class AuthResponse {

    private String token;
    private String tokenType;
    private long expiresIn;
    private String fullName;
    private String email;

    public AuthResponse(
            String token,
            String fullName,
            String email) {
        this.token = token;
        this.tokenType = "Bearer";
        this.expiresIn = 900;
        this.fullName = fullName;
        this.email = email;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }
}
