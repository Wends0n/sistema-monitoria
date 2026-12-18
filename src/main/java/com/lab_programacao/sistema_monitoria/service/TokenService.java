package com.lab_programacao.sistema_monitoria.service;

import com.lab_programacao.sistema_monitoria.security.UsuarioAutenticado;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    private static final long DURACAO_SEGUNDOS = 1800;
    private final SecretKey chave;

    public TokenService(@Value("${app.jwt.secret:}") String segredo) {
        byte[] bytes;
        if (segredo == null || segredo.isBlank()) {
            bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
        } else {
            try {
                bytes = Base64.getDecoder().decode(segredo);
            } catch (IllegalArgumentException exception) {
                bytes = segredo.getBytes(StandardCharsets.UTF_8);
            }
        }
        if (bytes.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET deve ter pelo menos 256 bits (32 bytes)");
        }
        this.chave = Keys.hmacShaKeyFor(bytes);
    }

    public String gerarToken(UsuarioAutenticado usuario) {
        Instant agora = Instant.now();
        return Jwts.builder()
                .subject(usuario.getUsername())
                .claim("uid", usuario.getId())
                .claim("credentialVersion", usuario.getVersaoCredencial())
                .issuedAt(java.util.Date.from(agora))
                .expiration(java.util.Date.from(agora.plusSeconds(DURACAO_SEGUNDOS)))
                .signWith(chave)
                .compact();
    }

    public DadosToken validar(String token) {
        var claims = Jwts.parser().verifyWith(chave).build().parseSignedClaims(token).getPayload();
        return new DadosToken(claims.getSubject(), claims.get("uid", Long.class),
                claims.get("credentialVersion", Long.class));
    }

    public long getDuracaoSegundos() {
        return DURACAO_SEGUNDOS;
    }

    public record DadosToken(String email, Long usuarioId, Long versaoCredencial) {
    }
}
