package algorithm.mongolia_road_network.graph;

public final class GraphFixtures {
  private GraphFixtures() {}

  public static RouteFilter all() {
    return new RouteFilter(null, null, null, null, null, null, null);
  }

  public static CompactGraphBuilder.Attributes attributes(
      CompactGraphBuilder b, String cls, String surface, String access, float speed, int flags) {
    int id = RoadRules.classId(cls);
    return new CompactGraphBuilder.Attributes(
        (byte) id,
        (byte) flags,
        speed,
        (byte) RoadRules.inferredSpeed(id, speed),
        (byte) RoadRules.modeMask(id),
        b.surface(surface),
        b.access(access));
  }

  public static CompactRoadGraph diamond() {
    CompactGraphBuilder b = new CompactGraphBuilder();
    var paved = attributes(b, "residential", "asphalt", "yes", 40, 0);
    var gravel = attributes(b, "residential", "gravel", "yes", 40, 0);
    int s = b.node(47.9, 106.9),
        a = b.node(47.901, 106.901),
        c = b.node(47.9, 106.902),
        t = b.node(47.902, 106.902),
        u = b.node(49, 107),
        v = b.node(49.001, 107.001);
    b.segment(s, a, 100, 3, paved);
    b.segment(a, t, 100, 3, gravel);
    b.segment(s, c, 200, 3, paved);
    b.segment(c, t, 200, 3, gravel);
    b.segment(a, c, 100, 3, paved);
    b.segment(u, v, 100, 1, paved);
    b.segment(s, b.node(47.899, 106.899), 1000, 3, paved);
    b.segment(t, b.node(47.903, 106.903), 1000, 3, paved);
    return b.build();
  }

  public static CompactRoadGraph curve(int directions) {
    CompactGraphBuilder b = new CompactGraphBuilder();
    var a = attributes(b, "residential", null, null, Float.NaN, 0);
    int prev = b.node(47.9, 106.9);
    for (int i = 1; i <= 5; i++) {
      int next = b.node(47.9 + i * .001, 106.9 + (i % 2) * .001);
      b.segment(prev, next, 100, directions, a);
      prev = next;
    }
    return b.build();
  }

  public static RouteResult route(
      CompactRoadGraph g, String algorithm, RouteFilter f, double a, double b, double c, double d) {
    SpatialGridIndex index = new SpatialGridIndex(g);
    return new RoutingEngine(g, new SearchWorkspacePool(g.nodeCount() + 2, 2))
        .route(
            index.nearest(a, b, f, true), index.nearest(c, d, f, false), algorithm, f, a, b, c, d);
  }
}
