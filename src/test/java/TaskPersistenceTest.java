import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.io.TempDir;

class TaskPersistenceTest {
    @TempDir
    Path tempFolder;

    @Test
    @DisplayName("La sauvegarde crée le dossier parent et le JSON restitue les champs des tâches")
    void saveAndReadTasks() throws IOException {
        Path file = tempFolder.resolve("donnees").resolve("tasks.json");
        TaskRepository write = new TaskRepository(file.toString());
        TaskRepository read = new TaskRepository(file.toString());
        LocalDate dueDate = LocalDate.of(2026, 11, 20);
        Task report = new Task(7, "Réviser le rapport", Task.Priority.ELEVEE, dueDate);
        report.setStatus(Task.Status.TERMINEE);
        Task meeting = new Task(9, "Préparer la réunion", Task.Priority.BASSE);

        write.saveTasks(List.of(report, meeting));
        List<Task> tasks = read.loadTasks();

        assertTrue(Files.isRegularFile(file));
        assertEquals(2, tasks.size());
        Task first = tasks.get(0);
        Task second = tasks.get(1);
        assertAll(
                () -> assertEquals(7, first.getId()),
                () -> assertEquals("Réviser le rapport", first.getTitle()),
                () -> assertEquals(Task.Priority.ELEVEE, first.getPriority()),
                () -> assertEquals(dueDate, first.getDueDate()),
                () -> assertEquals(Task.Status.TERMINEE, first.getStatus()),
                () -> assertEquals(9, second.getId()),
                () -> assertNull(second.getDueDate()),
                () -> assertEquals(Task.Status.A_FAIRE, second.getStatus()));
    }

    @Test
    @DisplayName("Un fichier JSON vide donne une liste de tâches vide")
    void loadEmptyFile() throws IOException {
        Path file = Files.createFile(tempFolder.resolve("tasks.json"));
        TaskRepository repository = new TaskRepository(file.toString());

        List<Task> tasks = repository.loadTasks();

        assertTrue(tasks.isEmpty());
    }

    @Test
    @DisplayName("La lecture signale l'absence du fichier de tâches")
    void flagNoFile() {
        Path file = tempFolder.resolve("inexistant.json");
        TaskRepository repository = new TaskRepository(file.toString());

        Executable read = repository::loadTasks;

        assertThrows(NoSuchFileException.class, read);
    }

    @Test
    @DisplayName("La lecture signale un fichier JSON tronqué")
    void flagBadJsonFormat() throws IOException {
        Path file = tempFolder.resolve("tasks.json");
        Files.writeString(file, "[{\"id\":");
        TaskRepository repository = new TaskRepository(file.toString());

        Executable read = repository::loadTasks;

        assertThrows(JsonSyntaxException.class, read);
    }

    @Test
    @DisplayName("Le classeur Excel conserve les champs et laisse vide l'échéance absente")
    void exportTasksFields() throws IOException {
        Path file = tempFolder.resolve("taches.xlsx");
        Task report = new Task(1, "Remettre le rapport", Task.Priority.ELEVEE, LocalDate.of(2026, 11, 20));
        report.setStatus(Task.Status.TERMINEE);
        Task meeting = new Task(2, "Préparer la réunion", Task.Priority.BASSE);
        ExcelExporter exporter = new ExcelExporter();

        boolean exported = exporter.exportTasks(List.of(report, meeting), file.toString());

        assertTrue(exported);
        try (Workbook workbook = WorkbookFactory.create(file.toFile())) {
            Sheet sheet = workbook.getSheetAt(0);
            assertEquals(3, sheet.getPhysicalNumberOfRows());
            Row first = sheet.getRow(1);
            Row second = sheet.getRow(2);
            assertAll(
                    () -> assertEquals(1.0, first.getCell(0).getNumericCellValue()),
                    () -> assertEquals("Remettre le rapport", first.getCell(1).getStringCellValue()),
                    () -> assertEquals("Élevée", first.getCell(2).getStringCellValue()),
                    () -> assertEquals("2026-11-20", first.getCell(3).getStringCellValue()),
                    () -> assertEquals("Terminée", first.getCell(4).getStringCellValue()),
                    () -> assertEquals("", second.getCell(3).getStringCellValue()));
        }
    }
}
