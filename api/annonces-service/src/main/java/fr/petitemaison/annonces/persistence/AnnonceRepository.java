package fr.petitemaison.annonces.persistence;
import java.util.UUID;
import fr.petitemaison.annonces.domain.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnnonceRepository extends JpaRepository<Annonce, UUID> {
    Page<Annonce> findByRetireLeIsNull(Pageable pageable);
    Page<Annonce> findByRetireLeIsNullAndType(TypeAnnonce type, Pageable pageable);
}
