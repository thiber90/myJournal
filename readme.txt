- Les propriétés de la bdd sont dans database.properties
- pour Builder : mvn clean package -D SkipTests -P buildWithoutDB
- pour exécuter : start "" "C:\Program Files\jdk1.8.0_431\bin\java.exe" -jar myJournal.jar
- attention ne fonctionne qu'avec java 8, il faut un jdk installé sur la machine et pointer le chemin

la base de donnée est sur Railway
compte thiber90@gmail.com