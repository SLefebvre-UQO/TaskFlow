import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TaskManager {

    private static final Logger logger = LoggerFactory.getLogger(TaskManager.class);

    private final TaskRepository repository;
    private List<Task> tasks;
    private int nextId = 1;

    public TaskManager() {
        this(new TaskRepository());
    }

    public TaskManager(TaskRepository repository) {
        this.repository = repository;
        this.tasks = new ArrayList<>();
    }

    public boolean dataFileExists() {
        return repository.fileExists();
    }

    public String getDataFilePath() {
        return repository.getFilePath();
    }

    public void loadTasks() throws IOException {
        logger.debug("Chargement des tâches dans TaskManager");
        List<Task> loaded = repository.loadTasks();
        this.tasks = new ArrayList<>();
        this.nextId = 1;

        for (Task task : loaded) {
            this.tasks.add(task);
            if (task.getId() >= nextId) {
                nextId = task.getId() + 1;
            }
        }
        logger.info("{} tâche(s) initialisée(s) dans TaskManager", this.tasks.size());
    }

    public void saveTasks() throws IOException {
        logger.debug("Demande de sauvegarde de {} tâche(s)", tasks.size());
        repository.saveTasks(tasks);
        logger.info("Sauvegarde terminée ({} tâche(s))", tasks.size());
    }

    public Task addTask(String title, Task.Priority priority, LocalDate dueDate) {
        if (title == null || title.trim().isEmpty()) {
            logger.warn("Tentative d'ajout d'une tâche avec un titre vide");
            return null;
        }
        Task newTask = new Task(nextId, title.trim(), priority, dueDate);
        tasks.add(newTask);
        System.out.println(
                "\nSuccès : Tâche ajoutée avec l'identifiant " + nextId
                        + (dueDate != null ? " (Échéance : " + dueDate + ")" : ""));
        nextId++;
        logger.info("Tâche ajoutée avec l'ID {} et priorité {}", newTask.getId(), priority);
        return newTask;
    }

    public Task addTask(String title, Task.Priority priority) {
        return addTask(title, priority, null);
    }

    public List<Task> getTasks() {
        return Collections.unmodifiableList(tasks);
    }

    public List<Task> getOverdueTasks(LocalDate referenceDate) {
        Objects.requireNonNull(referenceDate, "La date de référence est obligatoire.");
        return tasks.stream()
                .filter(task -> task.getStatus() == Task.Status.A_FAIRE)
                .filter(task -> {
                    LocalDate dueDate = task.getDueDate();
                    return dueDate != null && dueDate.isBefore(referenceDate);
                })
                .toList();
    }

    public Task findTaskById(int id) {
        for (Task t : tasks) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    public boolean updateTaskDueDate(int id, LocalDate dueDate) {
        Task task = findTaskById(id);
        if (task != null) {
            task.setDueDate(dueDate);
            if (dueDate == null) {
                System.out.println(
                        "Succès : L'échéance de la tâche " + id + " a été retirée.");
            } else {
                System.out.println(
                        "Succès : L'échéance de la tâche " + id
                                + " a été mise à jour au " + dueDate + ".");
            }
            logger.info("Date d'échéance mise à jour pour la tâche ID {} : {}", id, dueDate);
            return true;
        }
        logger.warn("Mise à jour de la date impossible : tâche ID {} introuvable", id);
        return false;
    }

    public boolean completeTask(int id) {
        Task task = findTaskById(id);
        if (task != null) {
            if (task.getStatus() == Task.Status.TERMINEE) {
                logger.warn("Tentative de marquer comme terminée une tâche déjà terminée : ID {}", id);
                return true;
            }
            task.setStatus(Task.Status.TERMINEE);
            System.out.println("Succès : La tâche " + id + " est terminée.");
            logger.info("tâche ID {} marquée comme terminée", id);
            return true;
        }
        logger.warn("Complétion impossible : tâche ID {} introuvable", id);
        return false;
    }

    public boolean updateTaskPriority(int id, Task.Priority priority) {
        if (priority == null) {
            logger.warn("Mise à jour de priorité ignorée pour la tâche ID {} : priorité nulle", id);
            return false;
        }
        Task task = findTaskById(id);
        if (task != null) {
            task.setPriority(priority);
            System.out.println(
                    "Succès : la priorité de la tâche " + id
                            + " a été modifiée en " + priority + ".");
            logger.info("Priorité mise à jour ({}) pour la tâche ID {}", priority, id);
            return true;
        }
        logger.warn("Mise à jour de priorité impossible : tâche ID {} introuvable", id);
        return false;
    }

    public void displayTasks() {
        if (tasks == null || tasks.isEmpty()) {
            System.out.println("Aucune tâche enregistrée.");
            return;
        }
        for (Task task : tasks) {
            System.out.println(task);
        }
    }
}