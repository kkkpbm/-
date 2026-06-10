package com.mycity.task.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value("${spring.mail.username}")
    private String from;

    private static final String CODE_PREFIX = "email:code:";
    private static final int CODE_TTL = 5; // 分钟

    public void sendVerificationCode(String toEmail) {
        String code = String.format("%06d", new Random().nextInt(999999));

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(toEmail);
            message.setSubject("【校园悬赏】邮箱验证码");
            message.setText(String.format(
                "您好！\n\n" +
                "您正在注册校园任务悬赏平台，验证码为：%s\n" +
                "验证码 %d 分钟内有效，请勿泄露给他人。\n\n" +
                "如非本人操作，请忽略此邮件。\n\n" +
                "校园悬赏团队",
                code, CODE_TTL
            ));

            mailSender.send(message);

            // 存入Redis，5分钟过期
            redisTemplate.opsForValue().set(CODE_PREFIX + toEmail, code, CODE_TTL, TimeUnit.MINUTES);

            logger.info("验证码已发送至 {}", toEmail);
        } catch (Exception e) {
            logger.error("邮件发送失败: {}", e.getMessage());
            throw new RuntimeException("邮件发送失败，请检查邮箱地址");
        }
    }

    public boolean verifyCode(String email, String code) {
        if (email == null || code == null) return false;
        String stored = redisTemplate.opsForValue().get(CODE_PREFIX + email);
        return code.equals(stored);
    }

    public void clearCode(String email) {
        redisTemplate.delete(CODE_PREFIX + email);
    }
}
