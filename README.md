# TaskFlow - Gestionnaire de tâches en ligne de commande

## 1. Présentation et équipe

**TaskFlow** est un gestionnaire de tâches en ligne de commande développé en Java. Il permet de créer et consulter des tâches, de suivre leur état, de modifier leur priorité ou leur échéance, et de conserver les données dans un fichier JSON.

**Équipe de développement (Équipe 18) :**

- **Sébastien Lefebvre** – Développement, documentation, coordination générale et suivi GitHub
- **Ramatoulaye Bah** – Développement, gestion du backlog et des issues
- **Aissatou Billy Diallo** – Développement, assurance qualité et revues de code

---

## 2. Fonctionnalités disponibles

Les fonctionnalités disponibles sont :

- Ajouter une tâche avec un titre obligatoire, une priorité (Basse, Normale ou Élevée) et une échéance facultative au format `AAAA-MM-JJ`. La priorité est « Normale » par défaut; l'identifiant et le statut « À faire » sont attribués automatiquement.
- Afficher la liste des tâches avec leur identifiant, titre, priorité, échéance et statut.
- Marquer une tâche comme terminée.
- Modifier la priorité d'une tâche.
- Ajouter, modifier ou retirer l'échéance d'une tâche.
- Sauvegarder explicitement les tâches dans un fichier JSON et les recharger automatiquement au démarrage.

---

## 3. Prérequis

- JDK 27 installé.
- Une connexion Internet au premier lancement du Maven Wrapper, pour télécharger Maven et Gson.

## 4. Compilation et exécution

Depuis la racine du projet, construire le JAR exécutable :

```bash
./mvnw clean package
```

## 5. Exemple d'utilisation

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
0. Quitter
=================================

Votre choix : 1

--- AJOUTER UNE TÂCHE ---
Titre de la tâche (obligatoire) : Préparer le poste de travail
Priorité [1: Basse, 2: Normale, 3: Élevée] (Défaut = 2) : 3
Échéance (AAAA-MM-JJ, appuyez sur Entrée pour ignorer) : 2026-11-01
Succès : Tâche ajoutée avec l'identifiant 1 (Échéance : 2026-11-01)
```

## 6. Données et persistance

- **Emplacement :** `data/tasks.json`, relatif au répertoire depuis lequel l'application est lancée.
- **Format :** tableau JSON contenant l'identifiant, le titre, la priorité, l'échéance et le statut de chaque tâche.
- Au démarrage, TaskFlow charge automatiquement le fichier s'il existe; sinon, l'application démarre avec une liste vide.
- Pour enregistrer les changements, choisir **6. Sauvegarder les données**. La sauvegarde n'est pas automatique à la fermeture.
