package algoProject3;

public class Node {
    private final String name;

    public Node(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Node name can't be empty");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
