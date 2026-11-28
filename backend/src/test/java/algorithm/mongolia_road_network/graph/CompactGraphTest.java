package algorithm.mongolia_road_network.graph;

import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.GZIPOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CompactGraphTest {
  @TempDir Path temp;

  @Test
  void degreeTwoChainsKeepEveryCurvePoint() {
    CompactRoadGraph g = GraphFixtures.curve(3);
    assertEquals(6, g.originalNodeCount());
    assertEquals(10, g.originalEdgeCount());
    assertEquals(2, g.nodeCount());
    assertEquals(2, g.edgeCount());
    assertEquals(8, g.geometryPointCount());
    RouteResult r =
        GraphFixtures.route(g, "dijkstra", GraphFixtures.all(), 47.9, 106.9, 47.905, 106.901);
    assertEquals(500, r.distance(), .1);
    assertEquals(6, r.path().size());
  }

  @Test
  void snappingBothEndsInsideSameChainUsesPartialGeometryAndDirection() {
    CompactRoadGraph g = GraphFixtures.curve(1);
    RouteResult r =
        GraphFixtures.route(g, "astar", GraphFixtures.all(), 47.901, 106.901, 47.904, 106.9);
    assertNotNull(r);
    assertEquals(300, r.distance(), .1);
    assertEquals(4, r.path().size());
    assertNull(
        GraphFixtures.route(g, "astar", GraphFixtures.all(), 47.904, 106.9, 47.901, 106.901));
  }

  @Test
  void bidirectionalInteriorSnappingDoesNotTakeAnEndpointDetour() {
    CompactRoadGraph g = GraphFixtures.curve(3);
    for (String algo : new String[] {"astar", "dijkstra", "bfs"}) {
      RouteResult r =
          GraphFixtures.route(g, algo, GraphFixtures.all(), 47.904, 106.9, 47.901, 106.901);
      assertEquals(300, r.distance(), .1);
      assertEquals(4, r.path().size());
    }
  }

  @Test
  void attributesAndDirectionChangesRemainJunctions() {
    CompactGraphBuilder b = new CompactGraphBuilder();
    var a = GraphFixtures.attributes(b, "residential", "asphalt", null, 40, 0);
    var c = GraphFixtures.attributes(b, "residential", "gravel", null, 40, 0);
    int u = b.node(1, 1), v = b.node(1, 1.001), w = b.node(1, 1.002);
    b.segment(u, v, 100, 3, a);
    b.segment(v, w, 100, 3, c);
    assertEquals(3, b.build().nodeCount());
    CompactGraphBuilder d = new CompactGraphBuilder();
    var attr = GraphFixtures.attributes(d, "residential", null, null, 40, 0);
    u = d.node(1, 1);
    v = d.node(1, 1.001);
    w = d.node(1, 1.002);
    d.segment(u, v, 100, 1, attr);
    d.segment(w, v, 100, 1, attr);
    assertEquals(3, d.build().nodeCount());
  }

  @Test
  void pureCycleRetainsAnAnchorAndGeometry() {
    CompactGraphBuilder b = new CompactGraphBuilder();
    var a = GraphFixtures.attributes(b, "residential", null, null, 40, 0);
    int u = b.node(1, 1), v = b.node(1, 1.001), w = b.node(1.001, 1.001);
    b.segment(u, v, 100, 3, a);
    b.segment(v, w, 100, 3, a);
    b.segment(w, u, 100, 3, a);
    CompactRoadGraph g = b.build();
    assertEquals(1, g.nodeCount());
    assertEquals(2, g.edgeCount());
    assertEquals(4, g.geometryPointCount());
    assertNotNull(GraphFixtures.route(g, "dijkstra", GraphFixtures.all(), 1, 1.001, 1.001, 1.001));
  }

  @Test
  void e6QuantizationNeverJoinsDistinctNearbyRoads() {
    CompactGraphBuilder b = new CompactGraphBuilder();
    var a = GraphFixtures.attributes(b, "residential", null, null, 40, 0);
    int u = b.node(1, 1),
        v = b.node(1, 1.001),
        w = b.node(1.0000001, 1),
        x = b.node(1.0000001, 1.001);
    assertNotEquals(u, w);
    b.segment(u, v, 100, 3, a);
    b.segment(w, x, 100, 3, a);
    assertEquals(4, b.build().nodeCount());
  }

  @Test
  void versionedBinaryRoundTripAndCorruptionDetection() throws Exception {
    CompactRoadGraph g = GraphFixtures.curve(3);
    Path p = temp.resolve("graph.gz");
    GraphIO.write(p, g);
    CompactRoadGraph read = GraphIO.read(p);
    assertEquals(g.nodeCount(), read.nodeCount());
    assertEquals(g.geometryPointCount(), read.geometryPointCount());
    assertEquals(
        500,
        GraphFixtures.route(read, "astar", GraphFixtures.all(), 47.9, 106.9, 47.905, 106.901)
            .distance(),
        .1);
    byte[] bytes = Files.readAllBytes(p);
    bytes[bytes.length - 7] ^= 32;
    Files.write(p, bytes);
    assertThrows(IOException.class, () -> GraphIO.read(p));
    Files.write(p, Arrays.copyOf(bytes, bytes.length / 2));
    assertThrows(IOException.class, () -> GraphIO.read(p));
  }

  @Test
  void rejectsIncompatibleFormatAndHugeCountsBeforeAllocation() throws Exception {
    Path p = temp.resolve("bad.gz");
    try (DataOutputStream out =
        new DataOutputStream(new GZIPOutputStream(Files.newOutputStream(p)))) {
      out.writeInt(0x4D524E47);
      out.writeInt(999);
    }
    assertThrows(IOException.class, () -> GraphIO.read(p));
    try (DataOutputStream out =
        new DataOutputStream(new GZIPOutputStream(Files.newOutputStream(p)))) {
      out.writeInt(0x4D524E47);
      out.writeInt(1);
      out.writeInt(Integer.MAX_VALUE);
    }
    assertThrows(IOException.class, () -> GraphIO.read(p));
  }

  @Test
  void aStarBoundIsConsistentAndMatchesDijkstraOnRandomDirectedGraphs() {
    Random random = new Random(20261127);
    for (int trial = 0; trial < 15; trial++) {
      CompactGraphBuilder b = new CompactGraphBuilder();
      var attr = GraphFixtures.attributes(b, "residential", null, null, 40, 0);
      int[] ids = new int[30];
      for (int i = 0; i < ids.length; i++) ids[i] = b.node(47 + i * .0001, 106 + (i % 4) * .0001);
      for (int i = 0; i < ids.length - 1; i++)
        b.segment(ids[i], ids[i + 1], 20 + random.nextInt(100), 3, attr);
      for (int i = 0; i < 80; i++) {
        int u = random.nextInt(30), v = random.nextInt(30);
        if (u != v) b.segment(u, v, 20 + random.nextInt(300), 1, attr);
      }
      CompactRoadGraph g = b.build();
      for (int target = 0; target < g.nodeCount(); target++)
        for (int u = 0; u < g.nodeCount(); u++)
          for (int e = g.firstEdge(u); e < g.endEdge(u); e++)
            assertTrue(
                g.heuristic(u, g.nodeLat(target), g.nodeLon(target))
                    <= g.edgeDistance(e)
                        + g.heuristic(g.edgeTo(e), g.nodeLat(target), g.nodeLon(target))
                        + .0001);
      RouteResult
          a = GraphFixtures.route(g, "astar", GraphFixtures.all(), 47, 106, 47.0029, 106.0001),
          d = GraphFixtures.route(g, "dijkstra", GraphFixtures.all(), 47, 106, 47.0029, 106.0001);
      assertEquals(d.distance(), a.distance(), .1);
    }
  }

  @Test
  void pooledConcurrentSearchesDoNotShareParentsOrVisitedState() throws Exception {
    CompactRoadGraph g = GraphFixtures.diamond();
    SpatialGridIndex index = new SpatialGridIndex(g);
    RoutingEngine e = new RoutingEngine(g, new SearchWorkspacePool(g.nodeCount() + 2, 2));
    RouteFilter f = GraphFixtures.all();
    Snap s = index.nearest(47.9, 106.9, f, true), t = index.nearest(47.902, 106.902, f, false);
    ExecutorService threads = Executors.newFixedThreadPool(6);
    try {
      List<Future<RouteResult>> futures = new ArrayList<>();
      for (int i = 0; i < 60; i++) {
        String algo = new String[] {"astar", "dijkstra", "bfs"}[i % 3];
        futures.add(threads.submit(() -> e.route(s, t, algo, f, 47.9, 106.9, 47.902, 106.902)));
      }
      for (Future<RouteResult> result : futures)
        assertEquals(200, result.get(5, TimeUnit.SECONDS).distance(), .1);
    } finally {
      threads.shutdownNow();
    }
  }
}
