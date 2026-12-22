import java.util.ArrayList;
import java.util.List;

/** Noeud de l'arbre de recherche : un etat + le noeud parent + la ville choisie pour arriver ici. */
public class Node {
    public final State state;
    public final Node parent;
    public final int action;   // ville visitee en dernier (-1 pour la racine)

    public Node(State state, Node parent, int action){
        this.state = state; this.parent = parent; this.action = action;
    }

    /** Cree les noeuds enfants : un par ville non encore visitee. */
    public List<Node> expand(RoadTripProblem problem){
        List<Node> children = new ArrayList<>();
        for (int city : problem.actions(state)){
            children.add(new Node(problem.succession(state, city), this, city));
        }
        return children;
    }

    /** Liste des villes dans l'ordre de visite. */
    public List<Integer> path(){
        List<Integer> p = new ArrayList<>();
        for (Node n = this; n.parent != null; n = n.parent) p.add(0, n.action);
        return p;
    }
}
