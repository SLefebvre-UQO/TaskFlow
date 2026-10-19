import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import com.google.gson.*;

public class TaskManager {
  private static final String JSON_FILE = "data/tasks.json";
  private List<Task> tasks;
  private int nextId;

  public TaskManager() {
    this.nextId = 1; // Les identifiants commencent à 1
    this.tasks = generateTaskList();
  }

  // Génère une liste de tâches en chargeant le contenu du fichier JSON. Si le
  // fichier n'existe pas, retourne une liste vide.
  private List<Task> generateTaskList() {
    if (fileExists(JSON_FILE)) {
      try {
        System.out.println("\nChargement du fichier de données...");
        String json = new String(Files.readAllBytes(Paths.get(JSON_FILE)), StandardCharsets.UTF_8);
        Gson gson = new Gson();
        Task[] taskArray = gson.fromJson(json, Task[].class);
        List<Task> taskList = new ArrayList<>();
        if (taskArray != null) {
          for (Task task : taskArray) {
            taskList.add(task);
            // Met à jour nextId pour éviter les doublons d'identifiants
            if (task.getId() >= nextId) {
              nextId = task.getId() + 1;
            }
          }
        }
        System.out.println(taskList.size() + " tâche" + (taskList.size() != 1 ? "s" : "") + " chargée"
            + (taskList.size() != 1 ? "s" : "")
            + " avec succès.\n");
        return taskList;
      }
      // } catch (IOException e) {
      // System.out.println("\nErreur lors de la lecture du fichier JSON : " +
      // e.getMessage());
      // } catch (JsonSyntaxException e) {
      // System.out.println("\nErreur de syntaxe JSON : " + e.getMessage());
      // }
      catch (Exception e) {
        System.out.println("\nerreur");
      }

    }
    System.out.println("\nAucun fichier de données trouvé.\nL'application démarre avec une liste vide.");
    return new ArrayList<>();
  }

  // Ajoute une nouvelle tâche avec un identifiant unique et le statut "À faire".
  public void addTask(String title, Task.Priority priority, LocalDate dueDate) {
    // Validation supplémentaire de sécurité pour le titre
    if (title == null || title.trim().isEmpty()) {
      System.out.println("\nErreur : Le titre est obligatoire.");
      return;
    }

    // Création de la tâche (ID automatique, statut par défaut "À faire")
    Task newTask = new Task(nextId, title, priority, dueDate);
    tasks.add(newTask);

    System.out.println("\nSuccès : Tâche ajoutée avec l'identifiant " + nextId);
    nextId++; // Incrémente l'identifiant pour la prochaine tâche
  }

  // Retourne la liste de toutes les tâches gérées.
  public List<Task> getTasks() {
    return tasks;
  }

  // Sauvegarde les tâches dans un fichier
  public void saveTasks() {
    System.out.println("\nSAUVEGARDE DES DONNÉES");

    Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls().create();
    String json = gson.toJson(tasks);

    if (!saveToFile(json, JSON_FILE)) {
      return;
    }

  }

  // Vérifie si le fichier spécifié existe.
  private boolean fileExists(String filename) {
    Path path = Paths.get(filename);
    return Files.exists(path);
  }

  // Vérifie si le répertoire parent du fichier existe, sinon le crée.
  private boolean ensureParentDirectoryExists(String filename) {
    Path path = Paths.get(filename);
    if (!Files.exists(path.getParent())) {
      try {
        Files.createDirectories(path.getParent());
      } catch (IOException e) {
        System.out.println("\nErreur lors de la création du répertoire : " + e.getMessage());
        return false;
      }
    }
    return true;
  }

  // Sauvegarde le contenu dans un fichier spécifié.
  private boolean saveToFile(String content, String filename) {
    try {
      if (!ensureParentDirectoryExists(filename)) {
        return false;
      }
      Files.write(Paths.get(filename), content.getBytes(StandardCharsets.UTF_8));
      System.out.println(
          "\nSauvegarde réussie : " + tasks.size() + " tâche" + (tasks.size() != 1 ? "s" : "") + " enregistrée"
              + (tasks.size() != 1 ? "s" : "") + ".");
      return true;
    } catch (IOException e) {
      System.out.println("\nErreur lors de la sauvegarde : " + e.getMessage());
      return false;
    }
  }

    // Modifie la priorité d'une tâche à partir de son identifiant.
  public boolean updateTaskPriority(int id, Task.Priority priority) {
    if (priority == null) {
      System.out.println("Erreur : la priorité est obligatoire.");
      return false;
    }

    for (Task task : tasks) {
      if (task.getId() == id) {
        task.setPriority(priority);
        System.out.println("Succès : la priorité de la tâche " + id
            + " a été modifiée en " + priority + ".");
        return true;
      }
    }

    System.out.println("Erreur : aucune tâche trouvée avec l'identifiant " + id + ".");
    return false;
  }
}