package com.salita.cooperativa.backend.seguridad.infrastructure.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey claveFirma;
    private final long duracionMilisegundos;

    public JwtService(
            @Value("${app.security.jwt.secret}") String secretoBase64,
            @Value("${app.security.jwt.expiration-minutes:60}") long minutos
    ) {

        if (secretoBase64 == null || secretoBase64.isBlank()) {
            throw new IllegalStateException(
                    "No se configuro el secreto JWT"
            );
        }

        if (minutos <= 0) {
            throw new IllegalStateException(
                    "La duracion del token JWT debe ser positiva"
            );
        }

        byte[] clave = Decoders.BASE64.decode(secretoBase64);

        if (clave.length < 32) {
            throw new IllegalStateException(
                    "El secreto JWT debe contener al menos 32 bytes"
            );
        }

        this.claveFirma = Keys.hmacShaKeyFor(clave);
        this.duracionMilisegundos = minutos * 60 * 1000;
    }

    public String generarToken(UserDetails usuario) {

        Date ahora = new Date();

        Date expiracion = new Date(
                ahora.getTime() + duracionMilisegundos
        );

        return Jwts.builder()
                .subject(usuario.getUsername())
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(claveFirma)
                .compact();
    }

    public String extraerNombreUsuario(String token) {

        return extraerClaims(token).getSubject();
    }

    public boolean esValido(String token, UserDetails usuario) {

        try {
            Claims claims = extraerClaims(token);

            return claims.getSubject().equals(usuario.getUsername())
                    && claims.getExpiration().after(new Date())
                    && usuario.isEnabled();

        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public long getDuracionSegundos() {
        return duracionMilisegundos / 1000;
    }

    private Claims extraerClaims(String token) {

        return Jwts.parser()
                .verifyWith(claveFirma)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
