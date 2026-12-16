import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TaskTest {
    @Test
    @DisplayName("Une nouvelle tâche reçoit une priorité normale et le statut À faire")
    void initializeNewTask() {
        String title = "  Préparer la livraison  ";

        Task task = new Task(7, title, null);

        assertAll(
                () -> assertEquals(7, task.getId()),
                () -> assertEquals("Préparer la livraison", task.getTitle()),
                () -> assertEquals(Task.Priority.NORMALE, task.getPriority()),
                () -> assertEquals(Task.Status.A_FAIRE, task.getStatus()),
                () -> assertNull(task.getDueDate()));
    }

    @Test
    @DisplayName("La création d'une tâche refuse un titre nul")
    void rejectNullTitle() {
        String title = null;

        Executable created = () -> new Task(1, title, Task.Priority.NORMALE);

        assertThrows(IllegalArgumentException.class, created);
    }

    @Test
    @DisplayName("Un titre composé d'espaces est refusé et le titre initial est conservé")
    void rejectEmptyTitle() {
        Task task = new Task(1, "Titre initial", Task.Priority.NORMALE);
        String blankTitle = " \t ";

        Executable modified = () -> task.setTitle(blankTitle);

        assertThrows(IllegalArgumentException.class, modified);
        assertEquals("Titre initial", task.getTitle());
    }

    @Test
    @DisplayName("Une priorité nulle rétablit la priorité normale dans le modèle")
    void setPriorityToNormalIfNull() {
        Task task = new Task(1, "Rédiger le bilan", Task.Priority.ELEVEE);

        task.setPriority(null);

        assertEquals(Task.Priority.NORMALE, task.getPriority());
    }

    @Test
    @DisplayName("Un statut nul laisse la tâche terminée")
    void keepCurrentStatus() {
        Task task = new Task(1, "Rédiger le bilan", Task.Priority.NORMALE);
        task.setStatus(Task.Status.TERMINEE);

        task.setStatus(null);

        assertEquals(Task.Status.TERMINEE, task.getStatus());
    }

    @ParameterizedTest(name = "Code de priorité {0}")
    @DisplayName("Le premier code de priorité valide est 1")
    @CsvSource({ "0,", "1,BASSE", "2,NORMALE" })
    void checkPriorityCodeLowerLimit(String code, Task.Priority expectedPriority) {
        Task.Priority priorite = Task.Priority.fromSelectionCode(code);

        assertEquals(expectedPriority, priorite);
    }
}
