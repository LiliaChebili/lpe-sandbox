package fr.petitemaison.utilisateurs;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import com.sun.net.httpserver.HttpServer;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.*;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Décodeur réel avec un serveur JWKS local ; ne remplace pas un essai Keycloak. */
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class SecurityJwtIT {
    static final RSAKey KEY;
    static final HttpServer JWKS;
    static final String ISSUER = "https://identity.example.test/realms/lpe";
    static {
        try {
            KEY = new RSAKeyGenerator(2048).keyID("test-key").generate();
            JWKS = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            JWKS.createContext("/certs", exchange -> {
                byte[] body = new JWKSet(KEY.toPublicJWK()).toString().getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                try (var output = exchange.getResponseBody()) { output.write(body); }
            });
            JWKS.start();
        } catch (Exception e) { throw new ExceptionInInitializerError(e); }
    }
    @DynamicPropertySource static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", () -> ISSUER);
        registry.add("spring.security.oauth2.resourceserver.jwt.jwk-set-uri", () -> "http://127.0.0.1:" + JWKS.getAddress().getPort() + "/certs");
    }
    @AfterAll static void stop() { JWKS.stop(0); }
    @Autowired MockMvc mvc;

    private String signed(RSAKey key, String issuer, String audience, Instant expires) throws Exception {
        var claims = new JWTClaimsSet.Builder().subject("membre").issuer(issuer).audience(audience)
            .issueTime(Date.from(Instant.now().minusSeconds(600))).expirationTime(Date.from(expires))
            .claim("lpe_roles", List.of("MEMBRE")).build();
        var jwt = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256).keyID("test-key").build(), claims);
        jwt.sign(new RSASSASigner(key)); return jwt.serialize();
    }
    private void expect(String token, int expected) throws Exception {
        mvc.perform(get("/api/utilisateurs/me").header("Authorization", "Bearer " + token)).andExpect(status().is(expected));
    }
    @Test void accepteUnJetonSigneValide() throws Exception {
        expect(signed(KEY, ISSUER, "lpe-api", Instant.now().plusSeconds(300)), 200);
    }
    @Test void refuseUneAutreAudience() throws Exception {
        expect(signed(KEY, ISSUER, "autre-api", Instant.now().plusSeconds(300)), 401);
    }
    @Test void refuseUnAutreEmetteur() throws Exception {
        expect(signed(KEY, "https://intrus.example.test", "lpe-api", Instant.now().plusSeconds(300)), 401);
    }
    @Test void refuseUnJetonExpire() throws Exception {
        expect(signed(KEY, ISSUER, "lpe-api", Instant.now().minusSeconds(120)), 401);
    }
    @Test void refuseUneFausseSignature() throws Exception {
        expect(signed(new RSAKeyGenerator(2048).generate(), ISSUER, "lpe-api", Instant.now().plusSeconds(300)), 401);
    }
}
