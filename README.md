# Projet Recherche informée (ARP L3)

Roadtrip des capitales des États-Unis : chercher le chemin le plus court qui visite chaque ville une fois.

## Compiler et exécuter

```bash
javac -d out src/*.java
java -cp out Exercice data/us_capitals.txt 20 all
```

Arguments : fichier, nombre de villes, algorithme (`dfs`, `astar`, `bnb`, `bnbsorted`, `all`), limite en secondes (900 par défaut).

## Algorithmes

- DFS
- A* avec heuristique MST (Kruskal)
- Branch-and-bound, non trié et trié