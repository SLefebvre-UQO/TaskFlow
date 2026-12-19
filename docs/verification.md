# Vérification de TaskFlow 1.2.0

Date de vérification — 19 décembre 2026

Les essais portent sur la construction, les tests automatisés, les règles de gestion, la configuration par environnement, la persistance, les exports et le résumé des tâches de TaskFlow 1.2.0.

## Environnement

- Système de vérification locale — Windows avec PowerShell.
- JDK — 27 (build `27+35-2325`).
- Maven Wrapper — Maven 3.10.0.
- Sources — base `8e89b4e` de la branche de finalisation, avec le POM 1.2.0, le Dockerfile corrigé et le raccordement du chemin de données à `AppConfig`.
- Artefact vérifié — `target/taskflow-1.2.0.jar`.

Les essais locaux ont été réalisés à partir d'une copie propre des fichiers de construction et des sources, avec des fichiers JSON, des classeurs et des clés de démonstration réservés aux vérifications. Le Maven Wrapper a été exécuté sous Windows. Git Bash était inaccessible dans l'environnement de vérification et les commandes Bash présentées correspondent au workflow et à leur équivalent PowerShell.

## 1. Construction Maven et tests JUnit

Depuis la racine de TaskFlow, utilisez la commande suivante avec Git Bash, Linux ou macOS.

```bash
./mvnw clean verify
```

La vérification a été exécutée sous Windows PowerShell avec le cache Maven.

```powershell
.\mvnw.cmd clean verify
```

**Résultat attendu** — La construction réussit, les tests sont exécutés et Maven produit le rapport JaCoCo et le JAR exécutable.

**Résultat observé** — Maven affiche `BUILD SUCCESS`. Les fichiers `target/taskflow-1.2.0.jar` et `target/site/jacoco/index.html` sont présents.

Les résultats des tests sont les suivants.

| Classe de test | Cas exécutés | Échecs | Erreurs | Ignorés |
| --- | ---: | ---: | ---: | ---: |
| `TaskTest` | 8 | 0 | 0 | 0 |
| `TaskManagerTest` | 12 | 0 | 0 | 0 |
| `TaskPersistenceTest` | 5 | 0 | 0 | 0 |
| `AppConfigTest` | 5 | 0 | 0 | 0 |
| `TaskReportServiceTest` | 4 | 0 | 0 | 0 |
| **Total** | **34** | **0** | **0** | **0** |

Le décompte comprend chaque invocation des tests paramétrés. Le manifeste du JAR indique `TaskFlow` comme classe principale. Le JAR contient les fichiers de configuration et les dépendances d'exécution. La vérification de son contenu confirme l'exclusion de JUnit et de tout fichier `.env`.

### Couverture des lignes mesurée avec JaCoCo

| Classe | Lignes couvertes | Lignes totales | Couverture |
| --- | ---: | ---: | ---: |
| `Task` | 27 | 30 | 90,00 % |
| `Task.Priority` | 13 | 14 | 92,86 % |
| `Task.Status` | 7 | 7 | 100,00 % |
| `TaskManager` | 71 | 88 | 80,68 % |
| `TaskRepository` | 47 | 54 | 87,04 % |
| `AppConfig` | 49 | 54 | 90,74 % |
| `TaskReportService` | 22 | 22 | 100,00 % |
| `ExcelExporter` | 51 | 60 | 85,00 % |
| **Total des classes hors console** | **287** | **329** | **87,23 %** |
| `TaskFlow` (interface console) | 0 | 247 | 0,00 % |
| **Total du rapport JaCoCo** | **287** | **576** | **49,83 %** |

Les huit classes mesurées hors interface console dépassent individuellement le seuil de 70 % des lignes. La console, essentiellement exercée par les scénarios d'exécution du JAR, explique la différence avec le total du rapport produit par les tests JUnit.

**Conclusion** — Réussite de la construction, des 34 tests JUnit et de l'objectif de couverture hors console.

## 2. Démarrage du JAR et scénario d'intégration continue

