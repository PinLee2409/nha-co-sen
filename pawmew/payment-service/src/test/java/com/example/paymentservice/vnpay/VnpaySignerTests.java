package com.example.paymentservice.vnpay;

import org.junit.jupiter.api.Test;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class VnpaySignerTests {

    private final VnpaySigner signer = new VnpaySigner("test-secret");

    public static Map<String, String> parse(String query) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            fields.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
        }
        return fields;
    }

    @Test
    void signedFieldsVerifyAndTamperingBreaksIt() {
        Map<String, String> fields = Map.of("vnp_Amount", "15000000", "vnp_TxnRef", "PMABC123", "vnp_OrderInfo", "Thanh toan don");

        Map<String, String> received = parse(signer.signedQuery(fields));

        assertTrue(signer.verify(received));
        received.put("vnp_Amount", "100");
        assertFalse(signer.verify(received));
    }

    @Test
    void signatureFromAnotherSecretIsRejected() {
        Map<String, String> received = parse(new VnpaySigner("other-secret").signedQuery(Map.of("vnp_TxnRef", "PM1")));

        assertFalse(signer.verify(received));
    }

    @Test
    void missingSignatureIsRejected() {
        assertFalse(signer.verify(Map.of("vnp_TxnRef", "PM1")));
    }

    @Test
    void hashTypeFieldIsNotPartOfTheSignature() {
        Map<String, String> received = parse(signer.signedQuery(Map.of("vnp_TxnRef", "PM1")));
        received.put(VnpaySigner.HASH_TYPE, "HmacSHA512");

        assertTrue(signer.verify(received));
    }
}
