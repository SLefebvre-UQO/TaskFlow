
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class TaskReportServiceTest {

    private final TaskReportService service = new TaskReportService();

    @Test
    void generatesSummaryWithCorrectCounts() {
        LocalDate today = LocalDate.of(2026, 12, 18);

        Task todo = new Task(1, "Tâche en retard",
                Task.Priority.NORMALE, today.minusDays(1));

        Task completed = new Task(2, "Tâche terminée",
                Task.Priority.BASSE);
        completed.setStatus(Task.Status.TERMINEE);

        Task future = new Task(3, "Tâche future",
                Task.Priority.ELEVEE, today.plusDays(2));

        String summary = service.generateSummary(
                List.of(todo, completed, future), today);

        assertTrue(summary.contains("Total des tâches : 3"));
        assertTrue(summary.contains("À faire : 2"));
        assertTrue(summary.contains("Terminées : 1"));
        assertTrue(summary.contains("En retard : 1"));
    }

    @Test
    void generatesSummaryForEmptyList() {
        String summary = service.generateSummary(
                List.of(), LocalDate.of(2026, 12, 18));

        assertTrue(summary.contains("Total des tâches : 0"));
        assertTrue(summary.contains("En retard : 0"));
    }

    @Test
    void masksSecretKey() {
        assertEquals("abcd****", service.maskKey("abcdef123456"));
    }

    @Test
    void simulatesSendingWithoutNetwork() {
        String result = service.simulateSend(
                "https://test.taskflow.example/rapports",
                "secret123");

        assertTrue(result.contains("https://test.taskflow.example/rapports"));
        assertTrue(result.contains("secr****"));
        assertTrue(result.contains("Aucun réseau n'a été contacté"));
        assertTrue(!result.contains("secret123"));
    }
}
