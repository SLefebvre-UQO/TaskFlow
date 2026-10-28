package src;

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
                    completeTask();
                    break;
                case "4":
                    updateTaskDueDate();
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
        System.out.println("3. Marquer une tâche comme terminée");
        System.out.println("4. Gérer / Modifier l'échéance d'une tâche");
        System.out.println("6. Sauvegarder les données");
        System.out.println("0. Quitter");
        System.out.println("=================================");
    }

    private void addTask() {
        System.out.println("\n--- AJOUTER UNE TÂCHE ---");

        System.out.print("Titre de la tâche (obligatoire) : ");
        String titre = scanner.nextLine().trim();

        if (titre.isEmpty()) {
            System.out.println("Erreur : Le titre est obligatoire. Ajout annulé.");
            return;
        }

        System.out.print("Priorité [1: Basse, 2: Normale, 3: Élevée] (Défaut = 2) : ");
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

        // US7 : Saisie de la date d'échéance avec validation et gestion des erreurs de format
        LocalDate dueDate = null;
        System.out.print("Date d'échéance (format AAAA-MM-JJ, ou laissez vide) : ");
        String dateInput = scanner.nextLine().trim();

        if (!dateInput.isEmpty()) {
            try {
                dueDate = LocalDate.parse(dateInput);
            } catch (DateTimeParseException e) {
                System.out.println("Erreur : Format de date invalide (utilisez AAAA-MM-JJ). Aucune échéance n'a été assignée.");
            }
        }

        taskManager.addTask(titre, priority, dueDate);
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
            System.out.println("Erreur : veuillez saisir un identifiant numérique.");
        }
    }

    // US7 : Méthode du menu pour modifier ou retirer l'échéance d'une tâche existante
    private void updateTaskDueDate() {
        System.out.println("\n--- GESTION DES ÉCHÉANCES ---");
        System.out.print("Identifiant de la tâche (0 pour annuler) : ");
        String inputId = scanner.nextLine().trim();

        try {
            int id = Integer.parseInt(inputId);
            if (id == 0) {
                return;
            }

            Task task = taskManager.trouverTacheParId(id);
            if (task == null) {
                System.out.println("Erreur : Aucune tâche trouvée avec l'identifiant " + id + ".");
                return;
            }

            System.out.println("Tâche sélectionnée : " + task.getTitle() + " (Échéance actuelle : " + (task.getDueDate() != null ? task.getDueDate() : "Aucune") + ")");
            System.out.print("Nouvelle date d'échéance (AAAA-MM-JJ) ou tapez 'retirer' pour supprimer l'échéance : ");
            String dateInput = scanner.nextLine().trim();

            if (dateInput.equalsIgnoreCase("retirer")) {
                taskManager.updateTaskDueDate(id, null);
            } else if (!dateInput.isEmpty()) {
                try {
                    LocalDate newDueDate = LocalDate.parse(dateInput);
                    taskManager.updateTaskDueDate(id, newDueDate);
                } catch (DateTimeParseException e) {
                    System.out.println("Erreur : Format de date invalide. Utilisez le format AAAA-MM-JJ.");
                }
            } else {
                System.out.println("Aucune modification effectuée.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Erreur : veuillez saisir un identifiant numérique valide.");
        }
    }
}