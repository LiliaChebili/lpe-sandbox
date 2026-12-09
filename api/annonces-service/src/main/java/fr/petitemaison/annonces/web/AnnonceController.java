package fr.petitemaison.annonces.web;
import java.net.URI;
import java.time.Instant;
import java.util.*;
import fr.petitemaison.annonces.application.AnnonceService;
import fr.petitemaison.annonces.domain.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/annonces")
public class AnnonceController {
    private final AnnonceService service;
    public AnnonceController(AnnonceService service) { this.service = service; }
    public record Publication(@NotBlank @Size(max = 120) String titre,
            @NotBlank @Size(max = 3000) String description, @NotNull TypeAnnonce type) { }
    public record Vue(UUID id, String titre, String description, TypeAnnonce type, Instant creeLe) {
        static Vue of(Annonce a) { return new Vue(a.getId(), a.getTitre(), a.getDescription(), a.getType(), a.getCreeLe()); }
    }
    public record Liste(List<Vue> annonces, int page, int totalPages, long total) { }
    @GetMapping
    Liste lister(@RequestParam(required = false) TypeAnnonce type,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int taille) {
        var result = service.lister(type, page, taille);
        return new Liste(result.map(Vue::of).getContent(), page, result.getTotalPages(), result.getTotalElements());
    }
    @PostMapping
    ResponseEntity<Vue> publier(@Valid @RequestBody Publication p, @AuthenticationPrincipal Jwt jwt) {
        var annonce = service.publier(p.titre(), p.description(), p.type(), jwt.getSubject());
        return ResponseEntity.created(URI.create("/api/annonces/" + annonce.getId())).body(Vue.of(annonce));
    }
    @DeleteMapping("/{id}")
    ResponseEntity<Void> retirer(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        service.retirer(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}
