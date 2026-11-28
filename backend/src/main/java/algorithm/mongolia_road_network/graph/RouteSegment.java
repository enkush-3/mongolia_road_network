package algorithm.mongolia_road_network.graph;

import algorithm.mongolia_road_network.model.PathResponse;
import java.util.List;

/** A contiguous route leg. Unmapped endpoint connectors are explicitly distinguished. */
public record RouteSegment(String mode, List<PathResponse> path, double distance, double duration, boolean mapped) {}
