package algorithm.mongolia_road_network.service.algorithm;

import static org.junit.jupiter.api.Assertions.*;

import algorithm.mongolia_road_network.graph.*;
import org.junit.jupiter.api.*;

public abstract class AlgorithmTests {
  protected abstract String algorithm();

  protected CompactRoadGraph graph;

  @BeforeEach
  void setUp() {
    graph = GraphFixtures.diamond();
  }

  @Test
  void findsRouteAndReconstructsCoordinates() {
    RouteResult r =
        GraphFixtures.route(graph, algorithm(), GraphFixtures.all(), 47.9, 106.9, 47.902, 106.902);
    assertNotNull(r);
    assertEquals(200, r.distance(), .1);
    assertEquals(47.9, r.path().get(0).getLat(), 1e-6);
    assertEquals(47.902, r.path().get(r.path().size() - 1).getLat(), 1e-6);
    assertTrue(r.visitedNodes() > 0);
    assertTrue(r.computeMs() >= 0);
  }

  @Test
  void noRouteAcrossComponents() {
    assertNull(GraphFixtures.route(graph, algorithm(), GraphFixtures.all(), 47.9, 106.9, 49, 107));
  }

  @Test
  void sourceEqualsTarget() {
    RouteResult r =
        GraphFixtures.route(graph, algorithm(), GraphFixtures.all(), 47.9, 106.9, 47.9, 106.9);
    assertEquals(0, r.distance());
    assertEquals(1, r.path().size());
    assertEquals(1, r.visitedNodes());
  }

  @Test
  void filtersAreAppliedInsideTheSearch() {
    RouteFilter f = new RouteFilter("all", null, "asphalt", null, null, null, null);
    assertNull(GraphFixtures.route(graph, algorithm(), f, 47.9, 106.9, 47.902, 106.902));
  }

  @Test
  void directedSinkHasNoReverseRoute() {
    assertNotNull(
        GraphFixtures.route(graph, algorithm(), GraphFixtures.all(), 49, 107, 49.001, 107.001));
    assertNull(
        GraphFixtures.route(graph, algorithm(), GraphFixtures.all(), 49.001, 107.001, 49, 107));
  }
}
