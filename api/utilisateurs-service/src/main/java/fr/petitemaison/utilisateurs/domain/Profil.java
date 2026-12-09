package fr.petitemaison.utilisateurs.domain;
import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "profils")
public class Profil {
    @Id @Column(length = 255) private String utilisateurId;
    @Column(nullable = false, length = 80) private String nomAffiche;
    @Column(nullable = false, length = 1000) private String biographie;
    @Column(nullable = false, length = 100) private String ville;
    @Column(nullable = false) private Instant modifieLe;
    @Version private Long version;
    protected Profil() { }
    public Profil(String utilisateurId, String nomAffiche, String biographie, String ville) {
        if (utilisateurId == null || utilisateurId.isBlank() || utilisateurId.length() > 255)
            throw new IllegalArgumentException("Identité invalide.");
        this.utilisateurId = utilisateurId;
        modifier(nomAffiche, biographie, ville);
    }
    public void modifier(String nomAffiche, String biographie, String ville) {
        String nom = texte(nomAffiche, 80);
        if (nom.isBlank()) throw new IllegalArgumentException("Le nom affiché est obligatoire.");
        String bio = texte(biographie, 1000);
        String localisation = texte(ville, 100);
        this.nomAffiche = nom; this.biographie = bio; this.ville = localisation;
        this.modifieLe = Instant.now();
    }
    private static String texte(String value, int max) {
        String result = value == null ? "" : value.strip();
        if (result.length() > max) throw new IllegalArgumentException("Champ trop long.");
        return result;
    }
    public String getNomAffiche() { return nomAffiche; }
    public String getBiographie() { return biographie; }
    public String getVille() { return ville; }
    public Instant getModifieLe() { return modifieLe; }
}
