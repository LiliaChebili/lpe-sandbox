package fr.petitemaison.utilisateurs;
import java.time.Instant;
import java.util.List;
import fr.petitemaison.utilisateurs.persistence.ProfilRepository;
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
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class ProfilApiIT {
    static final String ROUTE = "/api/utilisateurs/me";
    static final String VALID = "{\"nomAffiche\":\" Alice \",\"biographie\":\"Passionnée de fantastique\",\"ville\":\" Paris \"}";
    @Autowired MockMvc mvc;
    @Autowired ProfilRepository repository;
    @MockitoBean JwtDecoder decoder;
    @BeforeEach void setup() {
        repository.deleteAll();
        token("alice", "MEMBRE"); token("bob", "MEMBRE"); token("modo", "MODERATEUR"); token("sans-role", "AUTRE");
    }
    void token(String sub, String role) {
        when(decoder.decode(sub)).thenReturn(Jwt.withTokenValue(sub).header("alg", "RS256").subject(sub)
            .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300)).claim("lpe_roles", List.of(role)).build());
    }
    @Test void premierAccesNeCreePasDeDonnees() throws Exception {
        mvc.perform(get(ROUTE).header("Authorization", "Bearer alice")).andExpect(status().isOk())
            .andExpect(jsonPath("$.nomAffiche").value("")).andExpect(jsonPath("$.modifieLe").isEmpty());
        assertThat(repository.count()).isZero();
    }
    @Test void enregistrePuisRelitEtMetAJourSansDoublon() throws Exception {
        mvc.perform(put(ROUTE).header("Authorization", "Bearer alice").contentType(MediaType.APPLICATION_JSON).content(VALID))
            .andExpect(status().isOk()).andExpect(jsonPath("$.nomAffiche").value("Alice"));
        mvc.perform(get(ROUTE).header("Authorization", "Bearer alice")).andExpect(jsonPath("$.ville").value("Paris"))
            .andExpect(jsonPath("$.utilisateurId").doesNotExist());
        mvc.perform(put(ROUTE).header("Authorization", "Bearer alice").contentType(MediaType.APPLICATION_JSON)
            .content("{\"nomAffiche\":\"Alicia\",\"biographie\":\"\",\"ville\":\"\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.biographie").value(""));
        assertThat(repository.count()).isEqualTo(1);
        assertThat(repository.findById("alice").orElseThrow().getNomAffiche()).isEqualTo("Alicia");
    }
    @Test void profilsIsolesEntreDeuxMembres() throws Exception {
        mvc.perform(put(ROUTE).header("Authorization", "Bearer alice").contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isOk());
        mvc.perform(get(ROUTE).header("Authorization", "Bearer bob")).andExpect(jsonPath("$.nomAffiche").value(""));
        mvc.perform(put(ROUTE).header("Authorization", "Bearer bob").contentType(MediaType.APPLICATION_JSON)
            .content(VALID.replace("Alice", "Bob"))).andExpect(status().isOk());
        mvc.perform(get(ROUTE).header("Authorization", "Bearer alice")).andExpect(jsonPath("$.nomAffiche").value("Alice"));
        mvc.perform(get("/api/utilisateurs/alice").header("Authorization", "Bearer bob")).andExpect(status().isForbidden());
        mvc.perform(put("/api/utilisateurs/alice").header("Authorization", "Bearer bob").contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isForbidden());
    }
    @Test void interditLaFalsificationIdentiteEtRole() throws Exception {
        for (String extra : List.of("\"utilisateurId\":\"bob\"", "\"roles\":[\"MODERATEUR\"]", "\"email\":\"fake@example.test\"")) {
            mvc.perform(put(ROUTE).header("Authorization", "Bearer alice").contentType(MediaType.APPLICATION_JSON)
                .content(VALID.substring(0, VALID.length()-1) + "," + extra + "}")).andExpect(status().isBadRequest());
        }
        assertThat(repository.count()).isZero();
    }
    @Test void refuseAnonymeSansRoleEtJetonInvalide() throws Exception {
        mvc.perform(get(ROUTE)).andExpect(status().isUnauthorized());
        mvc.perform(put(ROUTE).contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isUnauthorized());
        for (var method : List.of(get(ROUTE), put(ROUTE).contentType(MediaType.APPLICATION_JSON).content(VALID)))
            mvc.perform(method.header("Authorization", "Bearer sans-role")).andExpect(status().isForbidden());
        when(decoder.decode("invalide")).thenThrow(new BadJwtException("Invalid"));
        mvc.perform(get(ROUTE).header("Authorization", "Bearer invalide")).andExpect(status().isUnauthorized());
    }
    @Test void moderateurAccedeSeulementASonProfil() throws Exception {
        mvc.perform(put(ROUTE).header("Authorization", "Bearer modo").contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isOk());
        assertThat(repository.findById("modo")).isPresent();
        mvc.perform(get("/api/utilisateurs/alice").header("Authorization", "Bearer modo")).andExpect(status().isForbidden());
    }
    @Test void refuseSaisiesInvalidesSansPersister() throws Exception {
        for (String body : List.of("{}", "{", "{\"nomAffiche\":\"  \"}", VALID.replace("Alice", "n".repeat(81)),
                VALID.replace("Passionnée de fantastique", "b".repeat(1001)), VALID.replace("Paris", "v".repeat(101)))) {
            mvc.perform(put(ROUTE).header("Authorization", "Bearer alice").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
        }
        assertThat(repository.count()).isZero();
    }
}
