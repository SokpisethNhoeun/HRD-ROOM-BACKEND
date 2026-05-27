package org.hrdroom.hrdroombackend.utils;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Component
public class JwtHelper {

    @Value("${JWT_SECRET}")
    private String secret;

    public String generateToken(String email){

        NimbusJwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(secret.getBytes(StandardCharsets.UTF_8)));

        JwtClaimsSet claims = JwtClaimsSet.builder()
                                .issuedAt(Instant.now())
                                .expiresAt(Instant.now().plusSeconds(480))
                                .subject(email)
                                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

    }

    public Boolean validateToken(String token){

        try{
            NimbusJwtDecoder decoder = NimbusJwtDecoder
                    .withSecretKey(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"))
                    .build();

            decoder.decode(token);

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String extractEmail(String token){
        try{
            NimbusJwtDecoder decoder = NimbusJwtDecoder
                    .withSecretKey(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"))
                    .build();

            return decoder.decode(token).getSubject();
        }catch (Exception e){
            return null;
        }
    }
}
