import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TaskFlow {

    private static final Logger logger = LoggerFactory.getLogger(TaskFlow.class);

    private final AppConfig config;
    private final TaskManager taskManager;
    private final Scanner scanner;

    public TaskFlow(AppConfig config) {
        this.config = config;
        this.taskManager = new TaskManager(new TaskRepository(config.getDataPath()));
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        AppConfig config;
        try {
            config = AppConfig.load();
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Erreur de configuration : " + e.getMessage());
            System.exit(1);
            return;
        }

        logger.info("Démarrage de TaskFlow (environnement : {})", config.getEnvironment());
        TaskFlow app = new TaskFlow(config);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Arrêt de TaskFlow via le shutdown hook");
            System.out.println("\nFermeture de TaskFlow.");
            System.out.println("Au revoir !");
        }));

        try {
            app.run();
        } catch (Exception e) {
            logger.error("Erreur inattendue lors de l'exécution de TaskFlow", e);
            app.stop();
        }
    }

    private void loadInitialTasks() {
        if (taskManager.dataFileExists()) {
            try {
                taskManager.loadTasks();
            } catch (IOException e) {
                logger.error("Impossible de charger les tâches depuis {}", taskManager.getDataFilePath(), e);
            }
        } else {
            logger.info("Aucun fichier de données trouvé ({}), démarrage avec une liste vide",
                    taskManager.getDataFilePath());
        }
    }

    public void run() {
        loadInitialTasks();
        boolean running = true;

        while (running) {
            displayMenu();
            System.out.print("\nVotre choix : ");
            if (!scanner.hasNextLine()) {
                logger.info("Fin de l'entrée standard détectée, arrêt de TaskFlow");
                running = false;
                continue;
            }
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
                case "8":
                    generateTaskSummary();
                    break;
                case "0":
                    logger.info("Fermeture demandée par l'utilisateur");
                    running = false;
                    break;

                default:
                    logger.warn("Option de menu invalide sélectionnée : {}", menuSelection);
                    System.out.println("Choix invalide. Veuillez réessayer.");
            }
        }
    }

    private void stop() {
        logger.debug("Fermeture du scanner");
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
        System.out.println("8. Générer le résumé des tâches");
        System.out.println("0. Quitter");
        System.out.println("=================================");
    }

    private void saveTasksToFile() {
        System.out.println("\nSAUVEGARDE DES DONNÉES");
        int count = taskManager.getTasks().size();
        try {
            taskManager.saveTasks();
            System.out.println("\nSauvegarde réussie : " + count + " tâche" + (count != 1 ? "s" : "") + " enregistrée"
                    + (count != 1 ? "s" : "") + ".");
        } catch (java.io.IOException e) {
            logger.error("\u00c9chec de la sauvegarde des donn\u00e9es", e);
            System.out.println("\nErreur lors de la sauvegarde : " + e.getMessage());
        }
    }

    private void addTask() {
        System.out.println("\n--- AJOUTER UNE TÂCHE ---");
        System.out.print("Titre de la tâche (obligatoire) : ");
        String titre = scanner.nextLine().trim();

        if (titre.isEmpty()) {
            logger.warn("Ajout de tâche annulé : titre vide");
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
                logger.warn("Ajout de tâche annulé : code de priorité invalide ({})", prioritySelection);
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
                logger.warn("Ajout de tâche annulé : format de date invalide ({})", dueDateSelection);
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
            logger.warn("Modification de priorité annulée : identifiant non numérique ({})", input);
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
        Task.Priority priority = Task.Priority.fromSelectionCode(prioritySelection);

        if (priority == null) {
            logger.warn("Modification de priorité annulée : choix invalide ({})", prioritySelection);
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
            logger.warn("Complétion de tâche annulée : identifiant non numérique ({})", input);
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
                System.out.printf("%-4d %-35s %-12s %-12s %-12s%n", t.getId(), t.getTitle(), t.getPriority(),
                        t.getDueDate() != null ? t.getDueDate().toString() : "Aucune", t.getStatus());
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
                logger.warn(
                        "Mise à jour d'échéance ignorée pour la tâche ID {} : format invalide ({})",
                        taskId, dateInput);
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
                logger.warn("Gestion d'échéance annulée : tâche ID {} introuvable", id);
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
            logger.warn("Gestion d'échéance annulée : identifiant non numérique ({})", inputId);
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

        if (!fileName.toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            fileName += ".xlsx";
        }

        Path filePath;
        try {
            filePath = resolveExportPath(fileName);
        } catch (IOException | IllegalArgumentException e) {
            logger.error("Impossible de préparer l'export Excel", e);
            System.out.println("Erreur lors de l'exportation Excel : " + e.getMessage());
            return;
        }

        ExcelExporter exporter = new ExcelExporter();
        exporter.exportTasks(taskManager.getTasks(), filePath.toString());
    }

    private Path resolveExportPath(String fileName) throws IOException {
        Path file = Path.of(fileName);
        String directory = (config != null && config.getExportsPath() != null && !config.getExportsPath().isBlank())
                ? config.getExportsPath()
                : System.getenv("TASKFLOW_EXPORTS");

        if (directory == null || directory.isBlank()) {
            return file;
        }

        if (file.getRoot() != null || file.getNameCount() != 1 || fileName.contains("\\")) {
            throw new IllegalArgumentException("Saisissez uniquement un nom de fichier Excel.");
        }
        Path exportDirectory = Files.createDirectories(Path.of(directory));
        return exportDirectory.resolve(file);
    }

    private void generateTaskSummary() {
        TaskReportService reportService = new TaskReportService();

        String summary = reportService.generateSummary(
                taskManager.getTasks(),
                LocalDate.now());

        System.out.println(summary);

        String simulation = reportService.simulateSend(
                config.getReportsUrl(),
                config.getReportsKey());

        System.out.println(simulation);
    }
}