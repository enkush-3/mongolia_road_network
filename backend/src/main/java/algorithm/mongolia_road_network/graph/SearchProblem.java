package algorithm.mongolia_road_network.graph;

/** Up to two source/target partial-edge connections and an optional same-edge direct connection. */
public final class SearchProblem {
  public final CompactRoadGraph graph;
  public final RouteFilter filter;
  public final Snap start, end;
  public final int source,
      goal,
      startA,
      startB,
      startEdgeA,
      startEdgeB,
      endA,
      endB,
      endEdgeA,
      endEdgeB,
      directEdge;
  public final double startCostA, startCostB, endCostA, endCostB, directCost;

  public SearchProblem(CompactRoadGraph g, RouteFilter f, Snap s, Snap t) {
    graph = g;
    filter = f;
    start = s;
    end = t;
    source = g.nodeCount();
    goal = source + 1;
    if (s.node() >= 0) {
      startA = s.node();
      startB = -1;
      startEdgeA = startEdgeB = -1;
      startCostA = startCostB = 0;
    } else {
      int e = s.edge(), r = g.reverseEdge(e);
      startA = f.accepts(g, e) ? g.edgeTo(e) : -1;
      startEdgeA = e;
      startCostA = Math.max(0, g.edgeDistance(e) - s.offsetMeters());
      startB = r >= 0 && f.accepts(g, r) ? g.edgeTo(r) : -1;
      startEdgeB = r;
      startCostB = s.offsetMeters();
    }
    if (t.node() >= 0) {
      endA = t.node();
      endB = -1;
      endEdgeA = endEdgeB = -1;
      endCostA = endCostB = 0;
    } else {
      int e = t.edge(), r = g.reverseEdge(e);
      endA = f.accepts(g, e) ? g.edgeFrom(e) : -1;
      endEdgeA = e;
      endCostA = t.offsetMeters();
      endB = r >= 0 && f.accepts(g, r) ? g.edgeFrom(r) : -1;
      endEdgeB = r;
      endCostB = Math.max(0, g.edgeDistance(e) - t.offsetMeters());
    }
    int direct = -1;
    double cost = 0;
    if (s.node() < 0 && t.node() < 0 && canonical(g, s.edge()) == canonical(g, t.edge())) {
      int e = canonical(g, s.edge());
      double a = s.edge() == e ? s.offsetMeters() : g.edgeDistance(e) - s.offsetMeters();
      double b = t.edge() == e ? t.offsetMeters() : g.edgeDistance(e) - t.offsetMeters();
      if (b >= a && f.accepts(g, e)) {
        direct = e;
        cost = b - a;
      } else if (a >= b && g.reverseEdge(e) >= 0 && f.accepts(g, g.reverseEdge(e))) {
        direct = g.reverseEdge(e);
        cost = a - b;
      }
    }
    directEdge = direct;
    directCost = cost;
  }

  private static int canonical(CompactRoadGraph g, int e) {
    return g.reverseEdge(e) >= 0 ? Math.min(e, g.reverseEdge(e)) : e;
  }

  public double heuristic(int node) {
    if (node >= graph.nodeCount()) return 0;
    double a =
        endA >= 0
            ? graph.heuristic(node, graph.nodeLat(endA), graph.nodeLon(endA)) + endCostA
            : Double.POSITIVE_INFINITY;
    double b =
        endB >= 0
            ? graph.heuristic(node, graph.nodeLat(endB), graph.nodeLon(endB)) + endCostB
            : Double.POSITIVE_INFINITY;
    double bound = Math.min(a, b);
    return Double.isFinite(bound) ? bound : 0;
  }

  public double transitionDistance(int u, int v, int e) {
    if (u == source) {
      if (v == goal) return directCost;
      if (v == startA && e == startEdgeA) return startCostA;
      return startCostB;
    }
    if (v == goal) {
      if (u == endA && e == endEdgeA) return endCostA;
      return endCostB;
    }
    return graph.edgeDistance(e);
  }

  public int position(Snap snap, int edge) {
    int relative = snap.point() - graph.geometryStart(snap.edge());
    return edge == snap.edge()
        ? graph.geometryStart(edge) + relative
        : graph.geometryEnd(edge) - 1 - relative;
  }
}
