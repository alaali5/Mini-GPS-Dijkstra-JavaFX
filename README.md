# Mini GPS - Dijkstra JavaFX

A JavaFX desktop application that uses Dijkstra's algorithm to find the best route between two nodes based on distance, time, or both.

## Main Files

- `Main.java`: JavaFX user interface
- `Graph.java`: loads and stores graph data
- `Dijkstra.java`: shortest path algorithm
- `PathResult.java`: stores the result
- `Criteria.java`: distance/time/both options
- `Node.java` and `Edge.java`: basic object classes

## Input File Format

Optional header:

```text
source destination choice
```

Choice:
```text
1 = shortest distance
2 = least time
3 = both
```

Edge format:

```text
from to distance time
```

Example:

```text
3050 4030 3
3050 4010 5.5 8
4010 4030 7.0 10
3050 4020 12.0 15
4020 4030 3.0 5
```
