# Organisation du projet TaskFlow

## Objectif et équipe

TaskFlow est développé en équipe dans le cadre des mini-projets du cours. Le travail est suivi dans le backlog GitHub. Les Issues décrivent les éléments à réaliser et les pull requests documentent leur intégration.

| Membre                | Rôle et contributions                                      |
| --------------------- | ---------------------------------------------------------- |
| Sébastien Lefebvre    | Développement, documentation, coordination et suivi GitHub |
| Ramatoulaye Bah       | Développement et suivi du backlog et des Issues            |
| Aissatou Billy Diallo | Développement, vérification et révision                    |

Les contributions individuelles indiquées dans les tableaux correspondent aux Issues et pull requests attribuées à chaque membre.

## Backlog du mini-projet 1

Le backlog complet est suivi sur GitHub Projects. Les tests manuels des 12 récits ont été effectués et ceux-ci sont terminés selon le suivi de l'équipe. Le tableau présente leurs statuts; veillez à les synchroniser avec GitHub Projects.

| Identifiant | Titre                                             | Priorité | Estimation | État    |
| :---------- | :------------------------------------------------ | :------- | :--------- | :------ |
| **US-01**   | Ajout d'une nouvelle tâche valide                 | Élevée   | 3 points   | Terminé |
| **US-02**   | Refus d'un titre vide ou invalide                 | Élevée   | 2 points   | Terminé |
| **US-03**   | Affichage de la liste des tâches                  | Élevée   | 2 points   | Terminé |
| **US-04**   | Marquage d'une tâche comme terminée               | Élevée   | 2 points   | Terminé |
| **US-05**   | Gestion d'un identifiant inconnu                  | Élevée   | 1 point    | Terminé |
| **US-06**   | Modification de la priorité d'une tâche           | Moyenne  | 2 points   | Terminé |
| **US-07**   | Gestion (ajout/modif/retrait) de l'échéance       | Moyenne  | 3 points   | Terminé |
| **US-08**   | Sauvegarde explicite des données en fichier       | Élevée   | 3 points   | Terminé |
| **US-09**   | Rechargement automatique des données au démarrage | Élevée   | 3 points   | Terminé |
| **US-10**   | Démarrage avec une liste vide si fichier absent   | Moyenne  | 1 point    | Terminé |
| **US-11**   | Interruption du démarrage si fichier corrompu     | Basse    | 2 points   | Terminé |
| **US-12**   | Sortie propre de l'application                    | Basse    | 1 point    | Terminé |

---

### Contributions au mini-projet 1

| Membre                | Issues réalisées                           |
| --------------------- | ------------------------------------------ |
| Sébastien Lefebvre    | US-01, US-08, US-09, US-10, US-11 et US-12 |
| Ramatoulaye Bah       | US-02, US-03, US-05 et US-07               |
| Aissatou Billy Diallo | US-04 et US-06                             |

---

## Backlog du mini-projet 2

Les priorités utilisent le champ **Priority** déjà disponible dans le projet GitHub : P0 (haute), P1 (moyenne) et P2 (basse). Les estimations sont en points. Les Issues ci-dessous sont terminées et leurs pull requests sont fusionnées.

