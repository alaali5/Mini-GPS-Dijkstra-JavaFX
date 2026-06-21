package algoProject3;

public class PathResult {
    private final String pathText;
    private final double totalCost;
    private final double totalDistance;
    private final double totalTime;

    public PathResult(String pathText, double totalCost, double totalDistance, double totalTime) {
        this.pathText = pathText;
        this.totalCost = totalCost;
        this.totalDistance = totalDistance;
        this.totalTime = totalTime;
    }

    public String getPathText() { return pathText; }
    public double getTotalCost() { return totalCost; }
    public double getTotalDistance() { return totalDistance; }
    public double getTotalTime() { return totalTime; }
}
