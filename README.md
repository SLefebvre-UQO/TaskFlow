# TaskFlow - Gestionnaire de Tâches en Ligne de Commande

## 1. Présentation et Équipe

**TaskFlow** est un outil interne développé en Java en ligne de commande pour la gestion et le suivi des tâches[cite: 2]. Cette première version pose le socle de l'application avec la fonctionnalité d'ajout de tâches.

**Équipe de développement (Équipe 18) :**

- **Sébastien Lefebvre** – Coordination générale et suivi GitHub
- **Ramatoulaye Bah** – Gestion du Backlog et des Issues
- **Aissatou Billy Diallo** – Développement et architecture technique
- **[Nom du membre 4]** – Assurance qualité, tests et revues de code
- **[Nom du membre 5]** – Documentation et vérifications

---

## 2. Fonctionnalités Disponibles

À ce stade du projet, la fonctionnalité disponible est :

- **US-01 : Ajout d'une tâche valide** – Permet à l'utilisateur d'ajouter une nouvelle tâche en saisissant un titre obligatoire, une priorité (Basse, Normale, Élevée) et une échéance facultative au format `AAAA-MM-JJ`. L'application attribue automatiquement un identifiant unique et le statut « À faire ».

---

## 3. Prérequis et Version du JDK

- **Langage / JDK :** Java 27 (ou version supérieure).
- **Outils requis :** `javac` et `java` configurés dans le système.
- **Dépendances :** Aucune bibliothèque externe (bibliothèque standard Java uniquement).

---

## 4. Instructions de Compilation et d'Exécution

Depuis la racine du projet :

### Étape 1 : Compilation

```bash
javac -d bin -encoding UTF-8  src/*.java
```

### Étape 2 : Exécution

```bash
java -cp bin TaskFlowApp
```

---

## 5. Exemple d'Utilisation

```text
=================================
       TASKFLOW - MENU
=================================
1. Ajouter une tâche
0. Quitter
=================================

Votre choix : 1

--- AJOUTER UNE TÂCHE ---
Titre de la tâche (obligatoire) : Préparer le poste de travail
Priorité [1: Basse, 2: Normale, 3: Élevée] (Défaut = 2) : 3
Échéance (AAAA-MM-JJ, appuyez sur Entrée pour ignorer) : 2026-11-01
Succès : Tâche ajoutée avec l'identifiant 1.
```

---

## 6. Emplacement et Format du Fichier de Données

- **Emplacement :** `./data/tasks.txt` (prévu pour les prochaines itérations de persistance).
- **Format :** `ID|Titre|Priorité|Échéance|Statut`.

---

## 7. Fonctionnement de la Sauvegarde et du Rechargement

- _Note :_ La sauvegarde et le rechargement automatique sont prévus dans le cadre du développement de l'application

---

## 8. Limites et Anomalies Connues

- La fonctionnalité de suppression, modification et affichage des tâches n'est pas encore implémentée.
