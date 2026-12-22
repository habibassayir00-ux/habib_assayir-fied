/**
 * Etat : ou je suis et quelles villes j'ai deja visitees.
 *  current : ville courante (-1 = voyage pas encore commence)
 *  visited : masque de bits (bit i = 1 si la ville i est visitee)
 *  count   : nombre de villes visitees
 *  g       : cout du chemin parcouru depuis le depart
 * Deux etats sont "les memes" si meme ville courante ET memes villes visitees (g ne compte pas).
 */
public class State {
    public final int current; // ville cournate, ville qui n'est pas encore commence
    public final long visited; // ville deja visitee  
    public final int count;
    public final double g;

    public State(int current, long visited, int count, double g){
        this.current = current; 
        this.visited = visited; 
        this.count = count; this.g = g;
    }

    public boolean isVisited(int city){ return (visited & (1L << city)) != 0; }

    @Override public boolean equals(Object o){ // objet de comparaision 
        if (this == o) return true;
        if (!(o instanceof State)) return false;
        State s = (State) o;
        return current==s.current && visited==s.visited;

    }
    @Override public int hashCode(){ return 31 * Long.hashCode(visited) + current; }
}
