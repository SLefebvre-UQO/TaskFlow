import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskManager {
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
      System.out.println("Erreur : Le titre est obligatoire.");
      return;
    }

    // Création de la tâche (ID automatique, statut par défaut "À faire")
    Task newTask = new Task(nextId, title, priority, dueDate);
    tasks.add(newTask);

    System.out.println("Succès : Tâche ajoutée avec l'identifiant " + nextId);
    nextId++; // Incrémente l'identifiant pour la prochaine tâche
  }

  // Retourne la liste de toutes les tâches gérées.
  public List<Task> getTasks() {
    return tasks;
  }
}