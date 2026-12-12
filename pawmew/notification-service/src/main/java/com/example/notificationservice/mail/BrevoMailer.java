package com.example.notificationservice.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.HtmlUtils;

import java.time.Duration;
import java.util.List;
import java.util.Map;

// Gửi email giao dịch qua Brevo. Chưa có API key thì chỉ ghi log, không gửi.
@Component
public class BrevoMailer {

    private static final Logger log = LoggerFactory.getLogger(BrevoMailer.class);

    private final RestClient http;
    private final String apiKey;
    private final String senderEmail;
    private final String senderName;
    private final String siteUrl;

    public BrevoMailer(@Value("${brevo.url}") String url,
                       @Value("${brevo.api-key:}") String apiKey,
                       @Value("${mail.sender-email:}") String senderEmail,
                       @Value("${mail.sender-name}") String senderName,
                       @Value("${site-url}") String siteUrl) {
        var timeouts = new org.springframework.http.client.SimpleClientHttpRequestFactory();
        timeouts.setConnectTimeout(Duration.ofSeconds(5));
        timeouts.setReadTimeout(Duration.ofSeconds(15));
        this.http = RestClient.builder().baseUrl(url).requestFactory(timeouts).build();
        this.apiKey = apiKey;
        this.senderEmail = senderEmail;
        this.senderName = senderName;
        this.siteUrl = siteUrl;
    }

    /** Trả về true nếu Brevo nhận thư. Không bao giờ ném lỗi: thông báo trên chuông không phụ thuộc email. */
    public boolean send(String toEmail, String toName, String subject, String message) {
        if (apiKey.isBlank() || senderEmail.isBlank()) {
            log.info("Chưa cấu hình Brevo, bỏ qua email '{}'", subject);
            return false;
        }
        try {
            http.post()
                    .header("api-key", apiKey)
                    .body(Map.of(
                            "sender", Map.of("name", senderName, "email", senderEmail),
                            "to", List.of(Map.of("email", toEmail, "name", toName == null ? toEmail : toName)),
                            "subject", subject,
                            "htmlContent", html(subject, message)))
                    .retrieve().toBodilessEntity();
            return true;
        } catch (RuntimeException ex) {
            log.warn("Brevo không nhận email '{}': {}", subject, ex.getMessage());
            return false;
        }
    }

    private String html(String title, String message) {
        return "<div style=\"font-family:Arial,sans-serif;max-width:480px;margin:auto;color:#222\">"
                + "<h2 style=\"margin:0 0 12px\">" + HtmlUtils.htmlEscape(title, "UTF-8") + "</h2>"
                + "<p style=\"line-height:1.5\">" + HtmlUtils.htmlEscape(message, "UTF-8") + "</p>"
                + "<p><a href=\"" + HtmlUtils.htmlEscape(siteUrl) + "/bookings\" "
                + "style=\"display:inline-block;padding:10px 18px;background:#222;color:#fff;border-radius:8px;"
                + "text-decoration:none\">Xem lịch của tôi</a></p>"
                + "<p style=\"color:#888;font-size:12px\">PawMew</p></div>";
    }
}
