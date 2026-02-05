import java.util.*;

public class WaterJug {

    static int A, B, C, target;

    // ================= STATE =================
    static class State {
        int x, y, z;
        State(int x, int y, int z) { this.x = x; this.y = y; this.z = z; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof State)) return false;
            State s = (State) o;
            return x == s.x && y == s.y && z == s.z;
        }

        @Override
        public int hashCode() { return x * 100 + y * 10 + z; }

        @Override
        public String toString() { return "(" + x + "," + y + "," + z + ")"; }

        boolean isGoal() { return x == target || y == target || z == target; }
    }

    // ================= GENERATE NEXT STATES =================
    static List<State> nextStates(State s) {
        List<State> l = new ArrayList<>();
        int x = s.x, y = s.y, z = s.z;

        // Fill
        l.add(new State(A, y, z)); l.add(new State(x, B, z)); l.add(new State(x, y, C));
        // Empty
        l.add(new State(0, y, z)); l.add(new State(x, 0, z)); l.add(new State(x, y, 0));
        // Pour
        l.add(new State(x - Math.min(x, B - y), y + Math.min(x, B - y), z)); // x->y
        l.add(new State(x - Math.min(x, C - z), y, z + Math.min(x, C - z))); // x->z
        l.add(new State(x + Math.min(y, A - x), y - Math.min(y, A - x), z)); // y->x
        l.add(new State(x, y - Math.min(y, C - z), z + Math.min(y, C - z))); // y->z
        l.add(new State(x + Math.min(z, A - x), y, z - Math.min(z, A - x))); // z->x
        l.add(new State(x, y + Math.min(z, B - y), z - Math.min(z, B - y))); // z->y

        return l;
    }

    // ================= BFS =================
    static void bfs() {
        System.out.println("\n=== BFS Search ===");
        Queue<State> q = new LinkedList<>();
        Set<State> vis = new HashSet<>();
        State start = new State(0,0,0);
        q.add(start); vis.add(start);

        while(!q.isEmpty()) {
            State cur = q.poll();
            if(cur.isGoal()) { System.out.println("BFS: Goal reached at " + cur); return; }
            for(State n : nextStates(cur)) if(vis.add(n)) q.add(n);
        }
        System.out.println("BFS: No solution found");
    }

    // ================= DFS =================
    static boolean dfs(State cur, Set<State> vis) {
        if(cur.isGoal()) { System.out.println("DFS: Goal reached at " + cur); return true; }
        if(!vis.add(cur)) return false;
        for(State n : nextStates(cur)) if(dfs(n, vis)) return true;
        return false;
    }

    // ================= A* =================
    static void aStar() {
        System.out.println("\n=== A* Search ===");
        class Node { State s; int g, f; Node(State s, int g){this.s=s;this.g=g;this.f=g+heuristic(s);} }
        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(n->n.f));
        Set<State> vis = new HashSet<>();
        State start = new State(0,0,0); pq.add(new Node(start,0)); vis.add(start);

        while(!pq.isEmpty()){
            Node cur = pq.poll();
            if(cur.s.isGoal()){ System.out.println("A*: Goal reached at " + cur.s + " in " + cur.g + " moves"); return; }
            for(State n : nextStates(cur.s)) if(vis.add(n)) pq.add(new Node(n, cur.g+1));
        }
        System.out.println("A*: No solution found");
    }

    static int heuristic(State s) {
        return Math.min(Math.min(Math.abs(target-s.x), Math.abs(target-s.y)), Math.abs(target-s.z));
    }

    // ================= MAIN =================
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Clear input statements
        System.out.println("Enter capacity of Jug A: ");
        A = sc.nextInt();
        System.out.println("Enter capacity of Jug B: ");
        B = sc.nextInt();
        System.out.println("Enter capacity of Jug C: ");
        C = sc.nextInt();
        System.out.println("Enter target amount: ");
        target = sc.nextInt();

        System.out.println("\nStarting 3-Jug Problem with A=" + A + ", B=" + B + ", C=" + C + ", target=" + target);

        bfs();
        dfs(new State(0,0,0), new HashSet<>());
        aStar();

        sc.close();
    }
}
