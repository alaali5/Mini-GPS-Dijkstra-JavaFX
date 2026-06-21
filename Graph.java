package algoProject3;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Arrays;

public class Graph {

    private String defaultSource = "";
    private String defaultDestination = "";
    private Criteria defaultCriteria = Criteria.DISTANCE;

    // ===== Nodes (sorted unique) =====
    private String[] nodes = new String[0]; // sorted unique
    private int nodeCount = 0;

    // ===== Adjacency lists (each list is an array sorted by "to") =====
    private Edge[][] adj = new Edge[0][];

    public static class Edge {
        public int to;         // index in nodes[]
        public double dist;
        public double time;

        public Edge(int to, double dist, double time) {
            this.to = to;
            this.dist = dist;
            this.time = time;
        }
    }

    // Temporary record while reading file
    private static class EdgeRecord {
        String from;
        String to;
        double dist;
        double time;

        EdgeRecord(String from, String to, double dist, double time) {
            this.from = from;
            this.to = to;
            this.dist = dist;
            this.time = time;
        }
    }

    // Getters
    public String getDefaultSource() { return defaultSource; }
    public String getDefaultDestination() { return defaultDestination; }
    public Criteria getDefaultCriteria() { return defaultCriteria; }

    public int getNodeCount() { return nodeCount; }
    public String getNodeName(int idx) { return nodes[idx]; }

    public Edge[] getNeighbors(int u) {
        if (u < 0 || u >= nodeCount) return new Edge[0];
        return adj[u];
    }

    // Binary Search on sorted nodes[]
    public int indexOfNode(String name) {
        if (name == null) return -1;
        String key = name.trim();
        int pos = Arrays.binarySearch(nodes, 0, nodeCount, key);
        return pos >= 0 ? pos : -1;
    }

    // Optional: Binary Search for edge existence in sorted adjacency
    public Edge findEdge(int fromIndex, int toIndex) {
        if (fromIndex < 0 || fromIndex >= nodeCount) return null;
        Edge[] list = adj[fromIndex];
        int lo = 0, hi = list.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int mTo = list[mid].to;
            if (mTo == toIndex) return list[mid];
            if (mTo < toIndex) lo = mid + 1;
            else hi = mid - 1;
        }
        return null;
    }

    public void clear() {
        defaultSource = "";
        defaultDestination = "";
        defaultCriteria = Criteria.DISTANCE;

        nodes = new String[0];
        nodeCount = 0;

        adj = new Edge[0][];
    }

    // File format:
    //  - Optional header line: source destination choice(1 distance, 2 time, 3 both)
    //  - Edge lines: u v distance time
    // Nodes are Strings (e.g., "A" or "3050")
    public void loadFromFile(String path) throws Exception {
        clear();

        // 1) Read file & collect edges + node names (NO ArrayList)
        EdgeRecord[] edges = new EdgeRecord[4096];
        int edgeCount = 0;

        String[] nodePool = new String[8192];
        int poolCount = 0;

        BufferedReader br = new BufferedReader(new FileReader(path));
        String line;
        boolean headerParsed = false;
        int lineNo = 0;

        while ((line = br.readLine()) != null) {
            lineNo++;
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;

            String[] parts = line.split("\\s+");

            // Header
            if (!headerParsed && parts.length == 3 && isChoice(parts[2])) {
                defaultSource = parts[0].trim();
                defaultDestination = parts[1].trim();

                int ch = Integer.parseInt(parts[2]);
                defaultCriteria = (ch == 1) ? Criteria.DISTANCE
                        : (ch == 2) ? Criteria.TIME
                        : Criteria.BOTH;

                // add header nodes to pool
                if (poolCount == nodePool.length) nodePool = Arrays.copyOf(nodePool, nodePool.length * 2);
                nodePool[poolCount++] = defaultSource;

                if (poolCount == nodePool.length) nodePool = Arrays.copyOf(nodePool, nodePool.length * 2);
                nodePool[poolCount++] = defaultDestination;

                headerParsed = true;
                continue;
            }

            // ===== Edge line =====
            if (parts.length != 4) {
                br.close();
                throw new IllegalArgumentException("Invalid format at line " + lineNo + ": " + line);
            }

            String u = parts[0].trim();
            String v = parts[1].trim();

            double dist, time;
            try {
                dist = Double.parseDouble(parts[2]);
                time = Double.parseDouble(parts[3]);
            } catch (NumberFormatException ex) {
                br.close();
                throw new IllegalArgumentException("Invalid number at line " + lineNo + ": " + line);
            }

            // store edge record
            if (edgeCount == edges.length) edges = Arrays.copyOf(edges, edges.length * 2);
            edges[edgeCount++] = new EdgeRecord(u, v, dist, time);

            // collect node names
            if (poolCount == nodePool.length) nodePool = Arrays.copyOf(nodePool, nodePool.length * 2);
            nodePool[poolCount++] = u;

            if (poolCount == nodePool.length) nodePool = Arrays.copyOf(nodePool, nodePool.length * 2);
            nodePool[poolCount++] = v;
        }
        br.close();

        if (poolCount == 0) {
            throw new IllegalStateException("Empty graph file.");
        }

        // ===== 2) Build sorted unique nodes[] =====
        String[] all = Arrays.copyOf(nodePool, poolCount);
        Arrays.sort(all);

        nodes = uniqueSorted(all);
        nodeCount = nodes.length;

        if (nodeCount == 0) {
            throw new IllegalStateException("No nodes parsed from file.");
        }

        // ===== 3) Count out-degrees =====
        int[] deg = new int[nodeCount];
        for (int i = 0; i < edgeCount; i++) {
            EdgeRecord er = edges[i];
            int from = Arrays.binarySearch(nodes, er.from);
            int to = Arrays.binarySearch(nodes, er.to);
            if (from < 0 || to < 0) continue;
            deg[from]++;
        }

        // ===== 4) Allocate adjacency arrays =====
        adj = new Edge[nodeCount][];
        for (int i = 0; i < nodeCount; i++) {
            adj[i] = new Edge[deg[i]];
            deg[i] = 0; // reuse as write pointer
        }

        // 5) Fill adjacency
        for (int i = 0; i < edgeCount; i++) {
            EdgeRecord er = edges[i];
            int from = Arrays.binarySearch(nodes, er.from);
            int to = Arrays.binarySearch(nodes, er.to);
            if (from < 0 || to < 0) continue;

            int pos = deg[from]++;
            adj[from][pos] = new Edge(to, er.dist, er.time);
        }

        // 6) Sort each adjacency list by 'to' (for Binary Search on edges)
        for (int i = 0; i < nodeCount; i++) {
            Arrays.sort(adj[i], (a, b) -> Integer.compare(a.to, b.to));
        }
    }

    // Helpers
    private boolean isChoice(String s) {
        try {
            int v = Integer.parseInt(s);
            return v == 1 || v == 2 || v == 3;
        } catch (Exception e) {
            return false;
        }
    }

    private String[] uniqueSorted(String[] sorted) {
        int n = sorted.length;
        String[] tmp = new String[n];
        int k = 0;

        String prev = null;
        for (int i = 0; i < n; i++) {
            String cur = sorted[i];
            if (cur == null) continue;

            // Optional: ignore empty tokens
            if (cur.isEmpty()) continue;

            if (prev == null || !cur.equals(prev)) {
                tmp[k++] = cur;
                prev = cur;
            }
        }
        return Arrays.copyOf(tmp, k);
    }
}
