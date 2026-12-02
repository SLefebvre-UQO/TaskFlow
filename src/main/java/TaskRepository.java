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

public class TaskRepository {

    public static final String DEFAULT_DATA_FILE = "data/tasks.json";

    private final Path filePath;
    private final Gson gson;

    public TaskRepository() {
        this(DEFAULT_DATA_FILE);
    }

    public TaskRepository(String filePath) {
        this.filePath = Paths.get(filePath);
        this.gson = createGson();
    }

    private Gson createGson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .serializeNulls()
                .registerTypeAdapter(LocalDate.class,
                        (JsonSerializer<LocalDate>) (src, typeOfSrc, context) ->
                                src == null ? null : new JsonPrimitive(src.toString()))
                .registerTypeAdapter(LocalDate.class,
                        (JsonDeserializer<LocalDate>) (jsonElement, typeOfT, context) ->
                                (jsonElement == null || jsonElement.isJsonNull())
                                        ? null
                                        : LocalDate.parse(jsonElement.getAsString()))
                .create();
    }

    public boolean fileExists() {
        return Files.exists(filePath);
    }

    public String getFilePath() {
        return filePath.toString().replace('\\', '/');
    }

    public List<Task> loadTasks() throws IOException {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        String json = Files.readString(filePath, StandardCharsets.UTF_8).trim();
        if (json.isEmpty()) {
            return new ArrayList<>();
        }
        Task[] taskArray = gson.fromJson(json, Task[].class);
        if (taskArray == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(taskArray));
    }

    public void saveTasks(List<Task> tasks) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        List<Task> toSave = (tasks != null) ? tasks : new ArrayList<>();
        String json = gson.toJson(toSave);
        Files.writeString(filePath, json, StandardCharsets.UTF_8);
    }
}