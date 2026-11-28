package algorithm.mongolia_road_network.graph;

import algorithm.mongolia_road_network.model.PathResponse;
import algorithm.mongolia_road_network.service.algorithm.*;
import java.util.*;

public final class RoutingEngine {
  private final CompactRoadGraph graph;
  private final SearchWorkspacePool pool;
  private final Algorithm astar = new AStarAlgorithm(),
      dijkstra = new DijkstraAlgorithm(),
      bfs = new BreadthFirstSearchAlgorithm();

  public RoutingEngine(CompactRoadGraph graph, SearchWorkspacePool pool) {
    this.graph = graph;
    this.pool = pool;
  }

  public RouteResult route(
      Snap start,
      Snap end,
      String name,
      RouteFilter filter,
      double startLat,
      double startLon,
      double endLat,
      double endLon) {
    Algorithm algorithm =
        switch (name.toLowerCase(Locale.ROOT)) {
          case "astar", "a*" -> astar;
          case "dijkstra" -> dijkstra;
          case "bfs" -> bfs;
          default -> throw new IllegalArgumentException("Unknown algorithm: " + name);
        };
    SearchProblem p = new SearchProblem(graph, filter, start, end);
    SearchWorkspace w = pool.acquire();
    try {
      w.begin();
      long begin = System.nanoTime();
      boolean found = algorithm.findPath(p, w);
      double ms = (System.nanoTime() - begin) / 1_000_000.0;
      if (!found) return null;
      // The only route-sized allocations occur after the timed search has finished.
      int count = 0;
      for (int at = p.goal; at != p.source; at = w.parentNode[at]) {
        if (++count > w.parentNode.length)
          throw new IllegalStateException("Cyclic search predecessor");
      }
      int[] nodes = new int[count + 1], edges = new int[count];
      int at = p.goal;
      nodes[count] = at;
      for (int i = count - 1; i >= 0; i--) {
        edges[i] = w.parentEdge[at];
        at = w.parentNode[at];
        nodes[i] = at;
      }
      List<PathResponse> coordinates = new ArrayList<>();
      append(coordinates, startLat, startLon);
      append(coordinates, start.latE6() * 1e-6, start.lonE6() * 1e-6);
      double distance =
          RoadRules.distance(startLat, startLon, start.latE6() * 1e-6, start.lonE6() * 1e-6)
              + RoadRules.distance(endLat, endLon, end.latE6() * 1e-6, end.lonE6() * 1e-6);
      for (int i = 0; i < count; i++) {
        int u = nodes[i], v = nodes[i + 1], e = edges[i];
        distance += p.transitionDistance(u, v, e);
        if (e < 0) {
          if (v < graph.nodeCount()) appendNode(coordinates, v);
          continue;
        }
        int first = graph.geometryStart(e), last = graph.geometryEnd(e);
        if (u == p.source && start.node() < 0) first = p.position(start, e) + 1;
        if (v == p.goal && end.node() < 0) last = p.position(end, e) + 1;
        for (int j = first; j < last; j++)
          append(coordinates, graph.geometryLat(j) * 1e-6, graph.geometryLon(j) * 1e-6);
        if (v < graph.nodeCount()) appendNode(coordinates, v);
      }
      append(coordinates, endLat, endLon);
      double rounded = Math.round(distance * 10) / 10.0;
      return new RouteResult(
          coordinates,
          rounded,
          Math.round(rounded / RoadRules.speedMps(filter.mode) * 10) / 10.0,
          Math.round(ms * 100) / 100.0,
          Math.max(0, w.visitedCount - 2)); // exclude the two synthetic endpoint vertices
    } finally {
      pool.release(w);
    }
  }

  private void appendNode(List<PathResponse> coords, int node) {
    append(coords, graph.nodeLat(node) * 1e-6, graph.nodeLon(node) * 1e-6);
  }

  private static void append(List<PathResponse> coords, double lat, double lon) {
    if (!coords.isEmpty()) {
      PathResponse last = coords.get(coords.size() - 1);
      if (Math.abs(last.getLat() - lat) <= 1e-6 && Math.abs(last.getLng() - lon) <= 1e-6) return;
    }
    coords.add(new PathResponse(lat, lon));
  }
}
