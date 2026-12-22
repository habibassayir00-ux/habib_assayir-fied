import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class ResearchAlgorithm {

    /* =============== Q2 : parcours en profondeur (premiere solution) =============== */
    public static Result depthFirstSearch(RoadTripProblem problem){
        long t0 = System.nanoTime();
        Result r = new Result();
        Deque<Node> stack = new ArrayDeque<>();
        stack.push(new Node(problem.initialState(), null, -1));
        while (!stack.isEmpty()) {
            Node cur = stack.pop();
            r.expanded++;
            if (problem.isGoalState(cur.state)) {
                r.path = cur.path(); r.cost = cur.state.g; break;
            }
            List<Node> children = cur.expand(problem);
            r.generated += children.size();
            for (int i = children.size() - 1; i >= 0; i--) stack.push(children.get(i)); // ville de plus petit indice d'abord
        }
        r.lowerBound = problem.heuristic(problem.initialState());   // MST de toutes les villes
        r.seconds = (System.nanoTime() - t0) / 1e9;
        return r;
    }

    /* =============== Q3 : A* =============== */
    private static class Entry {
        final Node node;
        final double f;
        Entry(Node n, double f){
             this.node = n; 
             this.f = f;
             }
            }
    //PriorityQueue<Node> frontier=new PriorityQueue<>((Node n1, Node n2)->Double.compare(n1.f(), n2.f()));
            
    public static Result aStar(RoadTripProblem problem, double timeLimitSec){
        long t0 = System.nanoTime();
        Result r = new Result();
        // f = g + h ; a f egal, on prefere le noeud le plus avance (plus de villes visitees)
        PriorityQueue<Entry> open = new PriorityQueue<>(Comparator
                .comparingDouble((Entry e) -> e.f)
                .thenComparingInt(e -> -e.node.state.count));
        Map<State, Double> bestG = new HashMap<>();   // memoire : meilleur g connu pour chaque etat

        Node root = new Node(problem.initialState(), null, -1);
        open.add(new Entry(root, problem.heuristic(root.state)));
        bestG.put(root.state, 0.0);

        while (!open.isEmpty()) {
            if ((System.nanoTime() - t0) / 1e9 > timeLimitSec) { 
                r.timeout = true; 
                break;
             }
            Entry e = open.poll();
            Node cur = e.node;
            if (cur.state.g > bestG.get(cur.state) + 1e-9) continue;      // entree perimee
            r.lowerBound = Math.max(r.lowerBound, e.f);
            if (problem.isGoalState(cur.state)) {
                r.path = cur.path();
                r.cost = cur.state.g; 
                r.proven = true; 
                r.lowerBound = r.cost;
                break;
            }
            r.expanded++;
            for (Node child : cur.expand(problem)) {
                r.generated++;
                Double known = bestG.get(child.state);
                if (known != null && known <= child.state.g + 1e-9) continue;  // chemin redondant
                bestG.put(child.state, child.state.g);
                open.add(new Entry(child, child.state.g + problem.heuristic(child.state)));
            }
        }
        r.seconds = (System.nanoTime() - t0) / 1e9;
        return r;
    }

    /* =============== Q4 : branch-and-bound =============== */
    private static class BB {
        RoadTripProblem p; boolean sorted; double timeLimit; long t0;
        double ub = Double.POSITIVE_INFINITY;   // meilleure solution connue (borne superieure)
        List<Integer> best = null;
        Result r = new Result();

        void explore(Node node){
            if (r.timeout) return;
            if ((System.nanoTime() - t0) / 1e9 > timeLimit) { r.timeout = true; return; }
            State s = node.state;
            r.expanded++;
            if (p.isGoalState(s)) {
                if (s.g < ub) { 
                    ub= s.g; 
                    best = node.path();
                 }
                return;
            }
            // solution realisable depuis ce noeud -> peut ameliorer la borne superieure
            if (s.current >= 0) {
                List<Integer> rest = p.greedyCompletion(s);
                List<Integer> full = node.path();
                full.addAll(rest);
                double c = p.pathCost(full);
                if (c < ub) { ub = c; best = full; }
            }
            List<Node> children = node.expand(p);
            double[] lb = new double[children.size()];
            Integer[] order = new Integer[children.size()];
            for (int i = 0; i < children.size(); i++) {
                r.generated++;
                lb[i] = children.get(i).state.g + p.heuristic(children.get(i).state); // borne inferieure
                order[i] = i;
            }
            if (sorted) java.util.Arrays.sort(order, Comparator.comparingDouble(i -> lb[i]));
            for (int i : order) {
                if (lb[i] >= ub - 1e-9) continue;       // elagage : ce sous-arbre ne peut pas faire mieux
                explore(children.get(i));
            }
        }
    }

    public static Result branchAndBound(RoadTripProblem problem, boolean sorted, double timeLimitSec){
        BB bb = new BB();
        bb.p = problem; bb.sorted = sorted; bb.timeLimit = timeLimitSec; bb.t0 = System.nanoTime();
        bb.explore(new Node(problem.initialState(), null, -1));
        Result r = bb.r;
        r.path = bb.best;
        r.cost = bb.ub;
        r.proven = !r.timeout;
        r.lowerBound = r.proven ? r.cost : problem.heuristic(problem.initialState());
        r.seconds = (System.nanoTime() - bb.t0) / 1e9;
        return r;
    }
}
