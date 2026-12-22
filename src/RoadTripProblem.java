import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/** Les 5 elements du probleme : etat initial, actions, succession, test du but, cout (+ heuristique). */
public class RoadTripProblem {
    private final int n;
    private final int[] ids;
    private final double[][] dist;

    /** Lit le fichier (id x y) et garde les n premieres villes. */
    public RoadTripProblem(String file, int n) throws IOException {
        List<double[]> pts = new ArrayList<>();
        List<Integer> idList = new ArrayList<>();
        for (String line : Files.readAllLines(Paths.get(file))) {
            String[] t = line.trim().split("\\s+");
            if (t.length < 3) continue;
            idList.add(Integer.parseInt(t[0]));
            pts.add(new double[]{Double.parseDouble(t[1]), Double.parseDouble(t[2])});
            if (pts.size() == n) break;
        }
        this.n = pts.size();
        this.ids = new int[this.n];
        this.dist = new double[this.n][this.n];
        for (int i = 0; i < this.n; i++) {
            ids[i] = idList.get(i);
            // parcouris le fichiers et en register les coordonnees  d(u, v) =sqrt[(xu − xv )² + (yu − yv )²] .
            for (int j = 0; j < this.n; j++) { 
                double dx = pts.get(i)[0] - pts.get(j)[0];
                double dy = pts.get(i)[1] - pts.get(j)[1];
                dist[i][j] = Math.sqrt(dx * dx + dy * dy);
            }
        }
    }

    public int size(){ return n; }
    public int cityId(int index){ return ids[index]; }
    public double distance(int a, int b){ return dist[a][b]; }

    /* 1. Etat initial : on n'a encore choisi aucune ville de depart. */
    public State initialState(){
         return new State(-1, 0L, 0, 0.0); 
        }

    /* 2. Actions : aller dans n'importe quelle ville pas encore visitee
          (au tout debut : choisir la ville de depart). */
    public List<Integer> actions(State s){
        List<Integer> a = new ArrayList<>();
        for (int c = 0; c < n; c++) if (!s.isVisited(c)) a.add(c);
        return a;
    }

    /* 3. Succession + 5. cout : le cout de l'action est la distance (0 pour choisir le depart). */
    public State succession(State s, int city){
        double step = s.current < 0 ? 0.0 : dist[s.current][city];
        return new State(city, s.visited | (1L << city), s.count + 1, s.g + step);
    }

    /* 4. But : toutes les villes sont visitees. */
    public boolean isGoalState(State s){ return s.count == n; }

    /** Cout total d'un chemin (liste d'indices de villes). */
    public double pathCost(List<Integer> path){
        double c = 0;
        for (int i = 1; i < path.size(); i++) c += dist[path.get(i - 1)][path.get(i)];
        return c;
    }

    /** Heuristique : poids de l'arbre couvrant minimum (Kruskal fourni) des villes NON visitees. */
    public double heuristic(State s){
        List<Integer> u = new ArrayList<>();
        for (int c = 0; c < n; c++) if (!s.isVisited(c)) u.add(c);
        int k = u.size();
        if (k <= 1) return 0.0;
        List<Edge> edges = new ArrayList<>();
        for (int i = 0; i < k; i++)
            for (int j = i + 1; j < k; j++)
                edges.add(new Edge(i, j, dist[u.get(i)][u.get(j)]));
        return Kruskal.run(k, edges);
    }

    /** Solution realisable depuis un etat : on va toujours vers la ville non visitee la plus proche. */
    public List<Integer> greedyCompletion(State s){
        List<Integer> rest = new ArrayList<>();
        long visited = s.visited;
        int cur = s.current;
        while (Long.bitCount(visited) < n) {
            int best = -1;
            for (int c = 0; c < n; c++) {
                if ((visited & (1L << c)) != 0) continue;
                if (best < 0 || dist[cur][c] < dist[cur][best]) best = c;
            }
            rest.add(best); visited |= 1L << best; cur = best;
        }
        return rest;
    }
}