Le fichier `verification/scenarios/smoke.in` contient le choix `0` pour démarrer TaskFlow et fermer le programme proprement. Le workflow exécute le JAR avec le profil `test` et une clé de rapports fournie par l'environnement. Il compare la sortie avec `verification/scenarios/smoke.expected`.

Depuis la racine d'une copie du projet, le scénario peut être reproduit dans Git Bash avec une valeur de démonstration.

```bash
APP_ENV=test RAPPORTS_CLE=cle-de-demonstration java -jar target/taskflow-1.2.0.jar < verification/scenarios/smoke.in > target/scenario.out
diff -u verification/scenarios/smoke.expected target/scenario.out
```

**Résultat attendu** — Le menu contient les choix 1 à 8 et 0. La fermeture est annoncée proprement et la comparaison se termine avec un code 0.

**Résultat observé** — Le JAR se termine avec un code 0. La comparaison locale confirme une sortie identique à `smoke.expected` après normalisation des fins de ligne Windows.

**Conclusion** — Réussite du démarrage du JAR de livraison et du scénario CI reproduit localement.

## 3. Non-régression des règles de gestion

Le scénario utilisé pour vérifier la version précédente a été rejoué sur TaskFlow 1.2.0 avec une liste vide et un chemin JSON de test.

```text
1
Rapport de test
3
2026-12-15
2
4
1
1
5
1
2026-12-20
3
1
6
0
```

Il ajoute une tâche, l'affiche, modifie sa priorité et son échéance, la marque comme terminée, la sauvegarde puis ferme l'application.

**Résultat attendu** — La tâche sauvegardée porte l'identifiant 1, la priorité Basse, l'échéance du 20 décembre 2026 et le statut Terminée.

**Résultat observé** — Le fichier JSON contient exactement les valeurs suivantes.

```json
[
  {
    "id": 1,
    "title": "Rapport de test",
    "priority": "BASSE",
    "dueDate": "2026-12-20",
    "status": "TERMINEE"
  }
]
```

Lors d'un deuxième lancement depuis un autre répertoire de travail, avec la même valeur de `TASKFLOW_DONNEES`, le choix `2` affiche la tâche sauvegardée.

**Conclusion** — Réussite des règles de gestion et de la persistance entre deux lancements du JAR.

## 4. Compatibilité des données JSON

Les données suivantes, issues du format utilisé pour les vérifications de TaskFlow 1.0.0, sont placées dans le fichier de données du scénario.

```json
[
  {
    "id": 1,
    "title": "MP1 preserved",
    "priority": "NORMALE",
    "dueDate": "2026-12-05",
    "status": "A_FAIRE"
  },
  {
    "id": 2,
    "title": "MP1 done",
    "priority": "ELEVEE",
    "dueDate": null,
    "status": "TERMINEE"
  }
]
```

Le scénario sélectionne `2`, `6` et `0` pour charger, afficher, sauvegarder et quitter.

**Résultat attendu** — Les identifiants, titres, priorités, échéances et statuts restent identiques après relecture et sauvegarde.

**Résultat observé** — Les deux tâches sont affichées et leurs valeurs JSON sont conservées.

Un essai supplémentaire utilise un fichier JSON tronqué. TaskFlow journalise une `JsonSyntaxException` et s'arrête avant l'affichage du menu. Le processus se termine avec le code 0 dans ce cas.

**Conclusion** — Compatibilité du format historique et interruption du démarrage en cas de données corrompues vérifiées.

## 5. Configuration par environnement

### Profils dev et test

Deux lancements ont été réalisés dans le même répertoire avec `APP_ENV=dev`, puis `APP_ENV=test` et une clé fictive. Chaque lancement permet de sauvegarder des tâches, de créer un classeur et d'afficher le résumé des tâches.

| Élément vérifié | Profil dev | Profil test |
| --- | --- | --- |
| Fichier JSON | `data/tasks-dev.json` | `data/tasks-test.json` |
| Répertoire d'exports | `exports/dev` | `exports/test` |
| URL des rapports | `http://localhost:8080/rapports/dev` | `https://test.taskflow.example/rapports` |

