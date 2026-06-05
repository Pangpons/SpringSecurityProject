package com.pangpons.springsecurityproject;

import io.jsonwebtoken.Jwts;
import jakarta.xml.bind.DatatypeConverter;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;

public class GenerateSecretKeyTest {

    @Test
    void generateSecretKey() {
        SecretKey secretKey = Jwts.SIG.HS256.key().build();
        String datatypeString = DatatypeConverter.printHexBinary(secretKey.getEncoded());
        System.out.println(datatypeString);
    }
}
