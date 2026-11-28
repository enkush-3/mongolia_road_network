package algorithm.mongolia_road_network.graph;

/** node >= 0 is a junction; otherwise edge/point locate an intermediate curve vertex. */
public record Snap(int node, int edge, int point, int latE6, int lonE6, double offsetMeters) {
  static Snap node(CompactRoadGraph g, int node) {
    return new Snap(node, -1, -1, g.nodeLat(node), g.nodeLon(node), 0);
  }

  static Snap geometry(CompactRoadGraph g, int point) {
    int e = g.geometryOwner(point),
        u = g.edgeFrom(e),
        prevLat = g.nodeLat(u),
        prevLon = g.nodeLon(u);
    double prefix = 0, total = 0;
    for (int i = g.geometryStart(e); i < g.geometryEnd(e); i++) {
      total += RoadRules.distanceE6(prevLat, prevLon, g.geometryLat(i), g.geometryLon(i));
      if (i == point) prefix = total;
      prevLat = g.geometryLat(i);
      prevLon = g.geometryLon(i);
    }
    int v = g.edgeTo(e);
    total += RoadRules.distanceE6(prevLat, prevLon, g.nodeLat(v), g.nodeLon(v));
    double offset = total > 0 ? prefix / total * g.edgeDistance(e) : 0;
    return new Snap(-1, e, point, g.geometryLat(point), g.geometryLon(point), offset);
  }
}
