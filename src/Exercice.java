import java.util.List;
/*État :(ville où je suis, villes déjà visitées, coût déjà payé)
État initial:	aucune ville choisie
Actions:	aller vers une ville non visitée (au début : choisir la ville de départ)
Succession:	la nouvelle ville s'ajoute aux visitées, et on ajoute la distance au coût
But	:toutes les villes sont visitées
Coût	:distance euclidienne (0 pour choisir le départ)

La modélisation est « constructive » : on construit le chemin ville par ville.

Q2 : DFS

Le DFS prend la première ville disponible à chaque fois. Sur les 48 villes, il trouve le chemin 1, 2, 3, …, 48 en 0,01 seconde, au coût 153 787. C'est un chemin valide, mais très mauvais : il est environ 5 fois plus long que les solutions optimales trouvées sur 30 villes.

Q3 : A* (le principe)

Pour chaque nœud, A* calcule f = g + h : 
g : le coût déjà parcouru ;
h : une estimation du coût restant. Ici, c'est le poids de l'arbre couvrant minimum des villes non visitées, calculé avec Kruskal.java. Le théorème de l'énoncé garantit que c'est une borne inférieure (on ne la surestime jamais).

A* explore toujours le nœud qui a le plus petit f. Comme h ne surestime jamais, le premier chemin complet qu'il sort est optimal.  une mémoire des états : si on revient à un état avec un coût plus élevé, on l'ignore.
___________\ A* /__________________
private Static class Entry {
	final Node node ;
	final double f;
	Entry (Node n, double f){
		this.node=n;
		this.f=f;
	}
	} 
h(n)= g(n) + h(n) 

Q4 : Branch-and-bound (le principe)

On fait un DFS, mais on garde la meilleure solution connue (borne supérieure). Pour chaque branche :

borne inférieure = g + MST des villes restantes ;
si cette borne est ≥ meilleure solution connue, on coupe la branche, car elle ne peut pas être meilleure ;
solution réalisable à chaque nœud : on termine le chemin en allant toujours à la ville non visitée la plus proche, ce qui peut améliorer la borne supérieure.
 */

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
