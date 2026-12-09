package fr.petitemaison.utilisateurs;
import fr.petitemaison.utilisateurs.domain.Profil;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class ProfilTest {
    @Test void normaliseLesChampsOptionnels() {
        var p = new Profil("alice", "  Alice  ", null, " Paris ");
        assertThat(p.getNomAffiche()).isEqualTo("Alice");
        assertThat(p.getBiographie()).isEmpty();
        assertThat(p.getVille()).isEqualTo("Paris");
        assertThat(p.getModifieLe()).isNotNull();
    }
    @Test void refuseNomVideEtIdentiteAbsente() {
        assertThatThrownBy(() -> new Profil("alice", "  ", "", "")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Profil(null, "Alice", "", "")).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void respecteLesLimites() {
        assertThatCode(() -> new Profil("alice", "n".repeat(80), "b".repeat(1000), "v".repeat(100))).doesNotThrowAnyException();
        assertThatThrownBy(() -> new Profil("alice", "n".repeat(81), "", "")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Profil("alice", "Alice", "b".repeat(1001), "")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Profil("alice", "Alice", "", "v".repeat(101))).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void modificationInvalideNeChangePasLeProfil() {
        var p = new Profil("alice", "Alice", "Bio", "Paris");
        assertThatThrownBy(() -> p.modifier("Nouveau", "b".repeat(1001), "Lyon")).isInstanceOf(IllegalArgumentException.class);
        assertThat(p.getNomAffiche()).isEqualTo("Alice");
        assertThat(p.getVille()).isEqualTo("Paris");
    }
    @Test void peutEffacerLesChampsOptionnels() {
        var p = new Profil("alice", "Alice", "Bio", "Paris");
        p.modifier("Alice", "", "");
        assertThat(p.getBiographie()).isEmpty(); assertThat(p.getVille()).isEmpty();
    }
}
