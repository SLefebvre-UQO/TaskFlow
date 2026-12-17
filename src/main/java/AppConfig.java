import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public class AppConfig {

    public static final Set<String> VALID_ENVS = Set.of("dev", "test", "prod");

    private final String environment;
    private final String dataPath;
    private final String exportsPath;
    private final String reportsUrl;
    private final String reportsKey;

    private AppConfig(String environment, String dataPath, String exportsPath, String reportsUrl, String reportsKey) {
        this.environment = environment;
        this.dataPath = dataPath;
        this.exportsPath = exportsPath;
        this.reportsUrl = reportsUrl;
        this.reportsKey = reportsKey;
    }

    public static AppConfig load() {
        return load(System.getenv(), System.getProperties());
    }

    public static AppConfig load(Map<String, String> env, Properties systemProps) {
        String appEnv = resolveValue("APP_ENV", "app.env", env, systemProps, null, null);
        if (appEnv == null || appEnv.isBlank()) {
            appEnv = "dev";
        } else {
            appEnv = appEnv.trim().toLowerCase();
        }

        if (!VALID_ENVS.contains(appEnv)) {
            throw new IllegalArgumentException(
                    "Environnement APP_ENV inconnu : '" + appEnv + "'. Valeurs autorisées : dev, test, prod.");
        }

        Properties baseProps = loadPropertiesFile("application.properties");
        Properties envProps = loadPropertiesFile("application-" + appEnv + ".properties");

        String dataPath = resolveValue("TASKFLOW_DONNEES", "taskflow.donnees", env, systemProps, envProps, baseProps);
        String exportsPath = resolveValue("TASKFLOW_EXPORTS", "taskflow.exports", env, systemProps, envProps, baseProps);
        String reportsUrl = resolveValue("RAPPORTS_URL", "rapports.url", env, systemProps, envProps, baseProps);
        String reportsKey = resolveValue("RAPPORTS_CLE", "rapports.cle", env, systemProps, envProps, baseProps);

        if (reportsKey == null || reportsKey.isBlank()) {
            throw new IllegalStateException(
                    "Configuration invalide : le secret obligatoire 'rapports.cle' (variable RAPPORTS_CLE ou -Drapports.cle) est absent ou vide.");
        }

        return new AppConfig(appEnv, dataPath, exportsPath, reportsUrl, reportsKey);
    }

    private static String resolveValue(
            String envKey,
            String propKey,
            Map<String, String> env,
            Properties systemProps,
            Properties envProps,
            Properties baseProps) {
        if (systemProps != null) {
            String sysVal = systemProps.getProperty(propKey);
            if (sysVal != null && !sysVal.isBlank()) {
                return sysVal.trim();
            }
        }
        if (env != null) {
            String envVal = env.get(envKey);
            if (envVal != null && !envVal.isBlank()) {
                return envVal.trim();
            }
        }
        if (envProps != null) {
            String fileEnvVal = envProps.getProperty(propKey);
            if (fileEnvVal != null && !fileEnvVal.isBlank()) {
                return fileEnvVal.trim();
            }
        }
        if (baseProps != null) {
            String fileBaseVal = baseProps.getProperty(propKey);
            if (fileBaseVal != null && !fileBaseVal.isBlank()) {
                return fileBaseVal.trim();
            }
        }
        return null;
    }

    private static Properties loadPropertiesFile(String fileName) {
        Properties props = new Properties();
        try (InputStream is = AppConfig.class.getClassLoader().getResourceAsStream(fileName)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire le fichier de configuration : " + fileName, e);
        }
        return props;
    }

    public String getEnvironment() {
        return environment;
    }

    public String getDataPath() {
        return dataPath;
    }

    public String getExportsPath() {
        return exportsPath;
    }

    public String getReportsUrl() {
        return reportsUrl;
    }

    public String getReportsKey() {
        return reportsKey;
    }
}
