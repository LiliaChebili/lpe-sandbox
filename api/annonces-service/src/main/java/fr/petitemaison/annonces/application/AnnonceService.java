package fr.petitemaison.annonces.application;
import java.util.UUID;
import fr.petitemaison.annonces.domain.*;
import fr.petitemaison.annonces.persistence.AnnonceRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @Transactional
public class AnnonceService {
    private final AnnonceRepository repository;
    public AnnonceService(AnnonceRepository repository) { this.repository = repository; }
    @Transactional(readOnly = true)
    public Page<Annonce> lister(TypeAnnonce type, int page, int taille) {
        var pagination = PageRequest.of(page, taille, Sort.by(Sort.Direction.DESC, "creeLe", "id"));
        return type == null ? repository.findByRetireLeIsNull(pagination)
                : repository.findByRetireLeIsNullAndType(type, pagination);
    }
    public Annonce publier(String titre, String description, TypeAnnonce type, String membre) {
        return repository.save(new Annonce(titre, description, type, membre));
    }
    public void retirer(UUID id, String moderateur) {
        repository.findById(id).orElseThrow(AnnonceIntrouvable::new).retirer(moderateur);
    }
    public static class AnnonceIntrouvable extends RuntimeException { }
}
