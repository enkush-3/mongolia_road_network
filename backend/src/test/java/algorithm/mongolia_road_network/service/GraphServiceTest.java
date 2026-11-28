package algorithm.mongolia_road_network.service;

import static org.junit.jupiter.api.Assertions.*;

import algorithm.mongolia_road_network.graph.*;
import org.junit.jupiter.api.Test;

class GraphServiceTest {
  @Test
  void sharesAnImmutableGraphAcrossFacadeCalls() {
    CompactRoadGraph g = GraphFixtures.diamond();
    GraphService s =
        new GraphService(
            new SpatialGridIndex(g),
            new RoutingEngine(g, new SearchWorkspacePool(g.nodeCount() + 2, 2)));
    RouteFilter f = GraphFixtures.all();
    Snap a = s.snap(47.9, 106.9, f, true), b = s.snap(47.902, 106.902, f, false);
    for (String algo : new String[] {"dijkstra", "astar", "bfs", "a*"})
      assertEquals(200, s.route(a, b, algo, f, 47.9, 106.9, 47.902, 106.902).distance(), .1);
    assertThrows(IllegalArgumentException.class,
        () -> s.route(a, b, "dfs", f, 47.9, 106.9, 47.902, 106.902));
  }

  @Test
  void emptyDatasetHasNoSnap() {
    CompactRoadGraph g = CompactRoadGraph.empty();
    assertNull(
        new GraphService(
                new SpatialGridIndex(g), new RoutingEngine(g, new SearchWorkspacePool(2, 1)))
            .snap(47.9, 106.9, GraphFixtures.all(), true));
  }
}
