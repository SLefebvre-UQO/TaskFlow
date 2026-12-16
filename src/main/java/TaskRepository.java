import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TaskRepository {

    private static final Logger logger = LoggerFactory.getLogger(TaskRepository.class);

    public static final String JSON_FILE = "data/tasks.json";

    private final String filePath;
    private final Gson gson;

    public TaskRepository() {
        this(defaultFilePath());
    }

    public TaskRepository(String filePath) {
        this.filePath = filePath;
        this.gson = createGson();
    }

    private static String defaultFilePath() {
        String path = System.getenv("TASKFLOW_DONNEES");
        return path == null || path.isBlank() ? JSON_FILE : path;
    }

    private Gson createGson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .serializeNulls()
                .registerTypeAdapter(LocalDate.class,
                        (JsonSerializer<LocalDate>) (src, typeOfSrc, context) -> src == null ? null
                                : new JsonPrimitive(src.toString()))
                .registerTypeAdapter(LocalDate.class,
                        (JsonDeserializer<LocalDate>) (jsonElement, typeOfT, context) -> jsonElement == null ? null
                                : LocalDate.parse(jsonElement.getAsString()))
                .create();
    }

    public String getFilePath() {
        return filePath;
    }

    public boolean fileExists() {
        Path path = Paths.get(filePath);
        return Files.exists(path);
    }

    public List<Task> loadTasks() throws IOException {
        logger.debug("Chargement des tâches depuis le fichier {}", filePath);
        try {
            String json = new String(
                    Files.readAllBytes(Paths.get(filePath)),
                    StandardCharsets.UTF_8);

            Task[] taskArray = gson.fromJson(json, Task[].class);
            if (taskArray == null) {
                logger.info("Fichier {} vide ou sans tâches, retour d'une liste vide", filePath);
                return new ArrayList<>();
            }
            List<Task> loadedTasks = new ArrayList<>(Arrays.asList(taskArray));
            logger.info("{} tâche(s) chargée(s) depuis {}", loadedTasks.size(), filePath);
            return loadedTasks;
        } catch (IOException e) {
            logger.error("Erreur lors de la lecture du fichier de tâches {}", filePath, e);
            throw e;
        }
    }

    public void saveTasks(List<Task> tasks) throws IOException {
        ensureParentDirectoryExists();
        int count = (tasks == null) ? 0 : tasks.size();
        logger.debug("Sauvegarde de {} tâche(s) dans {}", count, filePath);
        try {
            String json = gson.toJson(tasks);
            Files.write(
                    Paths.get(filePath),
                    json.getBytes(StandardCharsets.UTF_8));
            logger.info("{} tâche(s) sauvegardée(s) dans {}", count, filePath);
        } catch (IOException e) {
            logger.error("Erreur lors de l'écriture dans le fichier de tâches {}", filePath, e);
            throw e;
        }
    }

    private void ensureParentDirectoryExists() throws IOException {
        Path path = Paths.get(filePath);
        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
            logger.info("Répertoire parent créé : {}", parent);
        }
    }
}