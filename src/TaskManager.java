import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;

public class TaskManager {
    private List<Task> tasks;
    private int nextId;
    private final String FILE_PATH = "tasks.json";
    private final Gson gson;

    public TaskManager() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .setPrettyPrinting()
                .create();
        this.tasks = new ArrayList<>();
        loadTasks();
        initNextId();
    }

    private void initNextId() {
        int maxId = 0;
        if (tasks != null) {
            for (Task t : tasks) {
                if (t.getId() > maxId) {
                    maxId = t.getId();
                }
            }
        }
        this.nextId = maxId + 1;
    }

    // AFFICHAGE EN TABLEAU (ID, Titre, Priorité, Échéance, Statut)
    public void afficherTaches() {
        System.out.println("\nLISTE DES TÂCHES\n");
        System.out.printf("%-4s %-35s %-12s %-12s %-12s%n", "ID", "Titre", "Priorité", "Échéance", "Statut");

        if (tasks == null || tasks.isEmpty()) {
            System.out.println("Aucune tâche enregistrée.");
        } else {
            for (Task t : tasks) {
                String echeanceStr = (t.getDueDate() != null) ? t.getDueDate().toString() : "Aucune";
                String statutStr = (t.getStatus() != null) ? t.getStatus().toString() : "À faire";
                
                System.out.printf("%-4d %-35s %-12s %-12s %-12s%n", 
                    t.getId(), 
                    t.getTitle(), 
                    t.getPriority().toString(), 
                    echeanceStr, 
                    statutStr
                );
            }
        }
        
        int total = (tasks != null) ? tasks.size() : 0;
        System.out.println("\nNombre de tâches : " + total);
    }

    public void addTask(String title, Task.Priority priority, LocalDate dueDate) {
        Task newTask = new Task(nextId++, title, priority, dueDate);
        tasks.add(newTask);
        System.out.println("Tâche ajoutée avec succès ! (ID: " + newTask.getId() + ")");
        saveTasks();
    }

    public void marquerTacheCommeTerminee(int id) {
        Task task = trouverTacheParId(id);
        if (task != null) {
            task.setStatus(Task.Status.TERMINEE);
            System.out.println("Tâche ID " + id + " marquée comme terminée avec succès !");
            saveTasks();
        } else {
            System.out.println("Aucune tâche trouvée avec l'ID " + id);
        }
    }

    public void modifierPrioriteTache(int id, Task.Priority nouvellePriorite) {
        Task task = trouverTacheParId(id);
        if (task != null) {
            task.setPriority(nouvellePriorite);
            System.out.println("Priorité mise à jour avec succès pour la tâche ID " + id);
            saveTasks();
        } else {
            System.out.println("Aucune tâche trouvée avec l'ID " + id);
        }
    }

    public void modifierEcheanceTache(int id, LocalDate nouvelleEcheance) {
        Task task = trouverTacheParId(id);
        if (task != null) {
            task.setDueDate(nouvelleEcheance);
            System.out.println("Échéance mise à jour avec succès pour la tâche ID " + id);
            saveTasks();
        } else {
            System.out.println("Aucune tâche trouvée avec l'ID " + id);
        }
    }

    private Task trouverTacheParId(int id) {
        if (tasks != null) {
            for (Task t : tasks) {
                if (t.getId() == id) {
                    return t;
                }
            }
        }
        return null;
    }

    public void saveTasks() {
        try {
            String json = gson.toJson(tasks);
            Files.writeString(Paths.get(FILE_PATH), json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Erreur lors de la sauvegarde : " + e.getMessage());
        }
    }

    public void loadTasks() {
        Path path = Paths.get(FILE_PATH);
        if (Files.exists(path)) {
            try {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                Type taskListType = new TypeToken<ArrayList<Task>>(){}.getType();
                tasks = gson.fromJson(json, taskListType);
                if (tasks == null) {
                    tasks = new ArrayList<>();
                }
            } catch (IOException e) {
                tasks = new ArrayList<>();
            }
        } else {
            tasks = new ArrayList<>();
        }
    }
}