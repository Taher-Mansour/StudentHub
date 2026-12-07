# StudentHub

## 1. Présentation du projet

**StudentHub** est une application mobile Android destinée aux étudiants. Elle permet de consulter les matières, de suivre les tâches à réaliser et de visualiser les prochaines échéances universitaires.

L'objectif est de proposer une interface simple, moderne et facile à utiliser pour faciliter l'organisation du travail universitaire.

## 2. Membres du binôme

- Membre 1 : Taher MANSOUR

## 3. Technologies utilisées

- **Android Studio** : environnement de développement.
- **Java** : langage de programmation.
- **XML** : conception des interfaces graphiques.
- **Android SDK** : outils de développement Android.

[Ajouter SQLite lorsque son intégration sera réalisée.]

## 4. Fonctionnalités principales

- Connexion à l'application.
- Création d'un compte utilisateur.
- Consultation de l'espace étudiant.
- Affichage des matières.
- Suivi des tâches.
- Consultation des prochaines échéances.
- Prise en charge des langues française et anglaise.

## 5. Installation et exécution

1. Installer Android Studio.
2. Télécharger ou cloner le projet depuis GitHub.
3. Ouvrir Android Studio.
4. Sélectionner **File → Open**.
5. Choisir le dossier du projet StudentHub.
6. Attendre la synchronisation Gradle.
7. Connecter un appareil Android ou démarrer un émulateur.
8. Cliquer sur **Run ▶** pour lancer l'application.

## 6. Structure du projet

Le projet contient principalement :

- `java/` : classes Java et logique de l'application.
- `res/layout/` : interfaces XML.
- `res/values/` : ressources françaises.
- `res/values-en/` : ressources anglaises.
- `AndroidManifest.xml` : configuration de l'application.

## 7. Intégration continue et Releases

Le workflow GitHub Actions `.github/workflows/android.yml` s'exécute sur chaque push de branche, chaque Pull Request et chaque tag commençant par `v` (par exemple `v1.0.0`). Il compile l'application en mode Debug et exécute les tests unitaires avec JDK 17 et Android SDK 37. Une compilation ou un test en échec empêche la suite du pipeline.

Pour publier une version, poussez un tag `v*` sur GitHub. Après réussite de la compilation et des tests, le workflow crée une GitHub Release associée à ce tag et y joint l'APK Debug `app-isolatedTest-debug.apk`. Le job de publication utilise uniquement le `GITHUB_TOKEN` fourni par GitHub Actions avec la permission `contents: write`; aucun secret personnel n'est requis.

Les tâches exécutées localement par la CI sont :

```bash
./gradlew --no-daemon assembleDebug testIsolatedTestDebugUnitTest
```
