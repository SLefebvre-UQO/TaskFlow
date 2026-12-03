# Vérification de TaskFlow 1.1.0

Date : 2026-12-03

Les vérifications ci-dessous sont manuelles ou scriptées.

## Environnement

- JDK : 27.0.1
- Système : Windows, PowerShell
- Référence : sources Java du tag GitHub `v1.0.0`, ensuite compilées.
- Version vérifiée : JAR `taskflow-1.1.0.jar`.

## 1. Non-régression par rapport à v1.0.0

**Données utilisées :** liste vide au départ. Le même scénario a été joué sur la référence v1.0.0 et sur le JAR Maven actuel :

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

Ce scénario ajoute une tâche, l’affiche, modifie sa priorité et son échéance, la marque comme terminée, puis sauvegarde les données.

**Résultat attendu :** les opérations fonctionnent et la tâche sauvegardée possède les mêmes valeurs dans les deux versions.

**Résultat observé :** les deux programmes se terminent avec le code 0. Les fichiers JSON sauvegardés sont identiques. Les sorties console sont identiques.

**Conclusion :** réussite; comportement et données vérifiés.

## 2. Rechargement des données de v1.0.0

**Données utilisées :** fichier `data/tasks.json` généré et sauvegardé par le programme v1.0.0 avec deux tâches :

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

Le JAR actuel a chargé les tâches, les a affichées, puis les a sauvegardées avec les choix `2`, `6`, `0`.

**Résultat attendu :** les tâches et leurs champs sont conservés après le rechargement et la sauvegarde.

**Résultat observé :** les deux tâches ont été chargées et le JSON sauvegardé par le JAR actuel correspond exactement au fichier produit par v1.0.0.

**Conclusion :** réussite.

## 3. Construction et démarrage du JAR

**Données utilisées :** copie propre de `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/` et `src/`, sans dossier `target/`. Construction avec JDK 27.

Commande lancée dans PowerShell :

```powershell
.\mvnw.cmd clean package
```

Commande prévue pour Bash ou macOS/Linux :

```bash
./mvnw clean package
```

**Résultat attendu :** la construction réussit et le JAR exécutable démarre avec Java.

**Résultat observé :** Maven affiche `BUILD SUCCESS` et produit `target/taskflow-1.1.0.jar`. Le JAR démarre avec Java et se ferme normalement.

**Conclusion :** réussite; construction et démarrage réussis dans une copie propre.

## 4. JAR de la release GitHub

**Données utilisées :** JAR téléchargé depuis la release GitHub [`v1.1.0`](https://github.com/SLefebvre-UQO/TaskFlow/releases/download/v1.1.0/taskflow-1.1.0.jar), lancé avec Java 27.

**Résultat attendu :** le JAR démarre sans installation de Maven ni ajout manuel de dépendances.

**Résultat observé :** le JAR de la release a démarré avec la commande `java -jar taskflow-1.1.0.jar` et a affiché le menu de TaskFlow.

**Conclusion :** réussite; le JAR publié dans la release `v1.1.0` démarre avec Java seul.

## 5. Export Excel nominal

**Données utilisées :** deux tâches de test :

- `Excel Alpha`, priorité Normale, échéance `2026-12-10`, statut À faire;
- `Excel Beta`, priorité Élevée, sans échéance, statut Terminée.

L’export a été lancé avec les choix `7`, `verification-export.xlsx`, `0`.

**Résultat attendu :** un classeur contient l’en-tête et les deux tâches avec leurs valeurs.

**Résultat observé :** le fichier `verification-export.xlsx` est créé. La lecture du classeur confirme les lignes suivantes :

```text
ID | Titre       | Priorité | Échéance   | Statut
1  | Excel Alpha | Normale  | 2026-12-10 | À faire
2  | Excel Beta  | Élevée   |            | Terminée
```

**Conclusion :** réussite; contenu vérifié et ouverture dans Excel fonctionnelle.

## 6. Export d’une liste vide

**Données utilisées :** liste de tâches vide. L’export a été lancé avec les choix `7`, Entrée, `0`, en conservant le nom par défaut.

**Résultat attendu :** le comportement documenté pour une liste vide est respecté.

**Résultat observé :** `taches.xlsx` est créé et contient uniquement l’en-tête.

**Conclusion :** réussite.

## 7. Échec d’export

**Données utilisées :** liste vide et chemin de sortie invalide :

```text
parent-inexistant/sous-dossier/export.xlsx
```

**Résultat attendu :** un message d’erreur clair s’affiche, l’échec est journalisé, aucun succès n’est annoncé et aucun fichier n’est créé.

**Résultat observé :** le message d’erreur s’affiche et l’événement `ERROR` apparaît dans `logs/taskflow.log`. Aucun message de succès n’est affiché et le fichier n’existe pas.

**Conclusion :** réussite.

## 8. Journalisation

**Données utilisées :** démarrage, chargement et affichage d’une tâche de test, puis fermeture. Le titre de cette tâche sert de valeur témoin pour vérifier qu’il n’est pas enregistré dans le journal.

**Résultat attendu :** les événements de l’application sont écrits dans `logs/taskflow.log`, sans titre de tâche ni autre contenu personnel. Les messages du logger ne sont pas affichés dans la console.

**Résultat observé :** le journal contient les événements de démarrage, chargement, ajout, mise à jour de priorité, mise à jour d’échéance, complétion, sauvegarde et arrêt. Les messages de journalisation ne sont pas affichés dans la console.

**Conclusion :** réussite.

## 9. Absence de message Log4j lors d’un export

**Données utilisées :** exécution d’un export Excel nominal avec le JAR reconstruit.

**Résultat attendu :** aucun message Log4j n’apparaît dans la console.

**Résultat observé :** aucun message contenant `log4j` n’a été détecté dans la sortie console de l’export.

**Conclusion :** réussite.

## Bilan

Toutes les vérifications prévues ont réussi. Les scénarios rejoués produisent les mêmes résultats que la référence v1.0.0, et les données sauvegardées sont préservées.

La construction a réussi depuis un clone neuf et le JAR de la release GitHub `v1.1.0` démarre avec Java seul. Les exports Excel nominaux et vides ont été vérifiés dans Excel ou LibreOffice. L’échec d’export est signalé clairement et journalisé, sans annoncer de succès. Les événements attendus sont consignés dans `logs/taskflow.log`, sans données personnelles ni messages Log4j dans la console.
