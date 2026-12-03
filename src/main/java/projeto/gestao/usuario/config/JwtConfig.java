package projeto.gestao.usuario.config;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

@Configuration
public class JwtConfig {

	 @Value("${jwt.secret}")
	    private String segredo;

	    @Bean
	    public JwtDecoder jwtDecoder() {

	        SecretKey chave = new SecretKeySpec(
	            segredo.getBytes(StandardCharsets.UTF_8),
	            "HmacSHA256"
	        );

	        return NimbusJwtDecoder
	            .withSecretKey(chave)
	            .macAlgorithm(MacAlgorithm.HS256)
	            .build();
	    }
}