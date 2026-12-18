
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class TaskReportService {

    public String generateSummary(List<Task> tasks, LocalDate today) {
        Objects.requireNonNull(tasks, "La liste des tâches est obligatoire.");
        Objects.requireNonNull(today, "La date de référence est obligatoire.");

        long total = tasks.size();

        long aFaire = tasks.stream()
                .filter(task -> task.getStatus() == Task.Status.A_FAIRE)
                .count();

        long terminees = tasks.stream()
                .filter(task -> task.getStatus() == Task.Status.TERMINEE)
                .count();

        long enRetard = tasks.stream()
                .filter(task -> task.getStatus() == Task.Status.A_FAIRE)
                .filter(task -> task.getDueDate() != null)
                .filter(task -> task.getDueDate().isBefore(today))
                .count();

        return """
                ===== RÉSUMÉ DES TÂCHES =====
                Total des tâches : %d
                À faire : %d
                Terminées : %d
                En retard : %d
                """.formatted(total, aFaire, terminees, enRetard);
    }

    public String maskKey(String key) {
        Objects.requireNonNull(key, "La clé est obligatoire.");
        return key.substring(0, Math.min(4, key.length())) + "****";
    }

    public String simulateSend(String reportsUrl, String reportsKey) {
        Objects.requireNonNull(reportsUrl, "L'URL des rapports est obligatoire.");

        return """
                ===== SIMULATION D'ENVOI =====
                URL : %s
                Clé utilisée : %s
                Résultat : Simulation effectuée. Aucun réseau n'a été contacté.
                """.formatted(reportsUrl, maskKey(reportsKey));
    }
}
