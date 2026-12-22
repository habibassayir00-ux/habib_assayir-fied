import java.util.List;

public class Exercice {
    static void show(String name, RoadTripProblem p, Result r){
        System.out.printf("%-14s ", name);
        if (r.path == null) { System.out.printf("aucune solution (%.1fs, %d noeuds)%n", r.seconds, r.generated); return; }
        System.out.printf("cout=%.1f  %s  noeuds generes=%d  temps=%.2fs  gap=%.1f%%%n",
                r.cost, r.proven ? "OPTIMAL" : "non prouve", r.generated, r.seconds, r.gapPercent());
    }
    static String pathString(RoadTripProblem p, List<Integer> path){
        StringBuilder sb = new StringBuilder();
        for (int c : path) sb.append(p.cityId(c)).append(' ');
        return sb.toString().trim();
    }

    /** java Main <fichier> <n> <dfs|astar|bnb|bnbsorted|all> [limite en secondes] */
    public static void main(String[] args) throws Exception {
        String file = args.length > 0 ? args[0] : "./data/us_capitals.txt";
        int n = args.length > 1 ? Integer.parseInt(args[1]) : 10;
        String algo = args.length > 2 ? args[2] : "all";
        double limit = args.length > 3 ? Double.parseDouble(args[3]) : 900;
        RoadTripProblem p = new RoadTripProblem(file, n);
        System.out.println("n = " + p.size() + " villes, limite = " + limit + " s");
        if (algo.equals("dfs") || algo.equals("all")) {
            Result r = ResearchAlgorithm.depthFirstSearch(p); show("DFS", p, r);
            if (!algo.equals("all")) System.out.println(pathString(p, r.path));
        }
        if (algo.equals("astar") || algo.equals("all")) {
            Result r = ResearchAlgorithm.aStar(p, limit); show("A*", p, r);
            if (!algo.equals("all") && r.path != null) System.out.println(pathString(p, r.path));
        }
        if (algo.equals("bnb") || algo.equals("all")) {
            Result r = ResearchAlgorithm.branchAndBound(p, false, limit); show("B&B non trie", p, r);
        }
        if (algo.equals("bnbsorted") || algo.equals("all")) {
            Result r = ResearchAlgorithm.branchAndBound(p, true, limit); show("B&B trie", p, r);
            if (!algo.equals("all") && r.path != null) System.out.println(pathString(p, r.path));
        }
    }
}
