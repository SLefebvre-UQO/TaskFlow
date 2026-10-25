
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
    private int nextId = 1;

    public TaskManager() {
        this.tasks = generateTaskList();
    }

    private List<Task> generateTaskList() {
        if (fileExists(JSON_FILE)) {
            try {
                System.out.println("\nChargement du fichier de données...");
                String json = new String(
                    Files.readAllBytes(Paths.get(JSON_FILE)),
                    StandardCharsets.UTF_8
                );
                Gson gson = new Gson();
                Task[] taskArray = gson.fromJson(json, Task[].class);
                List<Task> taskList = new ArrayList<>();

                if (taskArray != null) {
                    for (Task task : taskArray) {
                        taskList.add(task);
                        if (task.getId() >= nextId) {
                            nextId = task.getId() + 1;
                        }
                    }
                }

                System.out.println(
                    taskList.size() + " tâche"
                    + (taskList.size() != 1 ? "s" : "")
                    + " chargée"
                    + (taskList.size() != 1 ? "s" : "")
                    + " avec succès.\n"
                );
                return taskList;
            } catch (Exception e) {
                System.out.println(
                    "\nErreur : le fichier de données est illisible ou mal formé."
                );
                System.out.println(
                    "Démarrage interrompu. Le fichier n'a pas été modifié."
                );
                System.exit(1);
            }
        }

        System.out.println(
            "\nAucun fichier de données trouvé."
            + "\nL'application démarre avec une liste vide."
        );
        return new ArrayList<>();
    }

    public void addTask(
        String title,
        Task.Priority priority,
        LocalDate dueDate
    ) {
        if (title == null || title.trim().isEmpty()) {
            System.out.println("\nErreur : Le titre est obligatoire.");
            return;
        }

        Task newTask = new Task(nextId, title, priority, dueDate);
        tasks.add(newTask);

        System.out.println(
            "\nSuccès : Tâche ajoutée avec l'identifiant " + nextId
        );
        nextId++;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    // Méthode utilitaire de recherche par ID (sécurisée US5)
    public Task trouverTacheParId(int id) {
        if (tasks != null) {
            for (Task t : tasks) {
                if (t.getId() == id) {
                    return t;
                }
            }
        }
        return null;
    }

    public boolean completeTask(int id) {
        Task task = trouverTacheParId(id);
        if (task != null) {
            task.setStatus(Task.Status.TERMINEE);
            System.out.println(
                "Succès : La tâche " + id + " est terminée."
            );
            return true;
        }

        System.out.println(
            "Erreur : Aucune tâche trouvée avec l'identifiant " + id + "."
        );
        return false;
    }

    // --- NOUVELLE MÉTHODE US7 : Gérer la date d'échéance ---
    public boolean updateTaskDueDate(int id, String dateStr) {
        Task task = trouverTacheParId(id);
        
        if (task == null) {
            System.out.println("Erreur : Aucune tâche trouvée avec l'identifiant " + id + ".");
            return false;
        }

        // Permet de retirer l'échéance existante si l'utilisateur le souhaite
        if (dateStr == null || dateStr.trim().equalsIgnoreCase("aucun") || dateStr.trim().isEmpty()) {
            task.setDueDate(null);
            System.out.println("Succès : La date d'échéance a été retirée pour la tâche " + id + ".");
            return true;
        }

        // Intercepte et signale les erreurs de format de date (Critères i & iii)
        try {
            LocalDate newDate = LocalDate.parse(dateStr.trim());
            task.setDueDate(newDate);
            System.out.println("Succès : Date d'échéance mise à jour au " + newDate + " pour la tâche " + id + ".");
            return true;
        } catch (Exception e) {
            System.out.println("Erreur : Format de date invalide. Veuillez utiliser le format AAAA-MM-JJ.");
            return false;
        }
    }

    public void displayTasks() {
        System.out.println("\nLISTE DES TÂCHES\n");
        System.out.printf(
            "%-4s %-35s %-12s %-12s %-12s%n",
            "ID", "Titre", "Priorité", "Échéance", "Statut"
        );

        if (tasks == null || tasks.isEmpty()) {
            System.out.println("Aucune tâche enregistrée.");
        } else {
            for (Task t : tasks) {
                System.out.printf(
                    "%-4d %-35s %-12s %-12s %-12s%n",
                    t.getId(),
                    t.getTitle(),
                    t.getPriority(),
                    t.getDueDate() != null
                        ? t.getDueDate().toString()
                        : "Aucune",
                    t.getStatus()
                );
            }
        }

        System.out.println("\nNombre de tâches : " + tasks.size());
    }

    public void saveTasks() {
        System.out.println("\nSAUVEGARDE DES DONNÉES");

        Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .serializeNulls()
            .create();

        String json = gson.toJson(tasks);
        saveToFile(json, JSON_FILE);
    }

    private boolean fileExists(String filename) {
        Path path = Paths.get(filename);
        return Files.exists(path);
    }

    private boolean ensureParentDirectoryExists(String filename) {
        Path path = Paths.get(filename);

        if (!Files.exists(path.getParent())) {
            try {
                Files.createDirectories(path.getParent());
            } catch (IOException e) {
                System.out.println(
                    "\nErreur lors de la création du répertoire : "
                    + e.getMessage()
                );
                return false;
            }
        }

        return true;
    }

    private boolean saveToFile(String content, String filename) {
        try {
            if (!ensureParentDirectoryExists(filename)) {
                return false;
            }

            Files.write(
                Paths.get(filename),
                content.getBytes(StandardCharsets.UTF_8)
            );

            System.out.println(
                "\nSauvegarde réussie : " + tasks.size() + " tâche"
                + (tasks.size() != 1 ? "s" : "")
                + " enregistrée"
                + (tasks.size() != 1 ? "s" : "")
                + "."
            );
            return true;
        } catch (IOException e) {
            System.out.println(
                "\nErreur lors de la sauvegarde : " + e.getMessage()
            );
            return false;
        }
    }
}