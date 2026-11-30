# TP1 - Gestionnaire de contacts (IntelliJ IDEA + Maven + JUnit 5)

## Ouvrir dans IntelliJ
1. Décompresser firstTest.zip
2. IntelliJ : File > Open... > choisir le fichier pom.xml (ou le dossier firstTest) > "Open as Project"
3. Si une bulle "Sync Maven Changes" apparaît : cliquer dessus (ou l'icône m avec flèche circulaire)
4. Clic droit sur src/test/java/org/example/ContactManagerTest > Run

## Ou en ligne de commande
    mvn test

## Suite du TP : tests paramétrés
- `src/test/resources/data.csv`    : 10 numéros valides (@CsvFileSource)
- `src/test/resources/invalid.csv` : 5 numéros invalides (exercice 3)
- Si IntelliJ ne reconnaît pas le dossier : clic droit sur `resources` > Mark Directory as > Test Resources Root
