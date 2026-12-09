package fr.petitemaison.utilisateurs.web;
import fr.petitemaison.utilisateurs.application.ProfilService;
import fr.petitemaison.utilisateurs.domain.Profil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;

@RestController @RequestMapping("/api/utilisateurs/me")
public class ProfilController {
    private final ProfilService service;
    public ProfilController(ProfilService service) { this.service = service; }
    public record Modification(@NotBlank @Size(max=80) String nomAffiche,
            @Size(max=1000) String biographie, @Size(max=100) String ville) { }
    public record Vue(String nomAffiche, String biographie, String ville, Instant modifieLe) {
        static Vue of(Profil p) { return new Vue(p.getNomAffiche(), p.getBiographie(), p.getVille(), p.getModifieLe()); }
    }
    @GetMapping
    Vue consulter(@AuthenticationPrincipal Jwt jwt) {
        return service.consulter(jwt.getSubject()).map(Vue::of)
            .orElseGet(() -> new Vue("", "", "", null));
    }
    @PutMapping
    Vue enregistrer(@Valid @RequestBody Modification m, @AuthenticationPrincipal Jwt jwt) {
        return Vue.of(service.enregistrer(jwt.getSubject(), m.nomAffiche(), m.biographie(), m.ville()));
    }
}
