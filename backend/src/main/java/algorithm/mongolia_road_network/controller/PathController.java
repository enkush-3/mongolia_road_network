package algorithm.mongolia_road_network.controller;

import algorithm.mongolia_road_network.graph.*;
import algorithm.mongolia_road_network.service.GraphService;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class PathController {
  private final GraphService graphService;

  public PathController(GraphService graphService) {
    this.graphService = graphService;
  }

  @GetMapping("/path")
  public ResponseEntity<?> getPath(
      @RequestParam double start_lat,
      @RequestParam double start_lon,
      @RequestParam double end_lat,
      @RequestParam double end_lon,
      @RequestParam(defaultValue = "dijkstra") String algo,
      @RequestParam(required = false) String mode,
      @RequestParam(required = false) String fclass,
      @RequestParam(required = false) String surface,
      @RequestParam(required = false) Boolean bridge,
      @RequestParam(required = false) Boolean tunnel,
      @RequestParam(required = false) String access,
      @RequestParam(required = false) String maxspeed,
      @RequestParam(required = false) String min_speed,
      @RequestParam(required = false) Boolean oneway) {
    if (!coordinate(start_lat, start_lon) || !coordinate(end_lat, end_lon))
      return ResponseEntity.badRequest().body(Map.of("error", "Invalid coordinates"));
    RouteFilter filter;
    try {
      filter = new RouteFilter(mode, fclass, surface, bridge, tunnel, access,
          min_speed == null || min_speed.isBlank() ? maxspeed : min_speed);
    } catch (IllegalArgumentException error) {
      return ResponseEntity.badRequest().body(Map.of("error", error.getMessage()));
    }
    Snap start = graphService.snap(start_lat, start_lon, filter, true),
        end = graphService.snap(end_lat, end_lon, filter, false);
    if (start == null || end == null)
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(Map.of("error", "Nearest node not found or map not initialized properly."));
    String[] requested =
        algo.equalsIgnoreCase("all") ? new String[] {"dijkstra", "astar", "bfs"} : algo.split(",");
    Map<String, Object> response = new LinkedHashMap<>(), primary = null;
    var plan = graphService.prepare(start, end, filter, start_lat, start_lon, end_lat, end_lon);
    // Bounded workspace borrowing also bounds Compare All: no CPU-count-sized thread pool.
    for (String raw : requested) {
      String key = raw.trim();
      if (key.isEmpty()) continue;
      RouteResult result;
      try {
        result =
            graphService.journey(plan, key);
      } catch (IllegalArgumentException e) {
        if (requested.length == 1)
          return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        continue;
      }
      if (result == null) continue;
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("path", result.path());
      row.put("total_distance", result.distance());
      row.put("distance", result.distance());
      row.put("execution_time_ms", result.computeMs());
      row.put("total_time", result.duration());
      row.put("time", result.duration());
      row.put("node_count", result.visitedNodes());
      row.put("segments", result.segments());
      row.put("start_gap_m", result.startGap());
      row.put("end_gap_m", result.endGap());
      response.put(key.toLowerCase(Locale.ROOT), row);
      if (primary == null) primary = row;
    }
    if (primary == null)
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Path not found"));
    for (String key :
        new String[] {
          "path", "total_distance", "distance", "execution_time_ms", "total_time", "time"
        }) response.put(key, primary.get(key));
    return ResponseEntity.ok(response);
  }

  private static boolean coordinate(double lat, double lon) {
    return Double.isFinite(lat)
        && Double.isFinite(lon)
        && lat >= -90
        && lat <= 90
        && lon >= -180
        && lon <= 180;
  }
}
