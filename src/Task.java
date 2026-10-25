public class Task {

  public enum Priority {
    BASSE("Basse"),
    NORMALE("Normale"),
    ELEVEE("Élevée");

    private final String label;

    Priority(String label) {
      this.label = label;
    }

    @Override
    public String toString() {
      return label;
    }
  }

  public enum Status {
    A_FAIRE("À faire"),
    TERMINEE("Terminée");

    private final String label;

    Status(String label) {
      this.label = label;
    }

    @Override
    public String toString() {
      return label;
    }
  }

  // Attributs de la tâche
  private int id;
  private String title;
  private Priority priority;
  private Status status;

  /**
   * Constructeur pour une nouvelle tâche (génère automatiquement le statut "À
   * faire" et la priorité par défaut si besoin).
   */
  public Task(int id, String title, Priority priority) {
    this.id = id;
    setTitle(title);
    this.priority = (priority != null) ? priority : Priority.NORMALE;
    this.status = Status.A_FAIRE;
  }

  // Getters et Setters
  public int getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    if (title == null || title.trim().isEmpty()) {
      throw new IllegalArgumentException("Le titre est obligatoire et ne peut pas être vide.");
    }
    this.title = title.trim();
  }

  public Priority getPriority() {
    return priority;
  }

  public void setPriority(Priority priority) {
    if (priority != null) {
      this.priority = priority;
    } else {
      this.priority = Priority.NORMALE; // Valeur par défaut
    }
  }

  public Status getStatus() {
    return status;
  }

  public void setStatus(Status status) {
    if (status != null) {
      this.status = status;
    }
  }

  // Affichage clair de la tâche
  @Override
  public String toString() {
    return String.format("ID: %d\nTitre: %s\nPriorité: %s\nStatut: %s",
        id, title, priority, status);
  }
}