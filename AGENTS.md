# Project context

Ce projet Java est un outil qui permet de garder une trace des films, séries, concerts vus et des livres lus. 

## Architecture

- projet en java 8 avec interface graphique en java-fx
- base de données mysql distante
- jar exécutable, avec les propriétés de connexion à la base de données distante dans un fichier externe

## Refonte

Nous voulons maintenant retravailler ce projet pour nous passer de la base de données mysql distante. Le but est de passer sur du sqlite, dans un fichier qui serait placé sur Google Drive (dans le cloud). A l'ouverture de MyJournal, on ouvre le fichier distant et on affiche les données. A la fermeture, on sauvegarde dans le fichier distant. Les propriétés permettant l'accès au google drive (chemin d'accès et clé), doivent-être dans un fichier externe au jar exécutable.