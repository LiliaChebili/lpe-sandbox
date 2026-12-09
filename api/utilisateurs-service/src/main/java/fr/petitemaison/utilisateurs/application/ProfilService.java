package fr.petitemaison.utilisateurs.application;
import fr.petitemaison.utilisateurs.domain.Profil;
import fr.petitemaison.utilisateurs.persistence.ProfilRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service @Transactional
public class ProfilService {
    private final ProfilRepository repository;
    public ProfilService(ProfilRepository repository) { this.repository = repository; }
    @Transactional(readOnly = true)
    public Optional<Profil> consulter(String utilisateurId) { return repository.findById(utilisateurId); }
    public Profil enregistrer(String utilisateurId, String nom, String bio, String ville) {
        var existing = repository.findById(utilisateurId);
        if (existing.isEmpty()) return repository.save(new Profil(utilisateurId, nom, bio, ville));
        var profil = existing.get();
        profil.modifier(nom, bio, ville);
        return profil;
    }
}
