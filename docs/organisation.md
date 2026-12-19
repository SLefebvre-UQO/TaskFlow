# Organisation du projet TaskFlow 1.2.0

## Objectif et équipe

TaskFlow est développé par l'équipe 18 dans le cadre des mini-projets du cours INF1763. Le travail est suivi dans GitHub Projects. Les Issues décrivent les éléments à réaliser et les pull requests documentent leur intégration.

| Membre                | Rôle et contributions                                      |
| --------------------- | ---------------------------------------------------------- |
| Sébastien Lefebvre    | Développement, documentation, coordination et suivi GitHub |
| Ramatoulaye Bah       | Développement et suivi du backlog et des Issues            |
| Aissatou Billy Diallo | Développement, vérification et révision                    |

Les contributions individuelles indiquées dans les tableaux correspondent aux Issues et pull requests attribuées à chaque membre.

## Backlog du mini-projet 1

Le backlog complet est suivi sur GitHub Projects. Les tests manuels des 12 récits ont été effectués et ceux-ci sont terminés selon le suivi de l'équipe.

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

## Backlog du mini-projet 3

Le mini-projet 3 couvre la livraison de TaskFlow 1.2.0. Il introduit les tests automatisés, Docker, la configuration par environnement, l'intégration continue, la simulation de rapports et la documentation finale. Les priorités et estimations de planification sont suivies dans GitHub Projects. L'US-31 est estimée à 3 points.

| Identifiant | Élément du backlog | État | Contribution principale | Issue | Pull request |
| --- | --- | --- | --- | --- | --- |
| US-23 | Mettre en place JUnit et JaCoCo et couvrir les règles de TaskFlow | Terminé | Sébastien Lefebvre | [#52](https://github.com/SLefebvre-UQO/TaskFlow/issues/52) | [#61](https://github.com/SLefebvre-UQO/TaskFlow/pull/61) |
| US-24 | Conteneuriser TaskFlow et conserver ses données et ses exports | Terminé | Sébastien Lefebvre | [#53](https://github.com/SLefebvre-UQO/TaskFlow/issues/53) | [#62](https://github.com/SLefebvre-UQO/TaskFlow/pull/62) |
| US-25 | Rédiger les sections de démarrage, architecture, tests et Docker de la documentation TaskFlow | Terminé | Aissatou Billy Diallo | [#54](https://github.com/SLefebvre-UQO/TaskFlow/issues/54) | [#65](https://github.com/SLefebvre-UQO/TaskFlow/pull/65) |
| US-26 | Configurer TaskFlow par environnement et vérifier les secrets obligatoires | Terminé | Ramatoulaye Bah | [#55](https://github.com/SLefebvre-UQO/TaskFlow/issues/55) | [#63](https://github.com/SLefebvre-UQO/TaskFlow/pull/63) |
| US-27 | Mettre en place le pipeline GitHub Actions, le scénario de vérification et les artefacts | Terminé | Ramatoulaye Bah | [#56](https://github.com/SLefebvre-UQO/TaskFlow/issues/56) | [#64](https://github.com/SLefebvre-UQO/TaskFlow/pull/64) |
| US-28 | Documenter la configuration par environnement et le pipeline GitHub Actions | Terminé | Ramatoulaye Bah | [#57](https://github.com/SLefebvre-UQO/TaskFlow/issues/57) | [#68](https://github.com/SLefebvre-UQO/TaskFlow/pull/68) |
| US-29 | Ajouter le résumé des tâches et la simulation d'envoi de rapports | Terminé | Aissatou Billy Diallo | [#58](https://github.com/SLefebvre-UQO/TaskFlow/issues/58) | [#66](https://github.com/SLefebvre-UQO/TaskFlow/pull/66) |
| US-30 | Publier l'image Docker TaskFlow sur GitHub Container Registry (GHCR) | Terminé | Aissatou Billy Diallo | [#59](https://github.com/SLefebvre-UQO/TaskFlow/issues/59) | [#67](https://github.com/SLefebvre-UQO/TaskFlow/pull/67) |
| US-31 | Finaliser le document Word, le README et la livraison de TaskFlow 1.2.0 | Terminé | Sébastien Lefebvre | [#60](https://github.com/SLefebvre-UQO/TaskFlow/issues/60) | [PR de la branche de finalisation](https://github.com/SLefebvre-UQO/TaskFlow/pulls?q=is%3Apr+head%3Adocs%2Fus-31-finalization) |

### Contributions au mini-projet 3

| Membre | Issues réalisées | Principales contributions |
| --- | --- | --- |
| Sébastien Lefebvre | US-23, US-24 et US-31 | JUnit, JaCoCo, conteneurisation, intégration des sections Word et finalisation de la livraison |
| Ramatoulaye Bah | US-26, US-27 et US-28 | Configuration par environnement, pipeline CI et documentation associée |
| Aissatou Billy Diallo | US-25, US-29 et US-30 | Sections initiales de la documentation, résumé et simulation de rapports, publication sur GHCR |

## Définition de « terminé »

Un élément du backlog est considéré comme terminé lorsque les conditions suivantes sont satisfaites.

- les critères d’acceptation de l’Issue sont satisfaits.
- les vérifications manuelles et les tests automatisés pertinents sont effectués.
- le code est soumis dans une pull request et révisé.
- les contrôles CI réussissent avant la fusion dans la branche de référence.
- la documentation concernée est mise à jour.

## Itérations et versions

Le travail du mini-projet 1 a été organisé en deux itérations. La première a produit la version 0.1 et la seconde, la version 0.2. Les éléments ont été sélectionnés et suivis dans le backlog selon leur priorité et leur estimation.

Le mini-projet 2 a ajouté les refactorings R1 à R6, l’automatisation du build Maven, la journalisation et l’export Excel. Les Issues correspondantes et leurs pull requests sont répertoriées dans le tableau du backlog du mini-projet 2.

Le mini-projet 3 produit la version 1.2.0. Les récits US-23 à US-31 regroupent les améliorations de qualité logicielle, d'exploitation et de livraison. Le JAR de référence est `taskflow-1.2.0.jar` et le workflow de publication fournit une image Docker sur GHCR, identifiée par le numéro du run et le SHA du commit. Le dossier `docs/` réunit la documentation finale, dont [Documentation_TaskFlow.docx](Documentation_TaskFlow.docx).

## Ajustements du processus

Le suivi des tâches, de leur état et de leur priorité est effectué dans le projet GitHub. Les décisions de réalisation sont reliées aux Issues et aux pull requests correspondantes. Les estimations servent à comparer la taille relative des éléments et à organiser le travail de l’équipe.

Les pull requests vers `main` déclenchent les contrôles GitHub Actions. Le pipeline compile l'application avec Java 27, exécute les tests Maven, compare la sortie d'un scénario CLI à la sortie attendue et fournit le JAR et le rapport JaCoCo en artefacts. Après un push sur `main` et la réussite du job de construction, le pipeline publie l'image sur GHCR.

Les membres travaillent sur des branches associées aux Issues, effectuent les vérifications avant intégration et utilisent les résultats des contrôles pour les revues. La version finale réunit le code, les preuves de vérification et les instructions nécessaires à la construction, au lancement, à la mise à jour et au retour arrière.
