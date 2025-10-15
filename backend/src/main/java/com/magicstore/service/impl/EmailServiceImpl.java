package com.magicstore.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.magicstore.service.EmailService;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Async
    @Override
    public void sendVerificationCode(String to, String code) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Magic Store 邮箱验证📨");
            String content = """
                您好，您正在使用Magic Store进行邮箱验证。
                您的验证码🔑是: %s
                该验证码将在5分钟后过期,如果不是本人操作，请忽略。🤫
                """.formatted(code);
            message.setText(content);
            mailSender.send(message);
            System.out.println("\u001B[32m邮件发送完成，验证码邮件已发送至: " + to + "\u001B[0m");
        } catch (MailException e) {
            System.err.println("\u001B[31m发送验证码邮件失败，错误类型: " + e.getClass().getName() + "\u001B[0m");
            System.err.println("\u001B[31m错误信息: " + e.getMessage() + "\u001B[0m");
            e.printStackTrace();
            throw e;
        } catch (Exception e) {
            System.err.println("\u001B[31m发送邮件时发生未预期的错误: " + e.getMessage() + "\u001B[0m");
            e.printStackTrace();
            throw e;
        }
    }
}