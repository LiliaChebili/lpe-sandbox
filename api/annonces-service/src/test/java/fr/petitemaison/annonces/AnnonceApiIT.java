package fr.petitemaison.annonces;
import java.time.Instant;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.petitemaison.annonces.persistence.AnnonceRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class AnnonceApiIT {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired AnnonceRepository repository;
    @MockitoBean JwtDecoder decoder;
    private static final String VALID = "{\"titre\":\"Dracula\",\"description\":\"Roman en bon état\",\"type\":\"DON\"}";
    @BeforeEach void setup() {
        repository.deleteAll();
        token("membre", "MEMBRE"); token("moderateur", "MODERATEUR"); token("sans-role", "AUTRE");
    }
    private void token(String value, String role) {
        when(decoder.decode(value)).thenReturn(Jwt.withTokenValue(value).header("alg", "RS256")
            .subject(value).issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300))
            .claim("lpe_roles", List.of(role)).build());
    }
    private String publier() throws Exception {
        var result = mvc.perform(post("/api/annonces").header("Authorization", "Bearer membre")
            .contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isCreated()).andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }
    @Test void refuseLesVisiteursEtLesComptesSansRole() throws Exception {
        mvc.perform(get("/api/annonces")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/annonces").contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/annonces").header("Authorization", "Bearer sans-role")).andExpect(status().isForbidden());
        when(decoder.decode("invalide")).thenThrow(new BadJwtException("Invalid"));
        mvc.perform(get("/api/annonces").header("Authorization", "Bearer invalide")).andExpect(status().isUnauthorized());
    }
    @Test void publieListeEtFiltreLesAnnoncesPersistantes() throws Exception {
        publier();
        mvc.perform(get("/api/annonces?type=DON").header("Authorization", "Bearer membre"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
            .andExpect(jsonPath("$.annonces[0].titre").value("Dracula"))
            .andExpect(jsonPath("$.annonces[0].auteurId").doesNotExist());
        mvc.perform(get("/api/annonces?type=TROC").header("Authorization", "Bearer membre")).andExpect(jsonPath("$.total").value(0));
    }
    @Test void seulLeModerateurRetireEtLeRetraitEstPersistant() throws Exception {
        String id = publier();
        mvc.perform(delete("/api/annonces/" + id).header("Authorization", "Bearer membre")).andExpect(status().isForbidden());
        mvc.perform(delete("/api/annonces/" + id).header("Authorization", "Bearer moderateur")).andExpect(status().isNoContent());
        mvc.perform(get("/api/annonces").header("Authorization", "Bearer membre")).andExpect(jsonPath("$.total").value(0));
        mvc.perform(delete("/api/annonces/" + id).header("Authorization", "Bearer moderateur")).andExpect(status().isNoContent());
        org.assertj.core.api.Assertions.assertThat(repository.findById(java.util.UUID.fromString(id)).orElseThrow().getRetirePar()).isEqualTo("moderateur");
    }
    @Test void paginationSansDoublonsEtPagesVides() throws Exception {
        publier(); publier(); publier();
        var first = mvc.perform(get("/api/annonces?taille=2&page=0").header("Authorization", "Bearer membre"))
            .andExpect(jsonPath("$.total").value(3)).andExpect(jsonPath("$.totalPages").value(2))
            .andExpect(jsonPath("$.annonces.length()").value(2)).andReturn();
        var second = mvc.perform(get("/api/annonces?taille=2&page=1").header("Authorization", "Bearer membre"))
            .andExpect(jsonPath("$.annonces.length()").value(1)).andReturn();
        var id = json.readTree(second.getResponse().getContentAsString()).at("/annonces/0/id").asText();
        org.assertj.core.api.Assertions.assertThat(first.getResponse().getContentAsString()).doesNotContain(id);
        mvc.perform(get("/api/annonces?page=99").header("Authorization", "Bearer membre")).andExpect(jsonPath("$.annonces.length()").value(0));
    }
    @Test void refuseDescriptionTropLongueTypeNullEtJsonMalforme() throws Exception {
        for (String body : List.of(VALID.replace("Roman en bon état", "x".repeat(3001)), VALID.replace("\"DON\"", "null"), "{"))
            mvc.perform(post("/api/annonces").header("Authorization", "Bearer membre").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
        org.assertj.core.api.Assertions.assertThat(repository.count()).isZero();
    }
    @Test void refuseRetraitAnonymeEtIdentifiantMalforme() throws Exception {
        String id = publier();
        mvc.perform(delete("/api/annonces/" + id)).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/annonces/pas-un-uuid").header("Authorization", "Bearer moderateur")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/annonces").header("Authorization", "Bearer membre")).andExpect(jsonPath("$.total").value(1));
    }
    @Test void auteurProvientDuJetonEtPasDuCorps() throws Exception {
        mvc.perform(post("/api/annonces").header("Authorization", "Bearer membre").contentType(MediaType.APPLICATION_JSON)
            .content(VALID.replace("}", ",\"auteurId\":\"intrus\"}"))).andExpect(status().isCreated());
        var auteur = repository.findAll().get(0);
        var field = auteur.getClass().getDeclaredField("auteurId"); field.setAccessible(true);
        org.assertj.core.api.Assertions.assertThat(field.get(auteur)).isEqualTo("membre");
    }
    @Test void refuseLesDonneesInvalidesEtLaPaginationAbusive() throws Exception {
        for (String body : List.of("{}", VALID.replace("Dracula", "  "), VALID.replace("DON", "VENTE"), VALID.replace("Dracula", "x".repeat(121))))
            mvc.perform(post("/api/annonces").header("Authorization", "Bearer membre").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
        mvc.perform(get("/api/annonces?taille=10000").header("Authorization", "Bearer membre")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/annonces?page=-1").header("Authorization", "Bearer membre")).andExpect(status().isBadRequest());
        mvc.perform(delete("/api/annonces/00000000-0000-0000-0000-000000000000").header("Authorization", "Bearer moderateur")).andExpect(status().isNotFound());
    }
}
