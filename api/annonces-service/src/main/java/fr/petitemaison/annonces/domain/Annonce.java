package fr.petitemaison.annonces.domain;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.*;

@Entity
@Table(name = "annonces")
public class Annonce {
    @Id private UUID id;
    @Column(nullable = false, length = 120) private String titre;
    @Column(nullable = false, length = 3000) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 4) private TypeAnnonce type;
    @Column(nullable = false, length = 255) private String auteurId;
    @Column(nullable = false) private Instant creeLe;
    private Instant retireLe;
    @Column(length = 255) private String retirePar;
    @Version private long version;

    protected Annonce() { }
    public Annonce(String titre, String description, TypeAnnonce type, String auteurId) {
        this.titre = texte(titre, 120, "Le titre");
        this.description = texte(description, 3000, "La description");
        if (type == null) throw new IllegalArgumentException("Le type est obligatoire.");
        this.auteurId = texte(auteurId, 255, "Le membre");
        this.type = type;
        this.id = UUID.randomUUID();
        this.creeLe = Instant.now();
    }
    private static String texte(String value, int max, String champ) {
        if (value == null || value.isBlank() || value.strip().length() > max)
            throw new IllegalArgumentException(champ + " est obligatoire et limité à " + max + " caractères.");
        return value.strip();
    }
    public void retirer(String moderateurId) {
        String acteur = texte(moderateurId, 255, "Le modérateur");
        if (retireLe == null) { retireLe = Instant.now(); retirePar = acteur; }
    }
    public UUID getId() { return id; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public TypeAnnonce getType() { return type; }
    public Instant getCreeLe() { return creeLe; }
    public Instant getRetireLe() { return retireLe; }
    public String getRetirePar() { return retirePar; }
}
