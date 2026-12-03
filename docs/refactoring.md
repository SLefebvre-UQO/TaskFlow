# Refactorings de TaskFlow

## 3.1 Filet de sécurité utilisé

Le filet de sécurité repose sur la compilation du projet et des vérifications manuelles en ligne de commande. Depuis l’intégration de Maven, la commande de compilation et de packaging est :

```bash
./mvnw clean package
```

Les scénarios manuels consignés dans [`docs/verification.md`](verification.md) couvrent le démarrage, la validation des entrées, les priorités et les échéances, la sauvegarde et le rechargement, ainsi que le traitement d’un fichier JSON corrompu. Le dépôt ne contient pas de suite de tests automatisés sous `src/test`.

## 3.2 Diagnostiquer les mauvaises odeurs

Les emplacements indiqués sont ceux du code à l’étiquette `v1.0.0`. Les identifiants R1 à R6 correspondent aux issues et aux pull requests qui portent les refactorings.

| Identifiant | Odeur                                                          | Emplacement à `v1.0.0`                                                                                               | Pourquoi c’est gênant                                                                                                                                              | Refactoring prévu                                                                                                                                                                                                                      |
| ----------- | -------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| R1          | Nom mystérieux                                                 | `TaskManager.java`, `generateTaskList()`, lignes 16–20                                                               | Le nom ne précise pas que la méthode lit les tâches depuis le fichier. Un contributeur peut croire qu’elle génère de nouvelles tâches.                             | **Rename Method** : renommer en `loadTasksFromFile()`. [Issue #29](https://github.com/SLefebvre-UQO/TaskFlow/issues/29) · [PR #42](https://github.com/SLefebvre-UQO/TaskFlow/pull/42)                                                  |
| R2          | Nombres et chaînes magiques                                    | `TaskFlow.java`, lignes 93–106 et 139–161                                                                            | Les chaînes `"1"`, `"2"` et `"3"` représentent les priorités sans définition centrale. Modifier un code demande de retrouver les différentes occurrences.          | **Enum** : conserver le code de sélection avec la priorité. [Issue #30](https://github.com/SLefebvre-UQO/TaskFlow/issues/30) · [PR #43](https://github.com/SLefebvre-UQO/TaskFlow/pull/43)                                             |
| R2          | Code dupliqué                                                  | `TaskFlow.java`, lignes 101–106 et 148–161                                                                           | L’ajout et la modification associent séparément les mêmes codes aux mêmes valeurs de priorité. Les traitements peuvent diverger.                                   | **Enum** et méthode de conversion commune dans `Task.Priority`. [Issue #30](https://github.com/SLefebvre-UQO/TaskFlow/issues/30) · [PR #43](https://github.com/SLefebvre-UQO/TaskFlow/pull/43)                                         |
| R3          | Méthode trop longue                                            | `TaskFlow.java`, `updateTaskDueDate()`, lignes 185–223                                                               | La méthode lit l’identifiant, cherche la tâche, lit la nouvelle date et gère plusieurs cas de validation. Son rôle est difficile à suivre d’un seul coup d’œil.    | **Extract Method** : isoler le traitement de la nouvelle échéance. [Issue #32](https://github.com/SLefebvre-UQO/TaskFlow/issues/32) · [PR #41](https://github.com/SLefebvre-UQO/TaskFlow/pull/41)                                      |
| R3          | Couplage fort entre l’interface et le traitement de l’échéance | `TaskFlow.java`, `updateTaskDueDate()`, lignes 185–223, particulièrement 204–218                                     | La lecture clavier et les règles de parsing, de retrait et de mise à jour sont entremêlées. Changer le dialogue risque d’affecter le traitement de la date.        | **Extract Method** : déplacer le traitement dans `applyDueDateUpdate()`. [Issue #32](https://github.com/SLefebvre-UQO/TaskFlow/issues/32) · [PR #41](https://github.com/SLefebvre-UQO/TaskFlow/pull/41)                                |
| R4          | Classe trop chargée, faible cohésion et couplage fort          | `TaskManager.java`, lignes 11–245                                                                                    | La classe combine gestion des tâches, accès aux fichiers, configuration Gson et sorties console. Plusieurs responsabilités changent ensemble.                      | **Extract Class** : séparer l’interface, la gestion des tâches et la persistance avec `TaskRepository`. [Issue #33](https://github.com/SLefebvre-UQO/TaskFlow/issues/33) · [PR #46](https://github.com/SLefebvre-UQO/TaskFlow/pull/46) |
| R5          | Code dupliqué                                                  | `TaskManager.java`, lignes 28–35 et 165–174                                                                          | La configuration Gson et les adaptateurs `LocalDate` sont créés séparément pour le chargement et la sauvegarde. Une correction doit être appliquée aux deux blocs. | **Extract Method** : mutualiser la configuration dans `createGson()`. [Issue #35](https://github.com/SLefebvre-UQO/TaskFlow/issues/35) · [PR #39](https://github.com/SLefebvre-UQO/TaskFlow/pull/39)                                   |
| R6          | Code dupliqué                                                  | `TaskManager.java`, `updateTaskPriority()`, lignes 232–240, alors que `findTaskById()` existe déjà aux lignes 98–107 | La recherche par identifiant est réécrite dans la modification de priorité. Les deux boucles pourraient finir par appliquer des comportements différents.          | Réutiliser `findTaskById()` dans `updateTaskPriority()`. [Issue #36](https://github.com/SLefebvre-UQO/TaskFlow/issues/36) · [PR #40](https://github.com/SLefebvre-UQO/TaskFlow/pull/40)                                                |

## 3.5 Extraits avant/après des refactorings

### R1 — Renommer `generateTaskList()`

**Avant :**

```java
public TaskManager() {
    this.tasks = generateTaskList();
}

private List<Task> generateTaskList() {
    // Lecture du fichier de données
}
```

**Après :**

```java
public TaskManager() {
    this.tasks = loadTasksFromFile();
}

private List<Task> loadTasksFromFile() {
    // Lecture du fichier de données
}
```

Le nouveau nom décrit le chargement des tâches depuis le fichier.

[Issue #29](https://github.com/SLefebvre-UQO/TaskFlow/issues/29) · [PR #42](https://github.com/SLefebvre-UQO/TaskFlow/pull/42)

### R2 — Centraliser les codes de priorité

**Avant :** les deux chemins associaient directement les chaînes saisies aux priorités.

```java
if ("1".equals(prioritySelection)) {
    priority = Task.Priority.BASSE;
} else if ("3".equals(prioritySelection)) {
    priority = Task.Priority.ELEVEE;
}
```

**Après :** le code est défini une fois avec l’enum et converti par une méthode commune.

```java
BASSE("1", "Basse"),
NORMALE("2", "Normale"),
ELEVEE("3", "Élevée");

public static Priority fromSelectionCode(String code) {
    for (Priority priority : values()) {
        if (priority.selectionCode.equals(code)) {
            return priority;
        }
    }
    return null;
}
```

La saisie vide garde un traitement distinct : elle choisit `NORMALE` à la création et demeure invalide lors d’une modification.

[Issue #30](https://github.com/SLefebvre-UQO/TaskFlow/issues/30) · [PR #43](https://github.com/SLefebvre-UQO/TaskFlow/pull/43)

### R3 — Extraire le traitement de la nouvelle échéance

**Avant :** la méthode d’interface contenait les cas « retirer », date valide, date invalide et saisie vide.

```java
if (dateInput.equalsIgnoreCase("retirer")) {
    taskManager.updateTaskDueDate(id, null);
} else if (!dateInput.isEmpty()) {
    try {
        LocalDate newDueDate = LocalDate.parse(dateInput);
        taskManager.updateTaskDueDate(id, newDueDate);
    } catch (DateTimeParseException e) {
        System.out.println("Erreur : Format de date invalide.");
    }
} else {
    System.out.println("Aucune modification effectuée.");
}
```

**Après :** `updateTaskDueDate()` délègue le traitement de la valeur saisie.

```java
String dateInput = scanner.nextLine().trim();
applyDueDateUpdate(id, dateInput);
```

```java
private void applyDueDateUpdate(int taskId, String dateInput) {
    if (dateInput.equalsIgnoreCase("retirer")) {
        taskManager.updateTaskDueDate(taskId, null);
    } else if (!dateInput.isEmpty()) {
        try {
            LocalDate newDueDate = LocalDate.parse(dateInput);
            taskManager.updateTaskDueDate(taskId, newDueDate);
        } catch (DateTimeParseException e) {
            System.out.println("Erreur : Format de date invalide.");
        }
    } else {
        System.out.println("Aucune modification effectuée.");
    }
}
```

[Issue #32](https://github.com/SLefebvre-UQO/TaskFlow/issues/32) · [PR #41](https://github.com/SLefebvre-UQO/TaskFlow/pull/41)

### R4 — Séparer la console, la gestion des tâches et la persistance JSON

**Avant :** `TaskManager` lisait directement le fichier et configurait Gson.

```java
private List<Task> generateTaskList() {
    String json = new String(
            Files.readAllBytes(Paths.get(JSON_FILE)),
            StandardCharsets.UTF_8);

    Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, /* adaptateur */)
            .create();

    Task[] taskArray = gson.fromJson(json, Task[].class);
    // Conversion des tâches
}
```

**Après :** la persistance est déléguée à `TaskRepository`.

```java
private final TaskRepository repository;

public TaskManager(TaskRepository repository) {
    this.repository = repository;
    this.tasks = new ArrayList<>();
}

public void loadTasks() throws IOException {
    List<Task> loaded = repository.loadTasks();
    // Mise à jour de l’état métier
}

public void saveTasks() throws IOException {
    repository.saveTasks(tasks);
}
```

[Issue #33](https://github.com/SLefebvre-UQO/TaskFlow/issues/33) · [PR #46](https://github.com/SLefebvre-UQO/TaskFlow/pull/46)

### R5 — Mutualiser la configuration Gson de `LocalDate`

**Avant :** les adaptateurs `LocalDate` étaient déclarés dans le chargement et la sauvegarde.

```java
Gson gson = new GsonBuilder()
        .registerTypeAdapter(LocalDate.class, localDateSerializer)
        .registerTypeAdapter(LocalDate.class, localDateDeserializer)
        .create();
```

**Après :** la configuration est regroupée dans une méthode appelée par les deux opérations.

```java
private Gson createGson() {
    return new GsonBuilder()
            .setPrettyPrinting()
            .serializeNulls()
            .registerTypeAdapter(LocalDate.class, localDateSerializer)
            .registerTypeAdapter(LocalDate.class, localDateDeserializer)
            .create();
}
```

```java
Gson gson = createGson();
```

[Issue #35](https://github.com/SLefebvre-UQO/TaskFlow/issues/35) · [PR #39](https://github.com/SLefebvre-UQO/TaskFlow/pull/39)

### R6 — Réutiliser `findTaskById()`

**Avant :** `updateTaskPriority()` parcourait lui-même la liste.

```java
for (Task task : tasks) {
    if (task.getId() == id) {
        task.setPriority(priority);
        return true;
    }
}
```

**Après :** la méthode réutilise la recherche déjà présente dans `TaskManager`.

```java
Task task = findTaskById(id);

if (task != null) {
    task.setPriority(priority);
    return true;
}
```

[Issue #36](https://github.com/SLefebvre-UQO/TaskFlow/issues/36) · [PR #40](https://github.com/SLefebvre-UQO/TaskFlow/pull/40)
