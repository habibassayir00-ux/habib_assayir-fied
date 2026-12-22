import java.util.List;

/** Ce qu'une recherche renvoie. */
public class Result {
    public List<Integer> path;       // villes dans l'ordre (indices)
    public double cost = Double.NaN; // cout du chemin trouve
    public boolean proven = false;   // true si l'algorithme a fini : la solution est optimale
    public boolean timeout = false;
    public long generated = 0;       // noeuds crees
    public long expanded = 0;        // noeuds developpes
    public double seconds = 0;
    public double lowerBound = 0;    // meilleure borne inferieure connue (pour le gap)

    public double gapPercent(){
        if (path == null) return Double.NaN;
        return 100.0 * (cost - lowerBound) / cost;
    }
}
