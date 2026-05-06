# Simulateur d'Impôt 2024 / 2025

Ce projet est une application Java permettant de calculer l'impôt sur le revenu (barème 2024 sur revenus 2023). Il contient initialement un code "hérité" monolithique qui a été sécurisé par des tests, puis entièrement réusiné en une version modulaire, testable et paramétrable.

## Prérequis
- **Java 17** ou supérieur
- **Maven 3.x**

## Structure du Projet
- `src/main/java/com/kerware/simulateur` : Interfaces, énumérations, moteur hérité refactoré, validations des paramètres et adaptateur (Phase 1).
- `src/main/java/com/kerware/simulateurreusine` : Code réusiné, éclaté en concepts métier responsables et piloté par l'adaptateur réusiné (Phase 2).
- `src/test/java/...` : Tests automatisés validant :
  - L'ensemble des exigences métier (abattements, tranches, décote, contribution exceptionnelle...).
  - Les contrôles de saisie (exceptions sur les données invalides).
  - La conformité stricte avec le fichier des cas officiels (CSV).
- `config/checkstyle/iut-caen-checks.xml` : Fichier de règles IUT-CAEN pour l'analyse statique de code.
- `src/test/resources/donnees_impots.csv` : Données d'équivalence servant au filet de sécurité lors des tests automatiques.

## Comment afficher les résultats dans la console
Pour exécuter la méthode `main` et observer le comportement du simulateur sur quelques cas types via la console :
```bash
mvn clean compile exec:java -Dexec.mainClass="com.kerware.simulateur.Simulateur"
```

## Comment lancer les tests et valider le projet
Afin d'exécuter la séquence complète (Compilation, Tests unitaires automatisés, Analyse de couverture de code et Analyse Checkstyle), placez-vous à la racine du projet (là où se trouve le fichier `pom.xml`) et exécutez la commande suivante :

```bash
mvn clean verify
```

### Visualiser les rapports HTML :
Après l'exécution réussie de `mvn verify`, les différents rapports demandés seront générés et consultables :
- **Couverture de code (JaCoCo) :** Ouvrez le fichier de rapport dans un navigateur web en ciblant `target/site/jacoco/index.html`. L'objectif couvert est supérieur à 90%.
- **Analyse statique (Checkstyle) :** Si des erreurs (Nombres magiques, variables cachées, méthodes trop longues...) sont trouvées, le build crashera avec les alertes dans la console. Les rapports XML se situent aussi dans le dossier `target`.
- **Rapports de Tests (Surefire) :** Disponibles dans `target/surefire-reports/`.
