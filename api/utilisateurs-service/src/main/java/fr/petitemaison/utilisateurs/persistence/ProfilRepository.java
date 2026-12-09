package fr.petitemaison.utilisateurs.persistence;
import fr.petitemaison.utilisateurs.domain.Profil;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProfilRepository extends JpaRepository<Profil, String> { }
