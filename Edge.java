package algoProject3;

public class Edge {
    private final Node from;
    private final Node to;
    private final double distanceKm;
    private final double timeMin;

    public Edge(Node from, Node to, double distanceKm, double timeMin) {
        if (from == null || to == null) throw new IllegalArgumentException("Edge nodes can't be null");
        if (distanceKm < 0 || timeMin < 0) throw new IllegalArgumentException("Distance/Time must be >= 0");

        this.from = from;
        this.to = to;
        this.distanceKm = distanceKm;
        this.timeMin = timeMin;
    }

    public Node getFrom() { return from; }
    public Node getTo() { return to; }
    public double getDistanceKm() { return distanceKm; }
    public double getTimeMin() { return timeMin; }

    @Override
    public String toString() {
        return from + " -> " + to + " (d=" + distanceKm + "km, t=" + timeMin + "min)";
    }
}
