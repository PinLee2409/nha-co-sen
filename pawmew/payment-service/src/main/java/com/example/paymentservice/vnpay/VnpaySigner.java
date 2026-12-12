package com.example.paymentservice.vnpay;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Chữ ký của VNPay (API 2.1.0): các trường vnp_ sắp theo tên, tên và giá trị URL-encode, nối thành query string,
 * rồi HMAC-SHA512 với hash secret của merchant, dạng hex. Link thanh toán mang đúng query string đó kèm
 * vnp_SecureHash; kết quả VNPay trả về được kiểm theo cùng cách, bỏ các trường hash ra.
 */
public final class VnpaySigner {

    public static final String HASH = "vnp_SecureHash";
    public static final String HASH_TYPE = "vnp_SecureHashType";

    private final byte[] secret;

    public VnpaySigner(String hashSecret) {
        this.secret = hashSecret.getBytes(StandardCharsets.UTF_8);
    }

    /** Query string cần gửi, đã kèm chữ ký. */
    public String signedQuery(Map<String, String> fields) {
        String query = canonical(fields);
        return query + "&" + HASH + "=" + sign(query);
    }

    /** Các trường VNPay gửi về có chữ ký hợp lệ không. */
    public boolean verify(Map<String, String> fields) {
        String given = fields.get(HASH);
        if (given == null || given.isBlank()) {
            return false;
        }
        Map<String, String> unsigned = new TreeMap<>(fields);
        unsigned.remove(HASH);
        unsigned.remove(HASH_TYPE);
        byte[] expected = sign(canonical(unsigned)).getBytes(StandardCharsets.US_ASCII);
        byte[] actual = given.toLowerCase().getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(expected, actual);
    }

    String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(secret, "HmacSHA512"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException | InvalidKeyException ex) {
            throw new IllegalStateException("Máy không có HMAC-SHA512", ex);
        }
    }

    // Đã sắp xếp, bỏ giá trị rỗng, như mẫu của VNPay
    static String canonical(Map<String, String> fields) {
        return new TreeMap<>(fields).entrySet().stream()
                .filter(field -> field.getValue() != null && !field.getValue().isEmpty())
                .map(field -> encode(field.getKey()) + "=" + encode(field.getValue()))
                .collect(Collectors.joining("&"));
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.US_ASCII);
    }
}
