# KeepYourMoney

## Variables et données

- Créez un dossier data à la base du projet
- Ajoutez-y un fichier `settings.properties` avec :
```
savings.percent=
account.fixed=
account.current=
```
La valeur de `savings.percent` doit être en chiffres, compris entre 0 et 100. `account.fixed` et `account.current` sont des string, qui correspondent au nom du compte pour les charges fixes et au nom du compte pour les charges courantes.

- Ajoutez ensuite 3 fichiers vides : `budgets.json`, `fixed-charges.json` et `transactions.json`. C'est ici que seront enregistrées les données utilisées par l'application.
- Dans le fichier `src/main/resources/categories.json`, enregistrez vos différentes catégories de dépenses, avec pour chacune un nom et un pourcentage comme pour l'exemple. Le total de tous les pourcentages doit être égal à 100 :
```
[
  { "name": "Maison",   "percentage": 10 },
  { "name": "Courses",  "percentage": 40 },
  { "name": "Santé",    "percentage": 5 },
  { "name": "Plaisir",  "percentage": 20 },
  { "name": "Sorties",  "percentage": 5 },
  { "name": "Voitures", "percentage": 20 }
]
```

## Lancement de l'application

- Vérifier que Java est bien disponible sur votre ordinateur et que votre IDE l'affiche comme "Java: Ready"
- Accéder au fichier `src/main/java/com/keepyourmoney/gui/Launcher.java`
- Au dessus de la ligne `public static void main(String [] args)`, cliquez sur "Run"

## Utilisation de l'application

L'application vous permet d'effectuer plusieurs actions.

### 1. Charges fixes

Dans cet onglet vous pouvez ajouter, modifier ou supprimer les charges fixes, que vous avez tous les mois et dont le montant change peu voire ne change pas. Pour un montant qui varie, enregistrez la charge comme "variable". Son montant sera alors demandé chaque mois lors de la création du budget.

### 2. Tableau de bord

Onglet principal de l'application, vous pouvez ici créer le budget du mois, en renseignant le montant de vos revenus et des éventuelles charges variables. Vous retrouvez ensuite le résumé de votre budget du mois avec les informations les plus importantes et le résumé du budget par catégorie avec pour chacune : le pourcentage attribué, le budget initial, le montant dépensé à ce jour et le solde restant.

### 3. Dépenses

Retrouvez ici toutes vos dépenses mois par mois. Vous pouvez facilement ajouter une nouvelle dépense via le formulaire, ou modifier/supprimer une dépense déjà renseignée. Vous pouvez également filtrer les dépenses par catégorie grâce au sélecteur.
