package algorithm.mongolia_road_network.graph;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;
import org.junit.jupiter.api.Test;

class PedestrianRoutingTest {
  @Test
  void legacyWalkingBitsCannotMakeRoadsWalkable() {
    CompactGraphBuilder b = new CompactGraphBuilder();
    int s=b.node(47.9,106.9), t=b.node(47.901,106.901);
    int cls=RoadRules.classId("residential");
    b.segment(s,t,100,3,new CompactGraphBuilder.Attributes((byte)cls,(byte)0,40,
        (byte)40,(byte)RoadRules.ALL,b.surface(null),b.access(null)));
    CompactRoadGraph g=b.build();
    assertFalse(new RouteFilter("walk",null,null,null,null,null,null).accepts(g,0));
    assertTrue(new RouteFilter("car",null,null,null,null,null,null).accepts(g,0));
    assertTrue(new RouteFilter("bike",null,null,null,null,null,null).accepts(g,0));
  }
  @Test
  void walkingAllowsOnlyExplicitPedestrianClasses() {
    Set<String> allowed = Set.of("pedestrian", "footway", "path", "steps");
    for (int id = 0; id < RoadRules.CLASSES.length; id++)
      assertEquals(allowed.contains(RoadRules.CLASSES[id]), (RoadRules.modeMask(id) & RoadRules.WALK) != 0,
          RoadRules.CLASSES[id]);
  }

  @Test
  void disconnectedSidewalksDoNotFallBackToACarRoad() {
    CompactGraphBuilder b = new CompactGraphBuilder();
    int s = b.node(47.9, 106.9), a = b.node(47.9, 106.901);
    int c = b.node(47.9, 106.902), t = b.node(47.9, 106.903);
    var footway = GraphFixtures.attributes(b, "footway", null, null, Float.NaN, 0);
    b.segment(s, a, 100, 3, footway);
    b.segment(a, c, 100, 3, GraphFixtures.attributes(b, "primary", null, null, 40, 0));
    b.segment(c, t, 100, 3, footway);
    CompactRoadGraph g = b.build();
    RouteFilter walk = new RouteFilter("walking", null, null, null, null, null, null);
    for (String algorithm : new String[] {"astar", "dijkstra", "bfs"})
      assertNull(GraphFixtures.route(g, algorithm, walk, 47.9, 106.9, 47.9, 106.903), algorithm);
    assertNotNull(GraphFixtures.route(g, "dijkstra", GraphFixtures.all(), 47.9, 106.9, 47.9, 106.903));
  }

  @Test
  void everyAlgorithmUsesFootwayInsteadOfShorterRoad() {
    CompactGraphBuilder b = new CompactGraphBuilder();
    int s = b.node(47.9,106.9), t = b.node(47.9,106.902), via = b.node(47.901,106.901);
    b.segment(s,t,100,3,GraphFixtures.attributes(b,"residential",null,null,40,0));
    b.segment(s,via,150,3,GraphFixtures.attributes(b,"footway",null,null,Float.NaN,0));
    b.segment(via,t,150,3,GraphFixtures.attributes(b,"footway",null,null,Float.NaN,0));
    CompactRoadGraph g = b.build();
    RouteFilter walk = new RouteFilter("walking",null,null,null,null,null,null);
    for (String algorithm : new String[]{"astar","dijkstra","bfs"}) {
      RouteResult result = GraphFixtures.route(g,algorithm,walk,47.9,106.9,47.9,106.902);
      assertNotNull(result,algorithm);
      assertEquals(300,result.distance(),.1,algorithm);
    }
    assertEquals(100,GraphFixtures.route(g,"dijkstra",GraphFixtures.all(),47.9,106.9,47.9,106.902).distance(),.1);
  }
}
