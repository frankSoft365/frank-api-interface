package com.microsoft.utils;

import com.microsoft.exception.SendMailErrorException;
import jakarta.annotation.Resource;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.io.UnsupportedEncodingException;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Component
public class EmailUtil {

    @Resource
    private JavaMailSender mailSender;
    @Value("${spring.mail.username}")
    private String emailServer;

    public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    /**
     * 发送普通文本邮件
     */
    public void sendText(String businessName, String to, String subject, String content) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false);
            helper.setFrom(emailServer, businessName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content);
            mailSender.send(message);
        } catch (MessagingException | MailSendException e) {
            log.error("错误 : {}, 信息 : {}", e.getClass().getName(), e.getMessage());
            throw new SendMailErrorException("邮件发送失败：SMTP异常");
        } catch (UnsupportedEncodingException e) {
            log.error("错误 : {}, 信息 : {}", e.getClass().getName(), e.getMessage());
            throw new SendMailErrorException("邮件发送失败：编码异常");
        }
    }

    public static String getCode() {
        int randomNumber = ThreadLocalRandom.current().nextInt(10000);
        return String.format("%04d", randomNumber);
    }

    public static boolean validateParam(String to, String subject, String businessName) {
        if (!to.matches(EMAIL_REGEX)) {
            return false;
        }
        if (subject.length() > 998) {
            return false;
        }
        if (businessName.length() > 64) {
            return false;
        }
        return true;
    }
}