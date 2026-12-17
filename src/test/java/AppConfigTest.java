import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import static org.junit.jupiter.api.Assertions.*;

class AppConfigTest {

    @Test
    @DisplayName("L'environnement par défaut est 'dev'")
    void defaultEnvironmentIsDev() {
        Map<String, String> env = Map.of("RAPPORTS_CLE", "cle-test");
        AppConfig config = AppConfig.load(env, new Properties());
        assertEquals("dev", config.getEnvironment());
        assertEquals("data/tasks-dev.json", config.getDataPath());
    }

    @Test
    @DisplayName("Le fichier .env à priorité sur les valeurs de l'application par défaut")
    void environmentFileOverridesBaseProperties() {
        Map<String, String> env = new HashMap<>();
        env.put("APP_ENV", "prod");
        env.put("RAPPORTS_CLE", "cle-prod");
        AppConfig config = AppConfig.load(env, new Properties());
        assertEquals("prod", config.getEnvironment());
        assertEquals("/var/lib/taskflow/tasks.json", config.getDataPath());
        assertEquals("https://rapports.taskflow.example/api", config.getReportsUrl());
    }

    @Test
    @DisplayName("Le fichier .env à priorité sur les valeurs d'environnement par défaut")
    void priorityOrderSystemPropertyOverridesEnvAndFiles() {
        Map<String, String> env = new HashMap<>();
        env.put("APP_ENV", "test");
        env.put("RAPPORTS_CLE", "cle-env");
        env.put("RAPPORTS_URL", "https://from-env.example/rapports");
        Properties sysProps = new Properties();
        sysProps.setProperty("rapports.url", "https://from-sysprop.example/rapports");
        sysProps.setProperty("rapports.cle", "cle-sysprop");
        AppConfig config = AppConfig.load(env, sysProps);
        assertEquals("https://from-sysprop.example/rapports", config.getReportsUrl());
        assertEquals("cle-sysprop", config.getReportsKey());
    }

    @Test
    @DisplayName("Erreur lancée quand RAPPORTS_CLE est manquant ou vide")
    void throwsWhenReportsKeyIsMissingOrBlank() {
        assertThrows(IllegalStateException.class, () -> AppConfig.load(Map.of(), new Properties()));
        assertThrows(IllegalStateException.class,
                () -> AppConfig.load(Map.of("RAPPORTS_CLE", "   "), new Properties()));
    }

    @Test
    @DisplayName("Erreur lancée quand la valeur APP_ENV est inconnue")
    void throwsWhenAppEnvIsUnknown() {
        Map<String, String> env = Map.of("APP_ENV", "staging", "RAPPORTS_CLE", "cle-test");
        assertThrows(IllegalArgumentException.class, () -> AppConfig.load(env, new Properties()));
    }
}
