# TaskFlow - Gestionnaire de tâches en ligne de commande

## 1. Présentation et équipe

**TaskFlow** est un gestionnaire de tâches en ligne de commande développé en Java. Il permet de créer et consulter des tâches, de suivre leur état, de modifier leur priorité ou leur échéance, de générer un résumé, d'exporter les tâches vers Excel et de conserver les données dans un fichier JSON.

**Équipe de développement (Équipe 18) :**

- **Sébastien Lefebvre** – Développement, documentation, coordination générale et suivi GitHub
- **Ramatoulaye Bah** – Développement, gestion du backlog et des issues
- **Aissatou Billy Diallo** – Développement, assurance qualité et revues de code

**Release :** [TaskFlow v1.2.0](https://github.com/SLefebvre-UQO/TaskFlow/releases/tag/v1.2.0)

**Documentation complète** : [Documentation_TaskFlow.docx](docs/Documentation_TaskFlow.docx)

---

## 2. Fonctionnalités disponibles

Les fonctionnalités disponibles sont :

- Ajouter une tâche avec un titre obligatoire, une priorité (Basse, Normale ou Élevée) et une échéance facultative au format `AAAA-MM-JJ`. La priorité est « Normale » par défaut. L'identifiant et le statut « À faire » sont attribués automatiquement.
- Afficher la liste des tâches avec leur identifiant, titre, priorité, échéance et statut.
- Marquer une tâche comme terminée.
- Modifier la priorité d'une tâche.
- Ajouter, modifier ou retirer l'échéance d'une tâche.
- Sauvegarder explicitement les tâches dans un fichier JSON et les recharger automatiquement au démarrage.
- Exporter les tâches dans un fichier Excel `.xlsx`.
- Générer un résumé des tâches à faire, terminées et en retard, puis simuler l'envoi du rapport.
- Utiliser une configuration adaptée aux environnements `dev`, `test` et `prod`.
- Consigner les événements de l'application dans un fichier journal.
- Exécuter TaskFlow dans Docker avec des données et des exports persistants.

---

## 3. Prérequis et version du JDK

- **JDK 27** avec `java` accessible dans le terminal.
- Git pour récupérer le projet.
- Une connexion Internet au premier build pour télécharger Maven et les dépendances.
- Docker avec Docker Compose pour l'exécution conteneurisée.

Le Maven Wrapper inclus dans le dépôt utilise Maven 3.10.0. Il télécharge automatiquement les dépendances déclarées dans le `pom.xml`, notamment Gson, Apache POI, Logback et JUnit.

---

## 4. Instructions de compilation et d'exécution

### Construction et tests

Construisez le projet depuis sa racine avec Git Bash, Linux ou macOS.

```bash
./mvnw clean verify
```

Sous Windows PowerShell, utilisez la commande suivante.

```powershell
.\mvnw.cmd clean verify
```

Le résultat attendu est `BUILD SUCCESS`. La construction de la version 1.2.0 produit le JAR exécutable et le rapport de couverture JaCoCo aux emplacements suivants.

- `target/taskflow-1.2.0.jar`
- `target/site/jacoco/index.html`

La suite compte 34 cas de test JUnit. Les vérifications de cette version sont détaillées dans [docs/verification.md](docs/verification.md).

### Lancement local

TaskFlow exige une clé de rapports non vide au démarrage. La clé peut être fournie via la variable d'environnement `RAPPORTS_CLE` ou la propriété Java `rapports.cle`.

La commande suivante démarre le profil de développement avec une clé fictive de démonstration.

```bash
java "-Dapp.env=dev" "-Drapports.cle=cle-de-demonstration" -jar target/taskflow-1.2.0.jar
```

Le menu principal s'affiche. Le JAR contient les dépendances d'exécution de l'application et peut être exécuté avec Java 27.

---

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
7. Exporter les tâches vers Excel
8. Générer le résumé des tâches
0. Quitter
=================================

Votre choix : 1

--- AJOUTER UNE TÂCHE ---
Titre de la tâche (obligatoire) : Préparer le poste de travail
Priorité [1: Basse, 2: Normale, 3: Élevée] (Défaut = 2) : 3
Échéance (AAAA-MM-JJ, appuyez sur Entrée pour ignorer) : 2026-12-31
Succès : Tâche ajoutée avec l'identifiant 1 (Échéance : 2026-12-31)
```

Choisissez **6. Sauvegarder les données** pour conserver les changements, **7. Exporter les tâches vers Excel** pour créer un classeur et **8. Générer le résumé des tâches** pour consulter le bilan et la simulation d'envoi.

---

une valeur non vide.

Démarrez Docker en mode conteneurs Linux, puis exécutez.

```bash
mkdir -p exports
docker compose config --quiet
docker compose build taskflow
docker compose run --rm taskflow
```

L'image locale `taskflow:1.2.0` utilise un JRE Eclipse Temurin 27. Le volume nommé `data` monté sur `/app/data` conserve les tâches sauvegardées lorsque le conteneur quitte ou est supprimé. Le dossier `exports/` sur l'hôte conserve les classeurs Excel.

Les données restent disponibles aux lancements suivants avec la même configuration Compose. La commande `docker compose down -v` réinitialise le projet Compose en supprimant également son volume de données.

---

## 9. Intégration continue et livraison

Le workflow GitHub Actions [CI TaskFlow](.github/workflows/ci.yml) exécute les contrôles Maven et un scénario de vérification du JAR lors des pull requests vers `main` et des pushes sur `main`. Il met à disposition les artefacts `taskflow-jar` et `jacoco-report`.

Après un push sur `main` et la réussite du job de construction, le pipeline publie l'image Docker sur GitHub Container Registry (`ghcr.io/slefebvre-uqo/taskflow`), avec les étiquettes du numéro d'exécution et du SHA du commit.

---

## 10. Limites connues

- Les changements sont enregistrés via la commande **6. Sauvegarder les données**. Celle-ci doit être utilisée avant la fermeture pour conserver les modifications.
- Le titre d'une tâche reste fixe après sa création et la suppression d'une tâche n'est pas disponible dans le menu.
- L'envoi de rapports est simulé à partir de l'URL et de la clé configurées.

## 11. Documentation

- [Documentation complète de TaskFlow 1.2.0 (Word)](docs/Documentation_TaskFlow.docx)
- [Construction Maven, tests et Docker](docs/build.md)
- [Organisation et contributions de l'équipe](docs/organisation.md)
- [Résultats des vérifications](docs/verification.md)
- [Refactorings](docs/refactoring.md)
