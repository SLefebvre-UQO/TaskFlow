import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TaskManagerTest {
    private static final LocalDate DATE_REFERENCE = LocalDate.of(2026, 11, 15);

    @TempDir
    Path tempFolder;

    private TaskRepository repository;
    private TaskManager manager;

    @BeforeEach
    void createManager() {
        Path file = tempFolder.resolve("tasks.json");
        repository = new TaskRepository(file.toString());
        manager = new TaskManager(repository);
    }

    @Test
    @DisplayName("L'ajout attribue l'identifiant suivant et enregistre les champs de la tâche")
    void addViewableTask() {
        manager.addTask("Brouillon", Task.Priority.BASSE);
        String title = "  Remettre le rapport  ";
        LocalDate dueDate = DATE_REFERENCE.plusDays(2);

        Task task = manager.addTask(title, Task.Priority.ELEVEE, dueDate);

        assertAll(
                () -> assertEquals(2, task.getId()),
                () -> assertEquals("Remettre le rapport", task.getTitle()),
                () -> assertEquals(Task.Priority.ELEVEE, task.getPriority()),
                () -> assertEquals(dueDate, task.getDueDate()),
                () -> assertEquals(Task.Status.A_FAIRE, task.getStatus()),
                () -> assertSame(task, manager.findTaskById(2)),
                () -> assertEquals(2, manager.getTasks().size()));
    }

    @Test
    @DisplayName("Un titre composé d'espaces est refusé lors de l'ajout")
    void rejectAddWithoutTitle() {
        String title = " \t ";

        Task task = manager.addTask(title, Task.Priority.NORMALE);

        assertAll(
                () -> assertNull(task),
                () -> assertTrue(manager.getTasks().isEmpty()));
    }

    @Test
    @DisplayName("Terminer une tâche la fait passer au statut Terminée")
    void closeATask() {
        Task task = manager.addTask("Remettre le rapport", Task.Priority.NORMALE);

        boolean closed = manager.completeTask(task.getId());

        assertAll(
                () -> assertTrue(closed),
                () -> assertEquals(Task.Status.TERMINEE, task.getStatus()));
    }

    @Test
    @DisplayName("La demande de terminer une tâche inconnue échoue")
    void rejectCloseUnknownTask() {
        int idInconnu = 99;

        boolean closed = manager.completeTask(idInconnu);

        assertFalse(closed);
    }

    @Test
    @DisplayName("Une tâche peut recevoir une nouvelle priorité")
    void modifyPriority() {
        Task task = manager.addTask("Préparer une démonstration", Task.Priority.BASSE);

        boolean modified = manager.updateTaskPriority(task.getId(), Task.Priority.ELEVEE);

        assertAll(
                () -> assertTrue(modified),
                () -> assertEquals(Task.Priority.ELEVEE, task.getPriority()));
    }

    @Test
    @DisplayName("Une échéance existante peut être remplacée")
    void replaceDueDate() {
        Task task = manager.addTask("Préparer une démonstration", Task.Priority.NORMALE, DATE_REFERENCE);
        LocalDate nouvelleEcheance = DATE_REFERENCE.plusDays(5);

        boolean modified = manager.updateTaskDueDate(task.getId(), nouvelleEcheance);

        assertAll(
                () -> assertTrue(modified),
                () -> assertEquals(nouvelleEcheance, task.getDueDate()));
    }

    @Test
    @DisplayName("Une échéance existante peut être retirée")
    void removeDueDate() {
        Task task = manager.addTask("Préparer une démonstration", Task.Priority.NORMALE, DATE_REFERENCE);

        boolean modifie = manager.updateTaskDueDate(task.getId(), null);

        assertAll(
                () -> assertTrue(modifie),
                () -> assertNull(task.getDueDate()));
    }

    @ParameterizedTest(name = "Échéance à {0} jour(s) de la date de référence")
    @DisplayName("Une tâche à faire devient en retard après le jour de son échéance")
    @CsvSource({ "-1,true", "0,false", "1,false" })
    void filterLateTasks(int daysLate, boolean isLate) {
        LocalDate dueDate = DATE_REFERENCE.plusDays(daysLate);
        Task task = manager.addTask("Envoyer le rapport", Task.Priority.NORMALE, dueDate);
        List<Task> expectedDate = isLate ? List.of(task) : List.of();

        List<Task> lateTasks = manager.getOverdueTasks(DATE_REFERENCE);

        assertEquals(expectedDate, lateTasks);
    }

    @Test
    @DisplayName("Le filtre des retards écarte les tâches terminées ou sans échéance")
    void filterLateTasksExcludeClosedAndNoDueDate() {
        LocalDate yesterday = DATE_REFERENCE.minusDays(1);
        Task closed = manager.addTask("Rapport remis", Task.Priority.NORMALE, yesterday);
        manager.completeTask(closed.getId());
        manager.addTask("Lire les notes", Task.Priority.NORMALE);
        Task isLate = manager.addTask("Envoyer le bilan", Task.Priority.ELEVEE, yesterday);

        List<Task> lateTasks = manager.getOverdueTasks(DATE_REFERENCE);

        assertEquals(List.of(isLate), lateTasks);
    }

    @Test
    @DisplayName("Le gestionnaire reprend les identifiants chargés et sauvegarde le prochain ajout")
    void saveAfterLoad() throws IOException {
        Task report = new Task(8, "Rapport", Task.Priority.ELEVEE);
        Task meeting = new Task(2, "Réunion", Task.Priority.BASSE);
        repository.saveTasks(List.of(report, meeting));
        TaskManager reload = new TaskManager(new TaskRepository(manager.getDataFilePath()));

        manager.loadTasks();
        Task newTask = manager.addTask("Bilan", Task.Priority.NORMALE);
        manager.saveTasks();
        reload.loadTasks();

        assertAll(
                () -> assertTrue(reload.dataFileExists()),
                () -> assertEquals(9, newTask.getId()),
                () -> assertEquals(List.of(8, 2, 9), reload.getTasks().stream().map(Task::getId).toList()),
                () -> assertEquals("Bilan", reload.findTaskById(9).getTitle()));
    }
}
