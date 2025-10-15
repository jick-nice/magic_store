package com.magicstore.service;

public interface EmailService {
    void sendVerificationCode(String to, String code);
}
