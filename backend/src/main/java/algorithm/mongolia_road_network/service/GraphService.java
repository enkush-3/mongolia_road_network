package algorithm.mongolia_road_network.service;

import algorithm.mongolia_road_network.graph.*;
import algorithm.mongolia_road_network.model.PathResponse;
import java.util.*;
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

  public record Prepared(Snap start, Snap end, Snap board, Snap alight, Snap walkStart, Snap walkEnd,
      RouteFilter filter, double startLat, double startLon, double endLat, double endLon) {}

  public Prepared prepare(Snap start, Snap end, RouteFilter filter,
      double startLat, double startLon, double endLat, double endLon) {
    Snap walkStart = null, walkEnd = null, board = null, alight = null;
    if (filter.mode != RoadRules.ALL && filter.mode != RoadRules.WALK) {
      RouteFilter walk = new RouteFilter("walking", null, null, null, null, null, null);
      walkStart = index.nearest(startLat, startLon, walk, true);
      walkEnd = index.nearest(endLat, endLon, walk, false);
      if (walkStart != null && gap(startLat, startLon, walkStart) + .01 < gap(startLat, startLon, start))
        board = engine.nearestTransfer(walkStart, filter, true, engine.reachable(end, filter, false));
      if (walkEnd != null && gap(endLat, endLon, walkEnd) + .01 < gap(endLat, endLon, end))
        alight = engine.nearestTransfer(walkEnd, filter, false, engine.reachable(board == null ? start : board, filter, true));
    }
    return new Prepared(start, end, board, alight, walkStart, walkEnd, filter, startLat, startLon, endLat, endLon);
  }

  public RouteResult journey(Prepared p, String algorithm) {
    if (p.filter.mode == RoadRules.ALL)
      return route(p.start, p.end, algorithm, p.filter, p.startLat, p.startLon, p.endLat, p.endLon);
    RouteFilter walk = new RouteFilter("walking", null, null, null, null, null, null);
    // Prefer both walking access legs. If the vehicle cannot connect those transfer nodes,
    // keep the reachable vehicle endpoint instead of inventing an off-network shortcut.
    for (int attempt : new int[] {3, 2, 1, 0}) {
      boolean prefix = (attempt & 1) != 0 && p.board != null;
      boolean suffix = (attempt & 2) != 0 && p.alight != null;
      if (attempt != 0 && !prefix && !suffix) continue;
      Snap s = prefix ? p.board : p.start, t = suffix ? p.alight : p.end;
      RouteResult main = onNetwork(s, t, algorithm, p.filter);
      if (main == null) continue;
      List<RouteResult> legs = new ArrayList<>();
      if (prefix) {
        RouteResult access = onNetwork(p.walkStart, p.board, algorithm, walk);
        if (access == null) continue;
        legs.add(access);
      }
      legs.add(main);
      if (suffix) {
        RouteResult access = onNetwork(p.alight, p.walkEnd, algorithm, walk);
        if (access == null) continue;
        legs.add(access);
      }
      List<PathResponse> path = new ArrayList<>();
      List<RouteSegment> segments = new ArrayList<>();
      double distance = 0, duration = 0, compute = 0;
      int visited = 0;
      for (RouteResult leg : legs) {
        for (PathResponse point : leg.path()) {
          PathResponse last = path.isEmpty() ? null : path.get(path.size() - 1);
          if (last == null || last.getLat() != point.getLat() || last.getLng() != point.getLng()) path.add(point);
        }
        segments.addAll(leg.segments());
        distance += leg.distance(); duration += leg.duration(); compute += leg.computeMs(); visited += leg.visitedNodes();
      }
      PathResponse first = path.get(0), last = path.get(path.size() - 1);
      return new RouteResult(path, rounded(distance), rounded(duration), Math.round(compute * 100) / 100.0, visited,
          segments, rounded(RoadRules.distance(p.startLat, p.startLon, first.getLat(), first.getLng())),
          rounded(RoadRules.distance(p.endLat, p.endLon, last.getLat(), last.getLng())));
    }
    return null;
  }

  private RouteResult onNetwork(Snap a, Snap b, String algorithm, RouteFilter filter) {
    return engine.route(a, b, algorithm, filter, a.latE6() * 1e-6, a.lonE6() * 1e-6,
        b.latE6() * 1e-6, b.lonE6() * 1e-6);
  }

  private static double gap(double lat, double lon, Snap snap) {
    return RoadRules.distance(lat, lon, snap.latE6() * 1e-6, snap.lonE6() * 1e-6);
  }

  private static double rounded(double value) { return Math.round(value * 10) / 10.0; }
}