**Résultat observé** — Chaque profil utilise son propre fichier JSON, son dossier d'exports et son URL. Une tâche créée dans le profil dev est absente de la liste du profil test. Le profil prod est également couvert par `AppConfigTest` pour ses chemins et son URL par défaut.

### Priorités de configuration

La propriété Java est prioritaire sur une variable d'environnement non vide, puis sur les fichiers de propriétés du profil et sur les propriétés communes.

**Résultat observé** — Les propriétés `-Dtaskflow.donnees`, `-Dtaskflow.exports`, `-Drapports.url` et `-Drapports.cle` pilotent les emplacements et les valeurs réellement utilisés par le JAR. Le constructeur de TaskFlow transmet le chemin résolu par `AppConfig` au dépôt de tâches.

### Refus d'une configuration invalide

Trois cas ont été testés avec le JAR.

| Cas | Résultat observé |
| --- | --- |
| `RAPPORTS_CLE` absente | Message de configuration invalide et code de sortie 1 |
| `RAPPORTS_CLE` vide ou blanche | Message de configuration invalide et code de sortie 1 |
| `APP_ENV=staging` | Message indiquant que l'environnement est inconnu et code de sortie 1 |

**Conclusion** — Réussite de l'isolation des profils, de l'ordre de priorité de configuration et de la validation des valeurs obligatoires.

## 6. Export Excel

### Export nominal

Les données utilisées comprennent deux tâches.

- `Excel Alpha`, priorité Normale, échéance `2026-12-10`, statut À faire.
- `Excel Beta`, priorité Élevée, sans échéance, statut Terminée.

L'export a été lancé avec le choix `7` et le nom `verification-export`. Le dossier a été sélectionné avec la variable `TASKFLOW_EXPORTS`.

**Résultat attendu** — Le classeur contient l'en-tête et les deux tâches avec leurs valeurs.

**Résultat observé** — Le fichier `verification-export.xlsx` est généré dans le répertoire configuré. La relecture des cellules du classeur confirme les valeurs suivantes.

| ID | Titre | Priorité | Échéance | Statut |
| ---: | --- | --- | --- | --- |
| 1 | Excel Alpha | Normale | 2026-12-10 | À faire |
| 2 | Excel Beta | Élevée | | Terminée |

### Export d'une liste vide

L'export est lancé sans nom de fichier, avec une liste vide. Le fichier `taches.xlsx` est créé dans le répertoire d'exports et contient uniquement l'en-tête.

### Échec d'un export

Avec un répertoire d'exports configuré, le nom de fichier fourni est `parent-inexistant/sous-dossier/export.xlsx`.

**Résultat observé** — TaskFlow refuse le chemin, affiche un message invitant à saisir un nom de fichier Excel et consigne l'événement en niveau `ERROR`. Le menu reste accessible et aucun classeur n'est créé.

**Conclusion** — Les exports nominaux et vides ainsi que le rejet d'un chemin de sortie invalide sont conformes.

## 7. Résumé des tâches et simulation de rapport

À la date de vérification du 19 décembre 2026, les deux tâches de l'export nominal sont utilisées pour générer le résumé avec le choix `8`.

**Résultat attendu et observé**

```text
===== RÉSUMÉ DES TÂCHES =====
Total des tâches : 2
À faire : 1
Terminées : 1
En retard : 1
```

La tâche à faire dont l'échéance précède la date de vérification est comptabilisée en retard. La tâche terminée reste comptabilisée parmi les tâches terminées.

La simulation d'envoi affiche ensuite l'URL associée au profil test. La clé utilisée est représentée par un préfixe d'au plus quatre caractères suivi de quatre astérisques. L'essai a utilisé une clé fictive et la sortie confirme le caractère simulé de l'envoi.

**Conclusion** — Les compteurs du résumé et la simulation de rapport sont conformes.

## 8. Journalisation

Le scénario nominal a permis de vérifier le journal `logs/taskflow.log`.

**Résultat attendu** — Les événements de démarrage, gestion des tâches, sauvegarde, export et fermeture sont journalisés. Les titres témoins et la clé complète de démonstration sont exclus des événements. Le pont Log4j vers SLF4J permet à Apache POI d'utiliser la journalisation prévue.

