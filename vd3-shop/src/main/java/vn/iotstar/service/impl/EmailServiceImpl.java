package vn.iotstar.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import vn.iotstar.service.EmailService;

@Slf4j
@Service
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String from;

    public EmailServiceImpl(JavaMailSender mailSender,
                            @Value("${app.mail.enabled:true}") boolean enabled,
                            @Value("${spring.mail.username:}") String from) {
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.from = from;
    }

    @Override
    public void sendOtp(String email, String otp, String subject) {
        if (!enabled) {
            // Chế độ học/test (MAIL_ENABLED=false): không gửi mail, in OTP ra console
            log.warn("[MAIL TẮT] OTP cho {} là: {}", email, otp);
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        if (from != null && !from.isBlank()) message.setFrom(from);
        message.setTo(email);
        message.setSubject(subject);
        message.setText("""
                Xin chào,

                Mã OTP của bạn là: %s

                OTP có hiệu lực trong 5 phút và chỉ sử dụng một lần.
                Không chia sẻ mã này cho người khác.
                """.formatted(otp));
        try {
            mailSender.send(message);
        } catch (MailException e) {
            log.error("Gửi mail thất bại: {}", e.getMessage());
            throw new IllegalStateException("Không gửi được email OTP. Hãy kiểm tra cấu hình SMTP (MAIL_*).", e);
        }
    }
}
