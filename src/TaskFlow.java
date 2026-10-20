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
        app.run();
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
                    taskManager.afficherTaches();
                    break;
                case "3":
                    markTaskAsCompleted();
                    break;
                case "4":
                    updateTaskPriority();
                    break;
                case "5":
                    updateTaskDueDate();
                    break;
                case "6":
                    taskManager.saveTasks();
                    break;
                case "0":
                    running = false;
                    System.out.println("Au revoir !");
                    break;
                default:
                    System.out.println("Choix invalide. Veuillez réessayer.");
            }
        }
    }

    private void displayMenu() {
        System.out.println("=================================");
        System.out.println("   TASKFLOW — Gestion des tâches   ");
        System.out.println("=================================");
        System.out.println("1. Ajouter une tâche");
        System.out.println("2. Afficher les tâches");
        System.out.println("3. Marquer une tâche comme terminée");
        System.out.println("4. Modifier la priorité d'une tâche");
        System.out.println("5. Gérer l'échéance d'une tâche");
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

        System.out.print("Échéance (AAAA-MM-JJ, appuyez sur Entrée pour ignorer) : ");
        String dueDateSelection = scanner.nextLine().trim();
        LocalDate dueDate = null;
        if (!dueDateSelection.isEmpty()) {
            try {
                dueDate = LocalDate.parse(dueDateSelection);
            } catch (DateTimeParseException e) {
                System.out.println("Erreur : Format de date incorrect (AAAA-MM-JJ attendu). Ajout annulé.");
                return;
            }
        }

        taskManager.addTask(titre, priority, dueDate);
    }

    private void markTaskAsCompleted() {
        System.out.println("\n--- MARQUER UNE TÂCHE COMME TERMINÉE ---");
        System.out.print("Entrez l'ID de la tâche à marquer comme terminée : ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            taskManager.marquerTacheCommeTerminee(id);
        } catch (NumberFormatException e) {
            System.out.println("Erreur : ID invalide (un nombre entier est attendu).");
        }
    }

    private void updateTaskPriority() {
        System.out.println("\n--- MODIFIER LA PRIORITÉ D'UNE TÂCHE ---");
        System.out.print("Entrez l'ID de la tâche : ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Nouvelle priorité [1: Basse, 2: Normale, 3: Élevée] : ");
            String choixPrio = scanner.nextLine().trim();
            
            Task.Priority nouvellePriorite = Task.Priority.NORMALE;
            if ("1".equals(choixPrio)) {
                nouvellePriorite = Task.Priority.BASSE;
            } else if ("3".equals(choixPrio)) {
                nouvellePriorite = Task.Priority.ELEVEE;
            }

            taskManager.modifierPrioriteTache(id, nouvellePriorite);
        } catch (NumberFormatException e) {
            System.out.println("Erreur : ID invalide.");
        }
    }

    private void updateTaskDueDate() {
        System.out.println("\n--- GÉRER L'ÉCHÉANCE D'UNE TÂCHE ---");
        System.out.print("Entrez l'ID de la tâche : ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Nouvelle échéance (AAAA-MM-JJ, ou vide pour supprimer) : ");
            String dateStr = scanner.nextLine().trim();
            
            LocalDate nouvelleEcheance = null;
            if (!dateStr.isEmpty()) {
                nouvelleEcheance = LocalDate.parse(dateStr);
            }

            taskManager.modifierEcheanceTache(id, nouvelleEcheance);
        } catch (NumberFormatException e) {
            System.out.println("Erreur : ID invalide.");
        } catch (DateTimeParseException e) {
            System.out.println("Erreur : Format de date incorrect (AAAA-MM-JJ attendu).");
        }
    }
}