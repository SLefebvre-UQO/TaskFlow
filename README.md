# TaskFlow - Gestionnaire de tâches en ligne de commande

## 1. Présentation et équipe

**TaskFlow** est un outil interne développé en Java en ligne de commande pour la gestion et le suivi des tâches. Cette première version pose le socle de l'application avec la fonctionnalité d'ajout de tâches.

**Équipe de développement (Équipe 18) :**

- **Sébastien Lefebvre** – Coordination générale et suivi GitHub
- **Ramatoulaye Bah** – Gestion du Backlog et des Issues
- **Aissatou Billy Diallo** – Développement et architecture technique
- **[Nom du membre 4]** – Assurance qualité, tests et revues de code
- **[Nom du membre 5]** – Documentation et vérifications

---

## 2. Fonctionnalités disponibles

À ce stade du projet, la fonctionnalité disponible est :

- **US-01 : Ajout d'une tâche valide** – Permet à l'utilisateur d'ajouter une nouvelle tâche en saisissant un titre obligatoire, une priorité (Basse, Normale, Élevée) et une échéance facultative au format `AAAA-MM-JJ`. L'application attribue automatiquement un identifiant unique et le statut « À faire ».

---

## 3. Prérequis et version du JDK

- **Langage / JDK :** Java 27 (ou version supérieure).
- **Outils requis :** `javac` et `java` configurés dans le système.
- **Dépendances :** com.google.gson.Gson (Pour la gestion du format JSON).

---

## 4. Instructions de compilation et d'exécution

Depuis la racine du projet :

### Étape 1 : Compilation

```bash
javac -d bin -encoding UTF-8  src/*.java
```

### Étape 2 : Exécution

```bash
java -cp bin TaskFlow
```

---

## 5. Exemple d'utilisation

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

## 6. Emplacement et format du fichier de données

- **Emplacement :** `./data/tasks.json` (prévu pour les prochaines itérations de persistance).
- **Format :** Fichier en format JSON, permettant une transaction facile et rapide entre l'application et le système de persistance.

---

## 7. Fonctionnement de la sauvegarde et du chargement

- _Note :_ La sauvegarde et le chargement automatique sont prévus dans le cadre du développement de l'application

---

## 8. Limites et anomalies connues

- La fonctionnalité de suppression, modification et affichage des tâches n'est pas encore implémentée.
