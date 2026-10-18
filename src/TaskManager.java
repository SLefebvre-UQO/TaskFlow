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
    this.tasks = new ArrayList<>();
    this.nextId = 1; // Les identifiants commencent à 1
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
    System.out.println("\nTâches actuelles : " + tasks.get(0));

    System.out.println("\nSuccès : Tâche ajoutée avec l'identifiant " + nextId);
    nextId++; // Incrémente l'identifiant pour la prochaine tâche
  }

  // Retourne la liste de toutes les tâches gérées.
  public List<Task> getTasks() {
    return tasks;
  }

  // Sauvegarde les tâches dans un fichier
  public void saveTasks() {
    // Implémentation de la sauvegarde des tâches dans un fichier
    // (Cette méthode peut être développée pour écrire les tâches dans un fichier
    // texte ou JSON)
    System.out.println("\nSAUVEGARDE DES DONNÉES");

    Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls().create();
    String json = gson.toJson(tasks);

    if (!saveToFile(json, JSON_FILE)) {
      return;
    }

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
}