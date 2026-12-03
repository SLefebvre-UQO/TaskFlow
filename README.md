# TaskFlow - Gestionnaire de tâches en ligne de commande

## 1. Présentation et équipe

**TaskFlow** est un gestionnaire de tâches en ligne de commande développé en Java. Il permet de créer et consulter des tâches, de suivre leur état, de modifier leur priorité ou leur échéance, d’exporter les tâches vers Excel et de conserver les données dans un fichier JSON.

**Équipe de développement (Équipe 18) :**

- **Sébastien Lefebvre** – Développement, documentation, coordination générale et suivi GitHub
- **Ramatoulaye Bah** – Développement, gestion du backlog et des issues
- **Aissatou Billy Diallo** – Développement, assurance qualité et revues de code

**Release :** [TaskFlow v1.1.0](https://github.com/SLefebvre-UQO/TaskFlow/releases/tag/v1.1.0)

---

## 2. Fonctionnalités disponibles

Les fonctionnalités disponibles sont :

- Ajouter une tâche avec un titre obligatoire, une priorité (Basse, Normale ou Élevée) et une échéance facultative au format `AAAA-MM-JJ`. La priorité est « Normale » par défaut; l’identifiant et le statut « À faire » sont attribués automatiquement.
- Afficher la liste des tâches avec leur identifiant, titre, priorité, échéance et statut.
- Marquer une tâche comme terminée.
- Modifier la priorité d’une tâche.
- Ajouter, modifier ou retirer l’échéance d’une tâche.
- Sauvegarder explicitement les tâches dans un fichier JSON et les recharger automatiquement au démarrage.
- Exporter les tâches vers un fichier Excel `.xlsx`.
- Consigner les événements de l’application dans un fichier journal.

---

## 3. Prérequis et version du JDK

- **JDK 27** installé, avec `java` accessible dans le terminal.
- Une connexion Internet au premier build pour télécharger Maven et les dépendances.

Le Maven Wrapper est inclus dans le dépôt. Il n’est pas nécessaire d’installer Maven séparément. Gson, Apache POI et les dépendances de journalisation sont téléchargés automatiquement à partir du `pom.xml`.

---

## 4. Instructions de compilation et d’exécution

Depuis la racine du projet, construire le JAR exécutable :

Linux ou macOS :

```bash
./mvnw clean package
```

Windows PowerShell :

```powershell
.\mvnw.cmd clean package
```

Le JAR est créé dans `target/`. Pour lancer l’application :

```bash
java -jar target/taskflow-1.1.0.jar
```

Le JAR contient les dépendances de l’application; Java suffit pour le lancer.

---

## 5. Exemple d’utilisation

```text
=================================
       TASKFLOW - Gestion des tâches
=================================
1. Ajouter une tâche
2. Afficher les tâches
3. Marquer une tâche comme terminée
4. Modifier la priorité d'une tâche
5. Gérer / Modifier l'échéance d'une tâche
6. Sauvegarder les données
7. Exporter les tâches vers Excel
0. Quitter
=================================

Votre choix : 1

--- AJOUTER UNE TÂCHE ---
Titre de la tâche (obligatoire) : Préparer le poste de travail
Priorité [1: Basse, 2: Normale, 3: Élevée] (Défaut = 2) : 3
Échéance (AAAA-MM-JJ, appuyez sur Entrée pour ignorer) : 2026-11-01
Succès : Tâche ajoutée avec l'identifiant 1 (Échéance : 2026-11-01)
```

Pour exporter les tâches, choisir **7. Exporter les tâches vers Excel** et saisir un nom de fichier. Si aucun nom n’est fourni, le fichier `taches.xlsx` est utilisé.

---

## 6. Données et persistance

- **Données :** `data/tasks.json`, relatif au répertoire depuis lequel l’application est lancée.
- **Format :** tableau JSON contenant l’identifiant, le titre, la priorité, l’échéance et le statut de chaque tâche.
- Au démarrage, TaskFlow charge automatiquement le fichier s’il existe; sinon, l’application démarre avec une liste vide.
- Pour enregistrer les changements, choisir **6. Sauvegarder les données**. La sauvegarde n’est pas automatique à la fermeture.
- Le format JSON de TaskFlow 1.1.0 reste compatible avec les tâches de la version 1.0.0. Pour retrouver les tâches du MP1, conserver le fichier précédent à l’emplacement `data/tasks.json`.
- **Journal :** les événements de l’application sont enregistrés dans `logs/taskflow.log`.
- **Export Excel :** le fichier `.xlsx` est créé dans le répertoire courant. L’extension `.xlsx` est ajoutée au nom saisi si elle est absente.

## 7. Limites connues

- Les changements ne sont pas sauvegardés automatiquement à la fermeture : choisir l’option **6. Sauvegarder les données** pour les conserver.
- Il n’est pas possible de supprimer une tâche ni de modifier son titre après sa création.
- Les résultats des vérifications sont consignés dans [`docs/verification.md`](docs/verification.md).
