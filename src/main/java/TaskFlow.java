
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class TaskFlow {

    private final TaskManager taskManager;
    private final Scanner scanner;

    public TaskFlow() {
        this.taskManager = new TaskManager();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        TaskFlow app = new TaskFlow();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nFermeture de TaskFlow.");
            System.out.println("Au revoir !");
        }));

        try {
            app.run();
        } catch (Exception e) {
            app.stop();
        }
    }

    public void run() {
        boolean running = true;

        while (running) {
            displayMenu();
            System.out.print("\nVotre choix : ");
            String menuSelection = scanner.nextLine().trim();

            switch (menuSelection) {
                case "1":
                    addTask();
                    break;

                case "2":
                    displayTasks();
                    break;

                case "3":
                    completeTask();
                    break;

                case "4":
                    updateTaskPriority();
                    break;

                case "5":
                    updateTaskDueDate();
                    break;

                case "6":
                    saveTasksToFile();
                    break;

                case "7":
                    exportTasksToExcel();
                    break;

                case "0":
                    running = false;
                    break;

                default:
                    System.out.println("Choix invalide. Veuillez réessayer.");
            }
        }
    }

    private void stop() {
        this.scanner.close();
    }

    private void displayMenu() {
        System.out.println("=================================");
        System.out.println("  TASKFLOW - Gestion des tâches  ");
        System.out.println("=================================");
        System.out.println("1. Ajouter une tâche");
        System.out.println("2. Afficher les tâches");
        System.out.println("3. Marquer une tâche comme terminée");
        System.out.println("4. Modifier la priorité d'une tâche");
        System.out.println("5. Gérer / Modifier l'échéance d'une tâche");
        System.out.println("6. Sauvegarder les données");
        System.out.println("7. Exporter les tâches vers Excel");
        System.out.println("0. Quitter");
        System.out.println("=================================");
    }

    private void saveTasksToFile() {
        System.out.println("\nSAUVEGARDE DES DONNÉES");
        int count = taskManager.getTasks().size();
        try {
            taskManager.saveTasks();
            System.out.println("\nSauvegarde réussie : " + count + " tâche" + (count != 1 ? "s" : "") + " enregistrée" + (count != 1 ? "s" : "") + ".");
        } catch (java.io.IOException e) {
            System.out.println("\nErreur lors de la sauvegarde : " + e.getMessage());
        }
    }

    private void addTask() {
        System.out.println("\n--- AJOUTER UNE TÂCHE ---");
        System.out.print("Titre de la tâche (obligatoire) : ");
        String titre = scanner.nextLine().trim();

        if (titre.isEmpty()) {
            System.out.println("Erreur : Le titre est obligatoire. Ajout annulé.");
            return;
        }

        System.out.print(
                "Priorité ["
                        + Task.Priority.BASSE.getSelectionCode() + ": Basse, "
                        + Task.Priority.NORMALE.getSelectionCode() + ": Normale, "
                        + Task.Priority.ELEVEE.getSelectionCode()
                        + ": Élevée] (Défaut = "
                        + Task.Priority.NORMALE.getSelectionCode() + ") : ");

        String prioritySelection = scanner.nextLine().trim();
        Task.Priority priority;

        if (prioritySelection.isEmpty()) {
            priority = Task.Priority.NORMALE;
        } else {
            priority = Task.Priority.fromSelectionCode(prioritySelection);

            if (priority == null) {
                System.out.println("Erreur : Priorité invalide. Ajout annulé.");
                return;
            }
        }

        System.out.print(
                "Échéance (AAAA-MM-JJ, appuyez sur Entrée pour ignorer) : ");

        String dueDateSelection = scanner.nextLine().trim();
        LocalDate dueDate = null;

        if (!dueDateSelection.isEmpty()) {
            try {
                dueDate = LocalDate.parse(dueDateSelection);
            } catch (DateTimeParseException e) {
                System.out.println(
                        "Erreur : Format de date incorrect (AAAA-MM-JJ attendu). Ajout annulé.");
                return;
            }
        }

        taskManager.addTask(titre, priority, dueDate);
    }

    private void updateTaskPriority() {
        System.out.print("Identifiant de la tâche : ");
        String input = scanner.nextLine().trim();

        int id;

        try {
            id = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println(
                    "Erreur : veuillez saisir un identifiant numérique.");
            return;
        }

        System.out.println("Nouvelle priorité :");
        System.out.println(
                Task.Priority.BASSE.getSelectionCode() + ". Basse");
        System.out.println(
                Task.Priority.NORMALE.getSelectionCode() + ". Normale");
        System.out.println(
                Task.Priority.ELEVEE.getSelectionCode() + ". Élevée");
        System.out.print("Votre choix : ");

        String prioritySelection = scanner.nextLine().trim();
        Task.Priority priority =
                Task.Priority.fromSelectionCode(prioritySelection);

        if (priority == null) {
            System.out.println("Erreur : choix de priorité invalide.");
            return;
        }

        taskManager.updateTaskPriority(id, priority);
    }

    private void completeTask() {
        System.out.print("Identifiant de la tâche à terminer (0 pour annuler) : ");
        String input = scanner.nextLine().trim();

        try {
            int id = Integer.parseInt(input);

            if (id == 0) {
                return;
            }

            taskManager.completeTask(id);

        } catch (NumberFormatException e) {
            System.out.println(
                    "Erreur : veuillez saisir un identifiant numérique.");
        }
    }

    private void displayTasks() {
        java.util.List<Task> tasks = taskManager.getTasks();
        System.out.println("\nLISTE DES TÂCHES\n");
        System.out.printf("%-4s %-35s %-12s %-12s %-12s%n", "ID", "Titre", "Priorité", "Échéance", "Statut");
        if (tasks == null || tasks.isEmpty()) {
            System.out.println("Aucune tâche enregistrée.");
        } else {
            for (Task t : tasks) {
                System.out.printf("%-4d %-35s %-12s %-12s %-12s%n", t.getId(), t.getTitle(), t.getPriority(), t.getDueDate() != null ? t.getDueDate().toString() : "Aucune", t.getStatus());
            }
        }
        int total = tasks != null ? tasks.size() : 0;
        System.out.println("\nNombre de tâches : " + total);
    }

    private void applyDueDateUpdate(int taskId, String dateInput) {
        if (dateInput.equalsIgnoreCase("retirer")) {
            taskManager.updateTaskDueDate(taskId, null);

        } else if (!dateInput.isEmpty()) {
            try {
                LocalDate newDueDate = LocalDate.parse(dateInput);
                taskManager.updateTaskDueDate(taskId, newDueDate);

            } catch (DateTimeParseException e) {
                System.out.println(
                        "Erreur : Format de date invalide. Utilisez le format AAAA-MM-JJ.");
            }

        } else {
            System.out.println("Aucune modification effectuée.");
        }
    }

    private void updateTaskDueDate() {
        System.out.println("\n--- GESTION DES ÉCHÉANCES ---");
        System.out.print("Identifiant de la tâche (0 pour annuler) : ");

        String inputId = scanner.nextLine().trim();

        try {
            int id = Integer.parseInt(inputId);

            if (id == 0) {
                return;
            }

            Task task = taskManager.findTaskById(id);

            if (task == null) {
                System.out.println(
                        "Erreur : Aucune tâche trouvée avec l'identifiant "
                                + id + ".");
                return;
            }

            System.out.println(
                    "Tâche sélectionnée : " + task.getTitle()
                            + " (Échéance actuelle : "
                            + (task.getDueDate() != null
                                    ? task.getDueDate()
                                    : "Aucune")
                            + ")");

            System.out.print(
                    "Nouvelle date d'échéance (AAAA-MM-JJ) ou tapez "
                            + "'retirer' pour supprimer l'échéance : ");

            String dateInput = scanner.nextLine().trim();

            applyDueDateUpdate(id, dateInput);

        } catch (NumberFormatException e) {
            System.out.println(
                    "Erreur : veuillez saisir un identifiant numérique.");
        }
    }

    // Exportation des tâches vers un fichier Excel
    private void exportTasksToExcel() {
        System.out.println("\n--- EXPORTER LES TÂCHES VERS EXCEL ---");

        System.out.print(
                "Nom du fichier Excel (exemple : taches.xlsx) : ");

        String fileName = scanner.nextLine().trim();

        if (fileName.isEmpty()) {
            fileName = "taches.xlsx";
        }

        if (!fileName.toLowerCase().endsWith(".xlsx")) {
            fileName += ".xlsx";
        }

        ExcelExporter exporter = new ExcelExporter();

        exporter.exportTasks(taskManager.getTasks(), fileName);
    }
}
