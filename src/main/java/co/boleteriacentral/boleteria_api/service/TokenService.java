package co.boleteriacentral.boleteria_api.service;
import co.boleteriacentral.boleteria_api.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
@Service
public class TokenService {
    private final JwtEncoder jwtEncoder;
    private final long minutos;

    public TokenService(JwtEncoder jwtEncoder, @Value("${jwt.minutos}") long minutos) {
        this.jwtEncoder = jwtEncoder;
        this.minutos = minutos;
    }
    public String generar(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()

                .subject(usuario.getCorreo())

                .claim("rol", usuario.getRol().name())
                .issuedAt(ahora)

                .expiresAt(ahora.plus(minutos, ChronoUnit.MINUTES))
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(datos)).getTokenValue();
    }
}
