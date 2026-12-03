import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TaskFlow {

    private static final Logger logger = LoggerFactory.getLogger(TaskFlow.class);

    private final TaskManager taskManager;
    private final Scanner scanner;

    public TaskFlow() {
        this.taskManager = new TaskManager();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        logger.info("D\u00e9marrage de TaskFlow");
        TaskFlow app = new TaskFlow();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Arr\u00eat de TaskFlow via le shutdown hook");
            System.out.println("\nFermeture de TaskFlow.");
            System.out.println("Au revoir !");
        }));

        try {
            app.run();
        } catch (Exception e) {
            logger.error("Erreur inattendue lors de l'ex\u00e9cution de TaskFlow", e);
            app.stop();
        }
    }

    private void loadInitialTasks() {
        if (taskManager.dataFileExists()) {
            try {
                taskManager.loadTasks();
            } catch (IOException e) {
                logger.error("Impossible de charger les t\u00e2ches depuis {}", taskManager.getDataFilePath(), e);
            }
        } else {
            logger.info("Aucun fichier de donn\u00e9es trouv\u00e9 ({}), d\u00e9marrage avec une liste vide",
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
                logger.info("Fin de l'entr\u00e9e standard d\u00e9tect\u00e9e, arr\u00eat de TaskFlow");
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

                case "0":
                    logger.info("Fermeture demand\u00e9e par l'utilisateur");
                    running = false;
                    break;

                default:
                    logger.warn("Option de menu invalide s\u00e9lectionn\u00e9e : {}", menuSelection);
                    System.out.println("Choix invalide. Veuillez r\u00e9essayer.");
            }
        }
    }

    private void stop() {
        logger.debug("Fermeture du scanner");
        this.scanner.close();
    }

    private void displayMenu() {
        System.out.println("=================================");
        System.out.println("  TASKFLOW - Gestion des t\u00e2ches  ");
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
            System.out.println("\nSauvegarde réussie : " + count + " tâche" + (count != 1 ? "s" : "") + " enregistrée"
                    + (count != 1 ? "s" : "") + ".");
        } catch (java.io.IOException e) {
            logger.error("\u00c9chec de la sauvegarde des donn\u00e9es", e);
            System.out.println("\nErreur lors de la sauvegarde : " + e.getMessage());
        }
    }

    private void addTask() {
        System.out.println("\n--- AJOUTER UNE T\u00c2CHE ---");
        System.out.print("Titre de la t\u00e2che (obligatoire) : ");
        String titre = scanner.nextLine().trim();

        if (titre.isEmpty()) {
            logger.warn("Ajout de t\u00e2che annul\u00e9 : titre vide");
            System.out.println("Erreur : Le titre est obligatoire. Ajout annul\u00e9.");
            return;
        }

        System.out.print(
                "Priorit\u00e9 ["
                        + Task.Priority.BASSE.getSelectionCode() + ": Basse, "
                        + Task.Priority.NORMALE.getSelectionCode() + ": Normale, "
                        + Task.Priority.ELEVEE.getSelectionCode()
                        + ": \u00c9lev\u00e9e] (D\u00e9faut = "
                        + Task.Priority.NORMALE.getSelectionCode() + ") : ");

        String prioritySelection = scanner.nextLine().trim();
        Task.Priority priority;

        if (prioritySelection.isEmpty()) {
            priority = Task.Priority.NORMALE;
        } else {
            priority = Task.Priority.fromSelectionCode(prioritySelection);

            if (priority == null) {
                logger.warn("Ajout de t\u00e2che annul\u00e9 : code de priorit\u00e9 invalide ({})", prioritySelection);
                System.out.println("Erreur : Priorit\u00e9 invalide. Ajout annul\u00e9.");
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
                logger.warn("Ajout de t\u00e2che annul\u00e9 : format de date invalide ({})", dueDateSelection);
                System.out.println(
                        "Erreur : Format de date incorrect (AAAA-MM-JJ attendu). Ajout annul\u00e9.");
                return;
            }
        }

        taskManager.addTask(titre, priority, dueDate);
    }

    private void updateTaskPriority() {
        System.out.print("Identifiant de la t\u00e2che : ");
        String input = scanner.nextLine().trim();

        int id;

        try {
            id = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            logger.warn("Modification de priorit\u00e9 annul\u00e9e : identifiant non num\u00e9rique ({})", input);
            System.out.println(
                    "Erreur : veuillez saisir un identifiant num\u00e9rique.");
            return;
        }

        System.out.println("Nouvelle priorit\u00e9 :");
        System.out.println(
                Task.Priority.BASSE.getSelectionCode() + ". Basse");
        System.out.println(
                Task.Priority.NORMALE.getSelectionCode() + ". Normale");
        System.out.println(
                Task.Priority.ELEVEE.getSelectionCode() + ". \u00c9lev\u00e9e");
        System.out.print("Votre choix : ");

        String prioritySelection = scanner.nextLine().trim();
        Task.Priority priority = Task.Priority.fromSelectionCode(prioritySelection);

        if (priority == null) {
            logger.warn("Modification de priorit\u00e9 annul\u00e9e : choix invalide ({})", prioritySelection);
            System.out.println("Erreur : choix de priorit\u00e9 invalide.");
            return;
        }

        taskManager.updateTaskPriority(id, priority);
    }

    private void completeTask() {
        System.out.print("Identifiant de la t\u00e2che \u00e0 terminer (0 pour annuler) : ");
        String input = scanner.nextLine().trim();

        try {
            int id = Integer.parseInt(input);

            if (id == 0) {
                return;
            }

            taskManager.completeTask(id);

        } catch (NumberFormatException e) {
            logger.warn("Compl\u00e9tion de t\u00e2che annul\u00e9e : identifiant non num\u00e9rique ({})", input);
            System.out.println(
                    "Erreur : veuillez saisir un identifiant num\u00e9rique.");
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
                        "Mise \u00e0 jour d'\u00e9ch\u00e9ance ignor\u00e9e pour la t\u00e2che ID {} : format invalide ({})",
                        taskId, dateInput);
                System.out.println(
                        "Erreur : Format de date invalide. Utilisez le format AAAA-MM-JJ.");
            }

        } else {
            System.out.println("Aucune modification effectu\u00e9e.");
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
                logger.warn("Gestion d'\u00e9ch\u00e9ance annul\u00e9e : t\u00e2che ID {} introuvable", id);
                System.out.println(
                        "Erreur : Aucune t\u00e2che trouv\u00e9e avec l'identifiant "
                                + id + ".");
                return;
            }

            System.out.println(
                    "T\u00e2che s\u00e9lectionn\u00e9e : " + task.getTitle()
                            + " (\u00c9ch\u00e9ance actuelle : "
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
            logger.warn("Gestion d'\u00e9ch\u00e9ance annul\u00e9e : identifiant non num\u00e9rique ({})", inputId);
            System.out.println(
                    "Erreur : veuillez saisir un identifiant num\u00e9rique.");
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