| Issue                                                                                | Élément du backlog                                                     | Priorité | Estimation | État    | Contribution principale | Issue                                                      | Pull request                                             |
| ------------------------------------------------------------------------------------ | ---------------------------------------------------------------------- | -------: | ---------: | ------- | ----------------------- | ---------------------------------------------------------- | -------------------------------------------------------- |
| US-13 — R1 : Renommer `generateTaskList()` en `loadTasksFromFile()`                  | Clarifier le nom de la méthode de chargement                           |    Basse |          1 | Terminé | Sébastien Lefebvre      | [#29](https://github.com/SLefebvre-UQO/TaskFlow/issues/29) | [#42](https://github.com/SLefebvre-UQO/TaskFlow/pull/42) |
| US-14 — R2 : Centraliser les codes de sélection des priorités                        | Réutiliser la correspondance avec `Task.Priority`                      |    Basse |          2 | Terminé | Sébastien Lefebvre      | [#30](https://github.com/SLefebvre-UQO/TaskFlow/issues/30) | [#43](https://github.com/SLefebvre-UQO/TaskFlow/pull/43) |
| US-15 : Automatiser la construction Maven et produire le JAR exécutable              | Ajouter le wrapper Maven et construire un artefact exécutable          |    Haute |          3 | Terminé | Sébastien Lefebvre      | [#31](https://github.com/SLefebvre-UQO/TaskFlow/issues/31) | [#44](https://github.com/SLefebvre-UQO/TaskFlow/pull/44) |
| US-16 — R3 : Extraire le traitement de la nouvelle échéance de `updateTaskDueDate()` | Simplifier la modification de l’échéance                               |    Basse |          2 | Terminé | Ramatoulaye Bah         | [#32](https://github.com/SLefebvre-UQO/TaskFlow/issues/32) | [#41](https://github.com/SLefebvre-UQO/TaskFlow/pull/41) |
| US-17 — R4 : Séparer la console, la gestion des tâches et la persistance JSON        | Séparer les responsabilités de l’application                           |  Moyenne |          3 | Terminé | Ramatoulaye Bah         | [#33](https://github.com/SLefebvre-UQO/TaskFlow/issues/33) | [#46](https://github.com/SLefebvre-UQO/TaskFlow/pull/46) |
| US-18 : Journaliser les événements avec SLF4J et Logback                             | Centraliser la journalisation de l’application                         |  Moyenne |          3 | Terminé | Ramatoulaye Bah         | [#34](https://github.com/SLefebvre-UQO/TaskFlow/issues/34) | [#47](https://github.com/SLefebvre-UQO/TaskFlow/pull/47) |
| US-19 — R5 : Mutualiser la configuration Gson de `LocalDate`                         | Éviter la duplication de la configuration Gson                         |    Basse |          2 | Terminé | Aissatou Billy Diallo   | [#35](https://github.com/SLefebvre-UQO/TaskFlow/issues/35) | [#39](https://github.com/SLefebvre-UQO/TaskFlow/pull/39) |
| US-20 — R6 : Réutiliser `findTaskById()` dans `updateTaskPriority()`                 | Réutiliser la recherche de tâche existante                             |    Basse |          1 | Terminé | Aissatou Billy Diallo   | [#36](https://github.com/SLefebvre-UQO/TaskFlow/issues/36) | [#40](https://github.com/SLefebvre-UQO/TaskFlow/pull/40) |
| US-21 : Ajouter l’export Excel avec Apache POI                                       | Exporter les tâches vers un classeur Excel                             |  Moyenne |          3 | Terminé | Aissatou Billy Diallo   | [#37](https://github.com/SLefebvre-UQO/TaskFlow/issues/37) | [#48](https://github.com/SLefebvre-UQO/TaskFlow/pull/48) |
| US-22 : Mettre à jour la documentation et publier la release TaskFlow 1.1.0.         | Mettre à jour la documentation pour représenter les changements du MP2 |   Faible |          2 | Terminé | Sébastien Lefebvre      | [#38](https://github.com/SLefebvre-UQO/TaskFlow/issues/38) | [#49](https://github.com/SLefebvre-UQO/TaskFlow/pull/49) |

### Contributions au mini-projet 2

| Membre                | Issues réalisées             |
| --------------------- | ---------------------------- |
| Sébastien Lefebvre    | US-13, US-14, US-15 et US-22 |
| Ramatoulaye Bah       | US-16, US-17 et US-18        |
| Aissatou Billy Diallo | US-19, US-20 et US-21        |

## Définition de « terminé »

Un élément du backlog est considéré comme terminé lorsque :

- les critères d’acceptation de l’Issue sont satisfaits;
- les vérifications manuelles prévues sont effectuées;
- le code est soumis dans une pull request et révisé;
- la pull request est fusionnée dans la branche de référence;
- la documentation concernée est mise à jour.

## Itérations et versions

Le travail du mini-projet 1 a été organisé en deux itérations. La première a produit la version 0.1 et la seconde, la version 0.2. Les éléments ont été sélectionnés et suivis dans le backlog selon leur priorité et leur estimation.

Le mini-projet 2 a ajouté les refactorings R1 à R6, l’automatisation du build Maven, la journalisation et l’export Excel. Les Issues correspondantes et leurs pull requests sont répertoriées dans le tableau du backlog du mini-projet 2.

## Ajustements du processus

Le suivi des tâches, de leur état et de leur priorité est effectué dans le projet GitHub. Les décisions de réalisation sont reliées aux Issues et aux pull requests correspondantes. Les estimations servent à comparer la taille relative des éléments et à organiser le travail de l’équipe.
