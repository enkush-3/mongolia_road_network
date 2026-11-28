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
      List<RouteSegment> segments = new ArrayList<>();
      append(coordinates, startLat, startLon);
      append(coordinates, start.latE6() * 1e-6, start.lonE6() * 1e-6);
      double startGap = RoadRules.distance(startLat, startLon, start.latE6() * 1e-6, start.lonE6() * 1e-6);
      segment(segments, "connector", coordinates, 0, coordinates.size() - 1, startGap);
      String legMode = null;
      int legStart = coordinates.size() - 1;
      double legDistance = 0;
      double distance =
          RoadRules.distance(startLat, startLon, start.latE6() * 1e-6, start.lonE6() * 1e-6)
              + RoadRules.distance(endLat, endLon, end.latE6() * 1e-6, end.lonE6() * 1e-6);
      for (int i = 0; i < count; i++) {
        int u = nodes[i], v = nodes[i + 1], e = edges[i];
        double cost = p.transitionDistance(u, v, e);
        distance += cost;
        if (e >= 0 && cost > 0) {
          String kind = filter.mode == RoadRules.WALK || filter.mode == RoadRules.ALL && RoadRules.pedestrianClass(graph.edgeClass(e))
              ? "walking" : modeName(filter.mode);
          if (!kind.equals(legMode)) {
            segment(segments, legMode, coordinates, legStart, coordinates.size() - 1, legDistance);
            legMode = kind;
            legStart = coordinates.size() - 1;
            legDistance = 0;
          }
          legDistance += cost;
        }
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
      segment(segments, legMode, coordinates, legStart, coordinates.size() - 1, legDistance);
      int endStart = coordinates.size() - 1;
      append(coordinates, endLat, endLon);
      double endGap = RoadRules.distance(endLat, endLon, end.latE6() * 1e-6, end.lonE6() * 1e-6);
      segment(segments, "connector", coordinates, endStart, coordinates.size() - 1, endGap);
      double rounded = Math.round(distance * 10) / 10.0;
      return new RouteResult(
          coordinates,
          rounded,
          Math.round(segments.stream().mapToDouble(RouteSegment::duration).sum() * 10) / 10.0,
          Math.round(ms * 100) / 100.0,
          Math.max(0, w.visitedCount - 2), segments, 0, 0); // exclude synthetic vertices
    } finally {
      pool.release(w);
    }
  }

  public static String modeName(int mode) {
    return switch (mode) {
      case RoadRules.WALK -> "walking";
      case RoadRules.BIKE -> "cycling";
      case RoadRules.CAR -> "driving";
      case RoadRules.TRANSIT -> "transit";
      default -> "all";
    };
  }

  private static void segment(List<RouteSegment> result, String mode, List<PathResponse> points, int from, int to, double distance) {
    if (mode == null || to <= from || distance <= 0) return;
    int speedMode = switch (mode) {
      case "walking", "connector" -> RoadRules.WALK;
      case "cycling" -> RoadRules.BIKE;
      case "transit" -> RoadRules.TRANSIT;
      default -> RoadRules.CAR;
    };
    result.add(new RouteSegment(mode, List.copyOf(points.subList(from, to + 1)), distance,
        distance / RoadRules.speedMps(speedMode), !mode.equals("connector")));
  }

  /** Nearest transfer by pedestrian network distance, not a straight line across roads. */
  public Snap nearestTransfer(Snap pedestrian, RouteFilter vehicle, boolean boarding, BitSet vehicleReachable) {
    if (pedestrian == null) return null;
    RouteFilter walk = new RouteFilter("walking", null, null, null, null, null, null);
    SearchProblem p = new SearchProblem(graph, walk, pedestrian, pedestrian);
    SearchWorkspace w = pool.acquire();
    try {
      w.begin();
      seed(w, boarding ? p.startA : p.endA, boarding ? p.startCostA : p.endCostA);
      seed(w, boarding ? p.startB : p.endB, boarding ? p.startCostB : p.endCostB);
      while (!w.empty()) {
        int u = w.pop();
        w.settle(u);
        if (vehicleReachable.get(u) && graph.eligibleNode(u, vehicle, boarding)) return Snap.node(graph, u);
        int first = boarding ? graph.firstEdge(u) : graph.incomingHead[u];
        int last = boarding ? graph.endEdge(u) : graph.incomingHead[u + 1];
        for (int i = first; i < last; i++) {
          int e = boarding ? i : graph.incomingEdge[i];
          if (!walk.accepts(graph, e)) continue;
          int v = boarding ? graph.edgeTo(e) : graph.edgeFrom(e);
          if (!w.closed(v)) seed(w, v, w.dist[u] + graph.edgeDistance(e));
        }
      }
      return null;
    } finally {
      pool.release(w);
    }
  }

  /** Small request-local bitset; traversal borrows the same bounded workspace pool. */
  public BitSet reachable(Snap endpoint, RouteFilter filter, boolean forward) {
    SearchProblem p = new SearchProblem(graph, filter, endpoint, endpoint);
    BitSet reached = new BitSet(graph.nodeCount());
    SearchWorkspace w = pool.acquire();
    try {
      w.begin();
      int a = forward ? p.startA : p.endA, b = forward ? p.startB : p.endB;
      for (int node : new int[] {a, b}) if (node >= 0 && !reached.get(node)) {
        reached.set(node); w.enqueue(node);
      }
      while (!w.empty()) {
        int u = w.dequeue();
        int first = forward ? graph.firstEdge(u) : graph.incomingHead[u];
        int last = forward ? graph.endEdge(u) : graph.incomingHead[u + 1];
        for (int i = first; i < last; i++) {
          int e = forward ? i : graph.incomingEdge[i];
          if (!filter.accepts(graph, e)) continue;
          int v = forward ? graph.edgeTo(e) : graph.edgeFrom(e);
          if (!reached.get(v)) { reached.set(v); w.enqueue(v); }
        }
      }
      return reached;
    } finally {
      pool.release(w);
    }
  }

  private static void seed(SearchWorkspace w, int node, double cost) {
    if (node < 0 || w.seen(node) && cost >= w.dist[node]) return;
    if (!w.seen(node)) w.discover(node);
    w.dist[node] = (float) cost;
    w.offer(node, (float) cost);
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
