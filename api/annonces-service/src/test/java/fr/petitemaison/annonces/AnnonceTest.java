package fr.petitemaison.annonces;
import fr.petitemaison.annonces.domain.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class AnnonceTest {
    @Test void refuseUneAnnonceIncomplete() {
        assertThatThrownBy(() -> new Annonce("  ", "Livre", TypeAnnonce.DON, "membre")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Annonce("Livre", " ", TypeAnnonce.DON, "membre")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Annonce("Livre", "Description", null, "membre")).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void normaliseLesTextesEtRespecteLesLimites() {
        var a = new Annonce("  Dracula  ", "  Roman  ", TypeAnnonce.TROC, "membre");
        assertThat(a.getTitre()).isEqualTo("Dracula");
        assertThat(a.getDescription()).isEqualTo("Roman");
        assertThatThrownBy(() -> new Annonce("x".repeat(121), "Livre", TypeAnnonce.DON, "membre")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Annonce("Livre", "x".repeat(3001), TypeAnnonce.DON, "membre")).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void conserveLePremierRetraitPourAudit() {
        var a = new Annonce("Dracula", "Roman", TypeAnnonce.DON, "membre");
        a.retirer("moderateur-1"); var date = a.getRetireLe(); a.retirer("moderateur-2");
        assertThat(a.getRetireLe()).isEqualTo(date);
        assertThat(a.getRetirePar()).isEqualTo("moderateur-1");
    }
}
