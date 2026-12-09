# KeepYourMoney

Application de bureau Windows pour suivre ses dépenses, ses budgets et ses charges fixes.

## Installer depuis GitHub

1. Ouvrez la page [Releases](https://github.com/JuliePoignant/first-java-app/releases).
2. Téléchargez `KeepYourMoney-<version>.exe` dans la dernière version publiée, puis lancez-le.
3. Suivez l'installation. Un raccourci est ajouté au menu Démarrer et l'application est installée pour l'utilisateur courant.

Au premier lancement, l'application crée ses fichiers de configuration et ses données dans `%APPDATA%\KeepYourMoney`. Le JDK n'est pas nécessaire pour utiliser l'installateur.

## Personnaliser l'application

Fermez l'application, puis ouvrez le dossier de configuration en collant `%APPDATA%\KeepYourMoney` dans la barre d'adresse de l'Explorateur Windows. Les deux fichiers modifiables sont créés au premier lancement :

- `settings.properties` : modifiez `savings.percent` (nombre entier de 0 à 100, appliqué aux nouveaux budgets), `account.fixed` et `account.current`.
- `categories.json` : modifiez les noms et répartitions des catégories. Chaque pourcentage doit être compris entre 0 et 100, les noms doivent être uniques et leur somme doit être égale à 100.

Enregistrez les fichiers puis relancez l'application. Les réglages et catégories déjà présents ne sont jamais remplacés au lancement. Des exemples sont disponibles dans [`data/`](data/).

## Récupérer le code et lancer depuis les sources

```powershell
git clone https://github.com/JuliePoignant/first-java-app.git
cd first-java-app
mvn javafx:run
```

Cette méthode nécessite un JDK 25 et Maven. La configuration et les données de l'application seront également créées dans `%APPDATA%\KeepYourMoney`.

## Construire l'installateur Windows

Sur Windows, installez un JDK 25, Maven et WiX Toolset 3 (avec `candle.exe` et `light.exe` disponibles dans le `PATH`), puis lancez à la racine du dépôt :

```powershell
.\build.ps1
```

Le script exécute les tests et crée `build\dist\KeepYourMoney-1.0.0.exe` (ou le numéro de version passé à `.\build.ps1 -Version 1.2.3`). Si ce fichier existe déjà, utilisez une nouvelle version pour préserver l'ancien installateur. Pour publier une version téléchargeable, créez un tag Git tel que `v1.2.3` et poussez-le sur GitHub ; l'action GitHub Actions construit l'installateur correspondant et le joint à la Release.

L'installateur et l'application utilisent l'icône Windows `packaging\windows\favicon.ico`. Remplacez ce fichier par votre icône au format `.ico`, puis reconstruisez l'installateur.
