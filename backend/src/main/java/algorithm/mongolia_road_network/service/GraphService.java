package algorithm.mongolia_road_network.service;

import algorithm.mongolia_road_network.graph.*;
import org.springframework.stereotype.Service;

/** HTTP-facing facade; runtime graph data is exclusively primitive CSR storage. */
@Service
public class GraphService {
  private final SpatialGridIndex index;
  private final RoutingEngine engine;

  public GraphService(SpatialGridIndex index, RoutingEngine engine) {
    this.index = index;
    this.engine = engine;
  }

  public Snap snap(double lat, double lon, RouteFilter filter, boolean source) {
    return index.nearest(lat, lon, filter, source);
  }

  public RouteResult route(
      Snap start,
      Snap end,
      String algorithm,
      RouteFilter filter,
      double startLat,
      double startLon,
      double endLat,
      double endLon) {
    return engine.route(start, end, algorithm, filter, startLat, startLon, endLat, endLon);
  }
}