**Résultat observé** — Les événements attendus sont présents dans le fichier journal. Les titres témoins et la clé complète de démonstration sont absents du journal. La sortie de l'export Excel ne contient aucun message d'erreur de configuration Log4j.

**Conclusion** — Réussite des vérifications de journalisation et de l'intégration Apache POI.

## 9. Docker et Docker Compose

La version du JAR produite par Maven correspond au fichier copié par le Dockerfile, soit `target/taskflow-1.2.0.jar`. Le Dockerfile utilise le JRE Temurin 27.

Dans la copie de vérification, une configuration Compose avec les valeurs `/app/data/tasks.json` et `/app/exports` a été contrôlée. Le service `taskflow` est reconnu, ainsi que le volume nommé `data` sur `/app/data` et le montage du dossier `./exports` vers `/app/exports`. Le nom du volume dépend du nom du projet Compose.

Les commandes de contrôle de bout en bout, depuis la racine de la copie avec son fichier `.env` configuré, sont les suivantes.

```bash
docker build -t taskflow:1.2.0 .
docker compose -p taskflow-verification config --quiet
docker compose -p taskflow-verification run --rm taskflow
```

Le scénario ajoute une tâche, la sauvegarde avec le choix `6`, crée un classeur avec le choix `7` et quitte avec `0`.

Un deuxième lancement avec la même commande doit afficher la tâche sauvegardée avec le choix `2`. Le contrôle du volume peut être effectué avec `docker volume inspect taskflow-verification_data` et le classeur doit être présent dans `exports/` sur l'hôte.

Après ce scénario de vérification, la commande `docker compose -p taskflow-verification down -v` supprime le volume nommé du projet de test. Le classeur exporté reste dans le dossier monté sur l'hôte.

**Résultat observé** — La configuration Compose a été validée et le JAR requis est présent. La documentation Word contient une capture d'un classeur exporté puis ouvert dans Excel. Le moteur Docker Linux était inaccessible pour cette nouvelle vérification locale. La construction effective de l'image et les opérations sur son volume nécessitent un moteur Docker démarré.

## 10. Vérification du pipeline GitHub Actions et de la livraison

Le scénario CI a été reproduit localement avec succès (section 2). Le workflow [ci.yml](../.github/workflows/ci.yml) prévoit notamment les contrôles Maven, la comparaison du scénario et la publication des artefacts `taskflow-jar` et `jacoco-report`.

Les captures de l'équipe intégrées à [Documentation_TaskFlow.docx](Documentation_TaskFlow.docx) montrent les exécutions CI réussies n° 18 sur la PR [#68](https://github.com/SLefebvre-UQO/TaskFlow/pull/68) et n° 19 sur `main` (commit `8e89b4e`), ainsi que les deux artefacts attendus. Une autre capture illustre un échec du job `build` avec un code 1. Ces captures fournissent les preuves de fonctionnement des contrôles et du signalement d'un échec.

Le job de publication du workflow envoie l'image sur `ghcr.io/slefebvre-uqo/taskflow` après un push sur `main` réussi. Il utilise les étiquettes correspondant au numéro du run et au SHA du commit. Pour vérifier une mise à jour ou un retour arrière, utilisez les références exactes des deux images dans GitHub Packages et conservez le même volume nommé.

Le JAR exécutable de la version 1.2.0 construit localement démarre avec Java 27 seul (section 2). Le contrôle du JAR publié consiste à télécharger l'artefact de la release puis à le lancer avec Java 27. Le bilan du 19 décembre porte sur le JAR construit localement.

## Bilan

Les 34 cas JUnit et les 11 scénarios d'exécution locale ont réussi avec le JAR TaskFlow 1.2.0. La couverture des classes hors interface console atteint 87,23 % des lignes et chaque classe concernée dépasse 70 %. La configuration Compose correspond aux emplacements persistants de données et d'exports.

Les preuves d'intégration continue sont consignées dans le document Word. Les opérations Docker et GHCR de la livraison doivent être reproduites dans un environnement ayant accès au moteur et au registre.
