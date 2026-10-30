# Organisation et Démarche - TaskFlow (Mini-Projet 1)

## 1. Objectif du produit et organisation de l'équipe

- **Objectif du produit :** Livrer une première version fonctionnelle de l'application en ligne de commande TaskFlow en Java, permettant la gestion, le suivi, la persistance (sauvegarde/rechargement) des tâches et la validation rigoureuse des données.
- **Membres de l'équipe et rôles :**
  - **Sébastien Lefebvre** – Développement, documentation, coordination générale et suivi GitHub.
  - **Ramatoulaye Bah** – Développement, gestion du backlog et des issues.
  - **Aissatou Billy Diallo** – Développement, assurance qualité et revues de code.
- **Règles de fonctionnement :**
  - **Communication :** Échanges quotidiens via un canal d'équipe dédié pour synchroniser l'avancement.
  - **Prise de décision :** Consensus d'équipe lors des choix de conception et de priorisation.
  - **Signalement des blocages :** Notification immédiate sur le canal et mise à jour du statut des cartes sur GitHub Projects.
  - **Vérification et intégration :** Validation obligatoire via une Pull Request (PR) relue et approuvée par au moins un autre membre avant fusion sur la branche principale.

---

## 2. Backlog de produit (12 récits utilisateurs)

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
- **Vérifications et ajustements :** Les tests des listes vides, de la persistance et des identifiants uniques ont été exécutés avec succès.

### Itération 2 : Fonctionnalités avancées et robustesse

- **Objectif :** Intégrer les modifications de priorité, la gestion des échéances, le marquage des tâches terminées et renforcer la gestion des erreurs.
- **Récits sélectionnés :** US-04, US-05, US-06, US-07, US-11, US-12.
- **Principales tâches de réalisation :** Ajout des options de mise à jour des tâches, validation stricte des formats de dates (AAAA-MM-JJ) et protection contre les fichiers corrompus.
- **Version obtenue :** Version 0.2 - Version finale du mini-projet #1.
- **Vérifications et ajustements :** Les tests des erreurs de saisie et des fichiers corrompus ont été exécutés avec succès.

---

## 5. Ajustements de la démarche

- Adoption d'une convention de nommage claire pour les branches et les messages de commit liés aux numéros d'Issues.
- Raffinement progressif des critères d'acceptation pour les cas d'erreur de fichiers corrompus.

---

## 6. Contribution de chaque membre

- **Sébastien Lefebvre** : Auteur principal des récits **US-01**, **US-08**, **US-09**, **US-10**, **US-11** et **US-12**.
- **Ramatoulaye Bah** : Auteur principal des récits **US-02**, **US-03**, **US-05** et **US-07**.
- **Aissatou Billy Diallo** : Auteur principal des récits **US-04** et **US-06**.
