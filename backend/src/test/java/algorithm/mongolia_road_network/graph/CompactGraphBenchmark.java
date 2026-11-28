package algorithm.mongolia_road_network.graph;

import java.nio.file.Path;
import java.util.*;

/**
 * Reproducible standalone microbenchmark: java -Xmx256m -cp target/classes:target/test-classes
 * ...CompactGraphBenchmark.
 */
public final class CompactGraphBenchmark {
  public static void main(String[] args) throws Exception {
    long boot = System.nanoTime();
    CompactRoadGraph g =
        GraphIO.read(Path.of(args.length > 0 ? args[0] : "data/road_graph.bin.gz"));
    SpatialGridIndex grid = new SpatialGridIndex(g);
    SearchWorkspacePool pool = new SearchWorkspacePool(g.nodeCount() + 2, 2);
    RoutingEngine engine = new RoutingEngine(g, pool);
    double loadMs = (System.nanoTime() - boot) / 1e6;
    RouteFilter filter = GraphFixtures.all();
    Random random = new Random(20261127);
    double[] lat = new double[1000], lon = new double[1000];
    for (int i = 0; i < lat.length; i++) {
      int node = random.nextInt(g.nodeCount());
      lat[i] = g.nodeLat(node) * 1e-6 + (random.nextDouble() - .5) * .0006;
      lon[i] = g.nodeLon(node) * 1e-6 + (random.nextDouble() - .5) * .0006;
    }
    for (int i = 0; i < 5000; i++) grid.nearest(lat[i % 1000], lon[i % 1000], filter, true);
    long[] snaps = new long[10000];
    long checksum = 0;
    for (int i = 0; i < snaps.length; i++) {
      long t = System.nanoTime();
      Snap s = grid.nearest(lat[i % 1000], lon[i % 1000], filter, true);
      snaps[i] = System.nanoTime() - t;
      checksum += s.latE6();
    }
    Arrays.sort(snaps);
    System.out.printf(
        Locale.ROOT,
        "{\"nodes\":%d,\"edges\":%d,\"geometry_points\":%d,\"graph_bytes\":%d,\"grid_bytes\":%d,\"workspace_bytes\":%d,\"load_ms\":%.3f,\"snap_p50_ms\":%.6f,\"snap_p95_ms\":%.6f,\"snap_p99_ms\":%.6f,\"checksum\":%d,\"route\":{",
        g.nodeCount(),
        g.edgeCount(),
        g.geometryPointCount(),
        g.storageBytes(),
        grid.storageBytes(),
        pool.storageBytes(),
        loadMs,
        snaps[5000] / 1e6,
        snaps[9500] / 1e6,
        snaps[9900] / 1e6,
        checksum);
    Snap s = grid.nearest(47.921, 106.918, filter, true),
        t = grid.nearest(47.925, 106.930, filter, false);
    String[] algorithms = {"astar", "dijkstra", "bfs"};
    for (int a = 0; a < algorithms.length; a++) {
      String name = algorithms[a];
      for (int i = 0; i < 100; i++)
        engine.route(s, t, name, filter, 47.921, 106.918, 47.925, 106.930);
      double[] times = new double[100];
      RouteResult result = null;
      for (int i = 0; i < times.length; i++) {
        result = engine.route(s, t, name, filter, 47.921, 106.918, 47.925, 106.930);
        times[i] = result.computeMs();
      }
      Arrays.sort(times);
      System.out.printf(
          Locale.ROOT,
          "%s\"%s\":{\"compute_p50_ms\":%.3f,\"compute_p95_ms\":%.3f,\"distance_m\":%.1f,\"visited_nodes\":%d}",
          a == 0 ? "" : ",",
          name,
          times[50],
          times[95],
          result.distance(),
          result.visitedNodes());
    }
    System.out.println("}}");
  }
}
