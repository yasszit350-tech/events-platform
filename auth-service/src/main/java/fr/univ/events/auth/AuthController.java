package fr.univ.events.auth;
import java.time.Instant;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/auth") public class AuthController {
 private final JwtEncoder encoder;
 @Value("${app.auth.username}") String username;
 @Value("${app.auth.password}") String password;
 public AuthController(JwtEncoder encoder) { this.encoder = encoder; }
 public record LoginRequest(String username, String password) {}
 @PostMapping("/token") public Map<String,Object> token(@RequestBody LoginRequest request) {
   if (!username.equals(request.username()) || !password.equals(request.password())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants invalides");
   Instant now = Instant.now(); JwtClaimsSet claims = JwtClaimsSet.builder().issuer("events-auth").subject(username).issuedAt(now).expiresAt(now.plusSeconds(3600)).claim("scope", "api").build();
   String token = encoder.encode(JwtEncoderParameters.from(org.springframework.security.oauth2.jwt.JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
   return Map.of("accessToken", token, "tokenType", "Bearer", "expiresIn", 3600);
 }
}
