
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
                    taskManager.displayTasks();
                    break;
                                case "3":
                    updateTaskPriority();
                    break;
                case "4":
                    completeTask();
                    break;
                case "6":
                    taskManager.saveTasks();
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
        System.out.println("   TASKFLOW - Gestion des tâches");
        System.out.println("=================================");
        System.out.println("1. Ajouter une tâche");
        System.out.println("2. Afficher les tâches");
        System.out.println("3. Modifier la priorité d'une tâche");
        System.out.println("4. Marquer une tâche comme terminée");
        System.out.println("6. Sauvegarder les données");
        System.out.println("0. Quitter");
        System.out.println("=================================");
    }

    private void addTask() {
        System.out.println("\n--- AJOUTER UNE TÂCHE ---");
        System.out.print("Titre de la tâche (obligatoire) : ");
        String titre = scanner.nextLine().trim();
        if (titre.isEmpty()) {
            System.out.println(
                "Erreur : Le titre est obligatoire. Ajout annulé."
            );
            return;
        }

        System.out.print(
            "Priorité [1: Basse, 2: Normale, 3: Élevée] (Défaut = 2) : "
        );
        String prioritySelection = scanner.nextLine().trim();

        if (!prioritySelection.matches("^(|[1-3])$")) {
            System.out.println("Erreur : Priorité invalide. Ajout annulé.");
            return;
        }

        Task.Priority priority = Task.Priority.NORMALE;

        if ("1".equals(prioritySelection)) {
            priority = Task.Priority.BASSE;
        } else if ("3".equals(prioritySelection)) {
            priority = Task.Priority.ELEVEE;
        }

        System.out.print(
            "Échéance (AAAA-MM-JJ, appuyez sur Entrée pour ignorer) : "
        );
        String dueDateSelection = scanner.nextLine().trim();
        LocalDate dueDate = null;

        if (!dueDateSelection.isEmpty()) {
            try {
                dueDate = LocalDate.parse(dueDateSelection);
            } catch (DateTimeParseException e) {
                System.out.println(
                    "Erreur : Format de date incorrect (AAAA-MM-JJ attendu). Ajout annulé."
                );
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
                "Erreur : veuillez saisir un identifiant numérique."
            );
            return;
        }

        System.out.println("Nouvelle priorité :");
        System.out.println("1. Basse");
        System.out.println("2. Normale");
        System.out.println("3. Élevée");
        System.out.print("Votre choix : ");

        String prioritySelection = scanner.nextLine().trim();
        Task.Priority priority;

        switch (prioritySelection) {
            case "1":
                priority = Task.Priority.BASSE;
                break;
            case "2":
                priority = Task.Priority.NORMALE;
                break;
            case "3":
                priority = Task.Priority.ELEVEE;
                break;
            default:
                System.out.println("Erreur : choix de priorité invalide.");
                return;
        }

        taskManager.updateTaskPriority(id, priority);
    }

    private void completeTask() {
        System.out.print(
            "Identifiant de la tâche à terminer (0 pour annuler) : "
        );
        String input = scanner.nextLine().trim();

        try {
            int id = Integer.parseInt(input);

            if (id == 0) {
                return;
            }

            taskManager.completeTask(id);
        } catch (NumberFormatException e) {
            System.out.println(
                "Erreur : veuillez saisir un identifiant numérique."
            );
        }
    }
}

