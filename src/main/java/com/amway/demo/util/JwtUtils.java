package com.amway.demo.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import lombok.experimental.UtilityClass;

@UtilityClass
public class JwtUtils {

    public static String generateJwt(String privateKey, Map<String, Object> claims)
        throws NoSuchAlgorithmException, InvalidKeySpecException {

        return Jwts.builder()
            .signWith(parsePrivateKey(privateKey, "RSA"))
            .addClaims(claims)
            .setExpiration(Date.from(
                LocalDateTime.now().plusDays(1).atZone(ZoneId.systemDefault()).toInstant()))
            .compact();
    }

    public static PrivateKey parsePrivateKey(String privateKey, String algorithm)
        throws NoSuchAlgorithmException, InvalidKeySpecException {

        byte[] privateBytes = Base64.getDecoder().decode(privateKey);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(algorithm);
        return keyFactory.generatePrivate(keySpec);
    }

    public static Claims parseRS256Jwt(String jwt, String publicKey)
        throws NoSuchAlgorithmException, InvalidKeySpecException {

        jwt = jwt.replace("Bearer ", "");

        return Jwts.parserBuilder()
            .setSigningKey(parsePublicKey(publicKey, "RSA"))
            .build()
            .parseClaimsJws(jwt)
            .getBody();
    }

    public static PublicKey parsePublicKey(String publicKey, String algorithm)
        throws NoSuchAlgorithmException, InvalidKeySpecException {

        byte[] publicBytes = Base64.getDecoder().decode(publicKey);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(algorithm);
        return keyFactory.generatePublic(keySpec);
    }
}
