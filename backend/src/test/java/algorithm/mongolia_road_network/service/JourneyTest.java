package algorithm.mongolia_road_network.service;

import static org.junit.jupiter.api.Assertions.*;
import algorithm.mongolia_road_network.graph.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class JourneyTest {
  private GraphService service(CompactRoadGraph g) {
    return new GraphService(new SpatialGridIndex(g), new RoutingEngine(g, new SearchWorkspacePool(g.nodeCount()+2, 1)));
  }
  private RouteResult journey(GraphService s, String mode, String algo, double a, double b, double c, double d) {
    RouteFilter filter = new RouteFilter(mode, null, null, null, null, null, null);
    Snap start=s.snap(a,b,filter,true), end=s.snap(c,d,filter,false);
    assertNotNull(start); assertNotNull(end);
    return s.journey(s.prepare(start,end,filter,a,b,c,d),algo);
  }

  @Test
  void everyVehicleModeEndsWithARealPedestrianLeg() {
    CompactGraphBuilder b=new CompactGraphBuilder();
    int a=b.node(47.9,106.9), z=b.node(47.9,106.91), bend=b.node(47.901,106.91), t=b.node(47.902,106.911);
    b.segment(a,z,1000,1,GraphFixtures.attributes(b,"primary",null,null,40,0));
    var foot=GraphFixtures.attributes(b,"footway",null,null,Float.NaN,0);
    b.segment(z,bend,120,1,foot); b.segment(bend,t,100,1,foot);
    GraphService s=service(b.build());
    for(String mode:List.of("car","bike","transit")) for(String algo:List.of("astar","dijkstra","bfs")) {
      RouteResult r=journey(s,mode,algo,47.9,106.9,47.902,106.911);
      assertNotNull(r,mode+algo); assertEquals(1220,r.distance(),.1);
      assertEquals(List.of(RoutingEngine.modeName(RoadRules.mode(mode)),"walking"),r.segments().stream().map(RouteSegment::mode).toList());
      assertEquals(0,r.endGap(),.1);
      assertTrue(r.segments().stream().allMatch(RouteSegment::mapped));
      assertEquals(47.901,r.segments().get(1).path().get(1).getLat(),.000001);
      assertTrue(r.duration()>220/1.39);
    }
  }

  @Test
  void walkingAccessCanPrecedeTheVehicleAndRespectsItsOneway() {
    CompactGraphBuilder b=new CompactGraphBuilder();
    int s=b.node(47.899,106.9), a=b.node(47.9,106.9), t=b.node(47.9,106.91);
    b.segment(s,a,120,1,GraphFixtures.attributes(b,"footway",null,null,Float.NaN,0));
    b.segment(a,t,1000,1,GraphFixtures.attributes(b,"primary",null,null,40,0));
    RouteResult r=journey(service(b.build()),"car","astar",47.899,106.9,47.9,106.91);
    assertNotNull(r); assertEquals(1120,r.distance(),.1);
    assertEquals(List.of("walking","driving"),r.segments().stream().map(RouteSegment::mode).toList());
  }

  @Test
  void disconnectedFootpathsDoNotCreateAFictitiousConnector() {
    CompactGraphBuilder b=new CompactGraphBuilder();
    int a=b.node(47.9,106.9), z=b.node(47.9,106.91), f=b.node(47.901,106.91), t=b.node(47.902,106.91);
    b.segment(a,z,1000,3,GraphFixtures.attributes(b,"primary",null,null,40,0));
    b.segment(f,t,100,3,GraphFixtures.attributes(b,"footway",null,null,Float.NaN,0));
    RouteResult r=journey(service(b.build()),"car","dijkstra",47.9,106.9,47.902,106.91);
    assertNotNull(r); assertEquals(1000,r.distance(),.1); assertTrue(r.endGap()>200);
    assertEquals(47.9,r.path().get(r.path().size()-1).getLat(),.000001);
    assertEquals(List.of("driving"),r.segments().stream().map(RouteSegment::mode).toList());
  }

  @Test
  void snapNeverFallsBackToAnIneligibleRoadAndDirectionMatters() {
    CompactGraphBuilder b=new CompactGraphBuilder();
    int a=b.node(47.9,106.9), z=b.node(47.9,106.91);
    b.segment(a,z,1000,1,GraphFixtures.attributes(b,"primary",null,null,40,0));
    CompactRoadGraph g=b.build(); GraphService s=service(g);
    assertNull(s.snap(47.9,106.9,new RouteFilter("walk",null,null,null,null,null,null),true));
    RouteFilter car=new RouteFilter("car",null,null,null,null,null,null);
    SpatialGridIndex index=new SpatialGridIndex(g);
    assertNotEquals(index.nearest(47.9,106.9,car,true).node(),index.nearest(47.9,106.9,car,false).node());
  }

  @Test
  void aCloserTransferOnAnUnreachableRoadIsSkipped() {
    CompactGraphBuilder b=new CompactGraphBuilder();
    int s=b.node(47.9,106.9), a=b.node(47.9,106.91), bend=b.node(47.9005,106.911);
    int t=b.node(47.9015,106.91), bad=b.node(47.902,106.91), remote=b.node(47.903,106.91);
    var road=GraphFixtures.attributes(b,"primary",null,null,40,0);
    var foot=GraphFixtures.attributes(b,"footway",null,null,Float.NaN,0);
    b.segment(s,a,1000,1,road); b.segment(remote,bad,100,1,road);
    b.segment(a,bend,100,3,foot); b.segment(bend,t,100,3,foot);
    b.segment(t,bad,50,3,GraphFixtures.attributes(b,"pedestrian",null,null,Float.NaN,0));
    RouteResult r=journey(service(b.build()),"car","dijkstra",47.9,106.9,47.9015,106.91);
    assertNotNull(r); assertEquals(1200,r.distance(),.1); assertEquals(0,r.endGap(),.1);
    assertEquals(List.of("driving","walking"),r.segments().stream().map(RouteSegment::mode).toList());
  }

  @Test
  void conservativeModeRulesAndLivingStreetDirectionAreExplicit() {
    assertEquals(0,RoadRules.modeMask(RoadRules.classId("unknown")));
    for(String cls:List.of("motorway","motorway_link","trunk","trunk_link"))
      assertEquals(0,RoadRules.modeMask(RoadRules.classId(cls))&RoadRules.BIKE,cls);
    int street=RoadRules.classId("living_street");
    assertEquals(1,RoadRules.directions(street,"F"));
    assertEquals(2,RoadRules.directions(street,"T"));
    assertEquals(3,RoadRules.directions(street,"B"));
    assertEquals(2,RoadRules.directions(RoadRules.classId("cycleway"),"-1"));
  }
}
