package algorithm.mongolia_road_network.graph;

import java.nio.file.*;
import java.util.*;

public class ModeSnapBenchmark {
  public static void main(String[] args) throws Exception {
    var g = GraphIO.read(Path.of(args[0]));
    var grid = new SpatialGridIndex(g);
    var rng = new Random(20261127);
    double[] y = new double[1000], x = new double[1000];
    for (int i = 0; i < 1000; i++) {
      int n = rng.nextInt(g.nodeCount());
      y[i] = g.nodeLat(n) * 1e-6 + (rng.nextDouble() - .5) * .0006;
      x[i] = g.nodeLon(n) * 1e-6 + (rng.nextDouble() - .5) * .0006;
    }
    System.out.print("{");
    int m = 0;
    for (String mode : new String[] {"all", "walk", "bike", "transit", "car"}) {
      var f = new RouteFilter(mode, null, null, null, null, null, null);
      for (int i = 0; i < 500; i++) grid.nearest(y[i], x[i], f, true);
      long[] a = new long[2000];
      for (int i = 0; i < a.length; i++) {
        long t = System.nanoTime();
        grid.nearest(y[i % 1000], x[i % 1000], f, true);
        a[i] = System.nanoTime() - t;
      }
      Arrays.sort(a);
      System.out.printf(
          Locale.ROOT,
          "%s\"%s\":{\"p50_ms\":%.6f,\"p95_ms\":%.6f,\"p99_ms\":%.6f}",
          m++ == 0 ? "" : ",",
          mode,
          a[1000] / 1e6,
          a[1900] / 1e6,
          a[1980] / 1e6);
    }
    System.out.println("}");
  }
}
