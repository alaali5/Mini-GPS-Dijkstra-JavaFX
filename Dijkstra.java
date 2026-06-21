package algoProject3;

import java.util.PriorityQueue;

public class Dijkstra {

    private static class State {
        int node;
        double cost;
        State(int node, double cost) { this.node = node; this.cost = cost; }
    }

    public static PathResult run(Graph g, String srcName, String dstName, Criteria criteria) {

        int src = g.indexOfNode(srcName);
        int dst = g.indexOfNode(dstName);

        if (src < 0 || dst < 0) {
            return new PathResult("", Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);
        }

        int n = g.getNodeCount();

        double[] bestCost = new double[n];
        double[] bestDist = new double[n];
        double[] bestTime = new double[n];
        int[] parent = new int[n];
        boolean[] visited = new boolean[n];

        for (int i = 0; i < n; i++) {
            bestCost[i] = Double.POSITIVE_INFINITY;
            bestDist[i] = Double.POSITIVE_INFINITY;
            bestTime[i] = Double.POSITIVE_INFINITY;
            parent[i] = -1;
        }

        bestCost[src] = 0.0;
        bestDist[src] = 0.0;
        bestTime[src] = 0.0;

        PriorityQueue<State> pq = new PriorityQueue<>(
                (x, y) -> Double.compare(x.cost, y.cost)
        );

        pq.add(new State(src, 0.0));

        while (!pq.isEmpty()) {
            State cur = pq.poll();

            int u = cur.node;

            if (visited[u]) continue;
            visited[u] = true;

            if (u == dst) break;

            Graph.Edge[] neighbors = g.getNeighbors(u);
            for (int i = 0; i < neighbors.length; i++) {
                Graph.Edge e = neighbors[i];
                int v = e.to;
                if (visited[v]) continue;

                double edgeCost = (criteria == Criteria.TIME) ? e.time : e.dist;

                double newCost = bestCost[u] + edgeCost;
                if (newCost < bestCost[v]) {
                    bestCost[v] = newCost;
                    bestDist[v] = bestDist[u] + e.dist;
                    bestTime[v] = bestTime[u] + e.time;
                    parent[v] = u;
                    pq.add(new State(v, newCost));
                }
            }
        }

        if (Double.isInfinite(bestCost[dst])) {
            return new PathResult("", Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);
        }

        String path = buildPathText(g, parent, src, dst);
        return new PathResult(path, bestCost[dst], bestDist[dst], bestTime[dst]);
    }

    private static String buildPathText(Graph g, int[] parent, int src, int dst) {
        int n = parent.length;
        int[] stack = new int[n];
        int top = 0;

        int cur = dst;
        while (cur != -1) {
            stack[top++] = cur;
            if (cur == src) break;
            cur = parent[cur];
        }

        if (top == 0 || stack[top - 1] != src) return "";

        StringBuilder sb = new StringBuilder();
        for (int i = top - 1; i >= 0; i--) {
            sb.append(g.getNodeName(stack[i]));
            if (i != 0) sb.append(" -> ");
        }
        return sb.toString();
    }
}
