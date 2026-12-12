package fr.univ.events.auth;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
@Configuration public class AuthConfig {
 @Bean SecretKey key(@Value("${security.jwt.secret}") String secret) { return new SecretKeySpec(Base64.getDecoder().decode(secret), "HmacSHA256"); }
 @Bean JwtEncoder encoder(SecretKey key) { return new NimbusJwtEncoder(new ImmutableSecret<>(key)); }
 @Bean JwtDecoder decoder(SecretKey key) { return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build(); }
 @Bean SecurityFilterChain security(HttpSecurity http) throws Exception { return http.csrf(AbstractHttpConfigurer::disable).authorizeHttpRequests(a -> a.requestMatchers("/api/auth/token", "/actuator/health", "/error").permitAll().anyRequest().authenticated()).oauth2ResourceServer(o -> o.jwt(j -> {})).build(); }
}
