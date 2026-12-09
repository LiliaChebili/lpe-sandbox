package fr.petitemaison;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ModerationDemoTest {
    private static final String ROUTE = "/api/demo/moderation";

    @Autowired MockMvc mvc;
    @MockitoBean JwtDecoder decoder;

    @Test
    void anonymousUserIsUnauthorized() throws Exception {
        mvc.perform(get(ROUTE)).andExpect(status().isUnauthorized());
    }

    @Test
    void memberIsForbidden() throws Exception {
        givenTokenWithRole("MEMBRE");
        mvc.perform(get(ROUTE).header("Authorization", "Bearer demo"))
            .andExpect(status().isForbidden());
    }

    @Test
    void moderatorIsAllowed() throws Exception {
        givenTokenWithRole("MODERATEUR");
        mvc.perform(get(ROUTE).header("Authorization", "Bearer demo"))
            .andExpect(status().isNoContent());
    }

    private void givenTokenWithRole(String role) {
        var now = Instant.now();
        when(decoder.decode("demo")).thenReturn(Jwt.withTokenValue("demo")
            .header("alg", "RS256")
            .subject("demo-user")
            .issuedAt(now)
            .expiresAt(now.plusSeconds(60))
            .claim("lpe_roles", List.of(role))
            .build());
    }
}