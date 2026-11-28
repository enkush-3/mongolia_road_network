package algorithm.mongolia_road_network.graph;

import algorithm.mongolia_road_network.model.PathResponse;
import java.util.List;

public record RouteResult(
    List<PathResponse> path,
    double distance,
    double duration,
    double computeMs,
    int visitedNodes) {}
