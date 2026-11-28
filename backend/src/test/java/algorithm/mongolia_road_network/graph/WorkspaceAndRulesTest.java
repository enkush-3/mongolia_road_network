package algorithm.mongolia_road_network.graph;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class WorkspaceAndRulesTest {
  @Test
  void indexedHeapDecreasesKeysWithoutDuplicates() {
    SearchWorkspace w = new SearchWorkspace(5);
    w.begin();
    for (int i = 0; i < 5; i++) {
      w.discover(i);
      w.offer(i, 10 + i);
    }
    w.offer(4, 1);
    assertEquals(4, w.pop());
    for (int i = 0; i < 4; i++) assertEquals(i, w.pop());
    assertTrue(w.empty());
  }

  @Test
  void queueWrapsAndStampOverflowClearsSafely() throws Exception {
    SearchWorkspace w = new SearchWorkspace(3);
    w.begin();
    for (int round = 0; round < 100; round++) {
      w.enqueue(1);
      w.enqueue(2);
      assertEquals(1, w.dequeue());
      assertEquals(2, w.dequeue());
    }
    w.discover(0);
    w.settle(0);
    assertTrue(w.closed(0));
    var field = SearchWorkspace.class.getDeclaredField("stamp");
    field.setAccessible(true);
    field.setInt(w, Integer.MAX_VALUE);
    w.begin();
    assertFalse(w.seen(0));
    w.discover(0);
    assertTrue(w.seen(0));
  }

  @Test
  void allTravelModesKeepTheirRoadClassRules() {
    assertEquals(RoadRules.WALK, RoadRules.mode("walk"));
    assertEquals(RoadRules.BIKE, RoadRules.mode("bike"));
    assertEquals(RoadRules.CAR, RoadRules.mode("car"));
    assertEquals(
        RoadRules.CAR | RoadRules.TRANSIT, RoadRules.modeMask(RoadRules.classId("motorway")));
    assertEquals(RoadRules.WALK, RoadRules.modeMask(RoadRules.classId("steps")));
    assertEquals(
        RoadRules.BIKE, RoadRules.modeMask(RoadRules.classId("cycleway")));
    assertEquals(RoadRules.CAR | RoadRules.BIKE | RoadRules.TRANSIT, RoadRules.modeMask(RoadRules.classId("residential")));
    assertEquals(
        RoadRules.CAR | RoadRules.BIKE,
        RoadRules.modeMask(RoadRules.classId("track")));
    assertFalse(RoadRules.ignoresOneway(RoadRules.classId("living_street")));
  }

  @Test
  void filtersKeepLinksRawSpeedMissingAccessAndSurfaceInference() {
    CompactGraphBuilder b = new CompactGraphBuilder();
    var attr = GraphFixtures.attributes(b, "primary_link", null, null, 60, 3);
    int u = b.node(1, 1), v = b.node(1.001, 1.001);
    b.segment(u, v, 100, 3, attr);
    CompactRoadGraph g = b.build();
    assertTrue(new RouteFilter("car", "primary", "asphalt", true, true, "yes", "50").accepts(g, 0));
    assertFalse(new RouteFilter("walk", "footway", null, null, null, null, null).accepts(g, 0));
    assertFalse(new RouteFilter(null, null, null, null, null, null, "80").accepts(g, 0));
    assertFalse(new RouteFilter(null, null, "unpaved", null, null, null, null).accepts(g, 0));
    assertEquals(48.28032, RoadRules.parseSpeedKmh("30 mph"), .0001);
    assertTrue(Float.isNaN(RoadRules.parseSpeedKmh("bad")));
  }

  @Test
  void spatialGridSearchExpandsOutsideInitialCellAndBounds() {
    CompactRoadGraph g = GraphFixtures.diamond();
    SpatialGridIndex index = new SpatialGridIndex(g);
    assertEquals(
        47.9, index.nearest(47.8999, 106.8999, GraphFixtures.all(), true).latE6() * 1e-6, 1e-8);
    assertNotNull(index.nearest(45, 104, GraphFixtures.all(), false));
    assertEquals(4, new SearchWorkspace(4).parentEdge.length);
  }
}
