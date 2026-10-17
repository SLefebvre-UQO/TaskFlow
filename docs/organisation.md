# Organisation et Démarche - TaskFlow (Mini-Projet 1)

## 1. Objectif du produit et organisation de l'équipe

- **Objectif du produit :** Livrer une première version fonctionnelle de l'application en ligne de commande TaskFlow en Java, permettant la gestion, le suivi, la persistance (sauvegarde/rechargement) des tâches et la validation rigoureuse des données.
- **Membres de l'équipe et rôles :**
  - **[Sébastien Lefebvre]** – Coordination générale et suivi du dépôt GitHub.
  - **[Ramatoulaye Bah]** – Gestion du Backlog et des Issues.
  - **[Aissatou Billy Diallo]** – Développement et architecture technique.
  - **[MEMBRE4]** – Assurance qualité, tests et revues de code.
  - **[MEMBRE5]** – Documentation, vérifications et gestion des livrables.
- **Règles de fonctionnement :**
  - **Communication :** Échanges quotidiens via un canal d'équipe dédié pour synchroniser l'avancement.
  - **Prise de décision :** Consensus d'équipe lors des choix de conception et de priorisation.
  - **Signalement des blocages :** Notification immédiate sur le canal et mise à jour du statut des cartes sur GitHub Projects.
  - **Vérification et intégration :** Validation obligatoire via une Pull Request (PR) relue et approuvée par au moins un autre membre avant fusion sur la branche principale.

---

## 2. Backlog de produit (12 récits utilisateurs)

Le backlog complet est disponible et suivi sur GitHub Projects via notre tableau partagé. Il contient les 12 récits utilisateurs obligatoires suivants :

| Identifiant | Titre                                             | Priorité | Estimation | État       |
| :---------- | :------------------------------------------------ | :------- | :--------- | :--------- |
| **US-01**   | Ajout d'une nouvelle tâche valide                 | Élevée   | 3 points   | En attente |
| **US-02**   | Refus d'un titre vide ou invalide                 | Élevée   | 2 points   | En attente |
| **US-03**   | Affichage de la liste des tâches                  | Élevée   | 2 points   | En attente |
| **US-04**   | Marquage d'une tâche comme terminée               | Élevée   | 2 points   | En attente |
| **US-05**   | Gestion d'un identifiant inconnu                  | Élevée   | 1 point    | En attente |
| **US-06**   | Modification de la priorité d'une tâche           | Moyenne  | 2 points   | En attente |
| **US-07**   | Gestion (ajout/modif/retrait) de l'échéance       | Moyenne  | 3 points   | En attente |
| **US-08**   | Sauvegarde explicite des données en fichier       | Élevée   | 3 points   | En attente |
| **US-09**   | Rechargement automatique des données au démarrage | Élevée   | 3 points   | En attente |
| **US-10**   | Démarrage avec une liste vide si fichier absent   | Moyenne  | 1 point    | En attente |
| **US-11**   | Interruption du démarrage si fichier corrompu     | Basse    | 2 points   | En attente |
| **US-12**   | Sortie propre de l'application                    | Basse    | 1 point    | En attente |

---

## 3. Définition de terminé (Definition of Done - DoD)

Un élément est considéré comme « Terminé » sur le tableau de suivi uniquement lorsque les conditions suivantes sont respectées :

1. **Critères d'acceptation :** Tous les critères d'acceptation du récit utilisateur sont remplis.
2. **Vérifications :** Les scénarios de test manuel associés ont été exécutés avec succès.
3. **Revue de code :** Une Pull Request a été ouverte et approuvée par un autre membre de l'équipe avec un commentaire constructif (hors simple « OK »).
4. **Intégration :** Le code est fusionné proprement dans la branche principale.
5. **Documentation :** La documentation connexe et les instructions ont été mises à jour.

---

## 4. Suivi des Itérations

### Itération 1 : Socle de base et persistance

- **Objectif :** Mettre en place l'architecture Java de base, l'ajout sécurisé de tâches, l'affichage de la liste et la gestion de la sauvegarde/rechargement.
- **Récits sélectionnés :** US-01, US-02, US-03, US-08, US-09, US-10.
- **Principales tâches de réalisation :** Création des classes du modèle (Tache, gestionnaire de persistance), implémentation de la lecture/écriture fichier et validation des entrées.
- **Version obtenue :** Version 0.1 - Application fonctionnelle pour ajouter, lister et persister les données.
- **Vérifications et ajustements :** Validation des cas de listes vides et de la persistance des identifiants uniques.

### Itération 2 : Fonctionnalités avancées et robustesse

- **Objectif :** Intégrer les modifications de priorité, la gestion des échéances, le marquage des tâches terminées et renforcer la gestion des erreurs.
- **Récits sélectionnés :** US-04, US-05, US-06, US-07, US-11, US-12.
- **Principales tâches de réalisation :** Ajout des options de mise à jour des tâches, validation stricte des formats de dates (AAAA-MM-JJ) et protection contre les fichiers corrompus.
- **Version obtenue :** Version 0.2 - Version finale du mini-projet #1.
- **Vérifications et ajustements :** Passage de l'ensemble des scénarios de test et résolution des éventuels conflits de fusion.

---

## 5. Ajustements de la démarche

- Adoption d'une convention de nommage claire pour les branches et les messages de commit liés aux numéros d'Issues.
- Raffinement progressif des critères d'acceptation pour les cas d'erreur de fichiers corrompus.

---

## 6. Contribution de chaque membre

- **[Sébatien Lefebvre]** : Auteur principal des récits **US-01** et **US-08** (Issues `#1`, `#8` / PRs associées).
- **[Ramatoulaye Bah]** : Auteur principal des récits **US-02** et **US-03** (Issues `#2`, `#3` / PRs associées).
- **[Aissatou Billy Diallo]** : Auteur principal des récits **US-04** et **US-06** (Issues `#4`, `#6` / PRs associées).
- **[MEMBRE4]** : Auteur principal des récits **US-05** et **US-07** (Issues `#5`, `#7` / PRs associées).
- **[MEMBRE5]** : Auteur principal des récits **US-09** et **US-10** (Issues `#9`, `#10` / PRs associées).

  (Note : L'ensemble des membres ont participé de manière transversale aux récits restants **US-11** et **US-12**, aux revues croisées de code et aux vérifications manuelles).
