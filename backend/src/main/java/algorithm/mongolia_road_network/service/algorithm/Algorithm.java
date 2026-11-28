package algorithm.mongolia_road_network.service.algorithm;

import algorithm.mongolia_road_network.graph.*;

/** Shared primitive relaxation loop. No object/collection allocation occurs inside the search. */
public abstract class Algorithm {
  protected abstract boolean breadthFirst();

  protected abstract boolean usesHeuristic();

  public final boolean findPath(SearchProblem p, SearchWorkspace w) {
    CompactRoadGraph g = p.graph;
    boolean bfs = breadthFirst();
    w.discover(p.source);
    w.dist[p.source] = 0;
    w.parentNode[p.source] = -1;
    w.parentEdge[p.source] = -1;
    if (bfs) w.enqueue(p.source);
    else w.offer(p.source, 0);
    while (!w.empty()) {
      int u = bfs ? w.dequeue() : w.pop();
      w.settle(u);
      if (u == p.goal) return true;
      if (u == p.source) {
        if (p.directEdge >= 0) relax(p, w, u, p.goal, p.directEdge, p.directCost, bfs);
        if (p.startA >= 0) relax(p, w, u, p.startA, p.startEdgeA, p.startCostA, bfs);
        if (p.startB >= 0) relax(p, w, u, p.startB, p.startEdgeB, p.startCostB, bfs);
        continue;
      }
      if (u == p.endA) relax(p, w, u, p.goal, p.endEdgeA, p.endCostA, bfs);
      if (u == p.endB) relax(p, w, u, p.goal, p.endEdgeB, p.endCostB, bfs);
      for (int e = g.firstEdge(u); e < g.endEdge(u); e++)
        if (p.filter.accepts(g, e)) relax(p, w, u, g.edgeTo(e), e, g.edgeDistance(e), bfs);
    }
    return false;
  }

  private void relax(
      SearchProblem p, SearchWorkspace w, int u, int v, int edge, double meters, boolean bfs) {
    if (w.closed(v) || bfs && w.seen(v)) return;
    float candidate = w.dist[u] + (bfs ? 1 : (float) meters);
    if (w.seen(v) && candidate >= w.dist[v]) return;
    if (!w.seen(v)) w.discover(v);
    w.dist[v] = candidate;
    w.parentNode[v] = u;
    w.parentEdge[v] = edge;
    if (bfs) w.enqueue(v);
    else w.offer(v, (float) (candidate + (usesHeuristic() ? p.heuristic(v) : 0)));
  }
}
