package algorithm.mongolia_road_network.graph;

import java.util.*;

/** Offline-only object dictionaries and primitive segment storage; never a runtime Spring bean. */
public final class CompactGraphBuilder {
  public record Attributes(
      byte fclass,
      byte flags,
      float rawSpeed,
      byte speed,
      byte mode,
      short surface,
      short access) {}

  private final Map<Long, Integer> nodeIds = new HashMap<>();
  private final Map<Attributes, Integer> attributeIds = new HashMap<>();
  private final List<Attributes> attributes = new ArrayList<>();
  private final List<String> surfaces = new ArrayList<>(Collections.singletonList(null));
  private final List<String> accesses = new ArrayList<>(Collections.singletonList(null));
  private final IntVector lat = new IntVector(),
      lon = new IntVector(),
      from = new IntVector(),
      to = new IntVector();
  private final IntVector attr = new IntVector(),
      direction = new IntVector(),
      distances = new IntVector();
  private int originalEdges;

  public short surface(String value) {
    return dictionary(surfaces, value);
  }

  public short access(String value) {
    return dictionary(accesses, value);
  }

  private short dictionary(List<String> dict, String value) {
    int id = dict.indexOf(value);
    if (id < 0) {
      id = dict.size();
      if (id >= 65536) throw new IllegalArgumentException("Too many filter values");
      dict.add(value);
    }
    return (short) id;
  }

  public int node(double latitude, double longitude) {
    int y = (int) Math.round(latitude * 10_000_000), x = (int) Math.round(longitude * 10_000_000);
    long key = ((long) y << 32) | (x & 0xffffffffL);
    Integer known = nodeIds.get(key);
    if (known != null) return known;
    int id = lat.size();
    nodeIds.put(key, id);
    lat.add((int) Math.round(latitude * 1_000_000));
    lon.add((int) Math.round(longitude * 1_000_000));
    return id;
  }

  /** directions: 1=from-to, 2=to-from, 3=both. */
  public void segment(int u, int v, double meters, int directions, Attributes metadata) {
    if (directions < 1 || directions > 3 || !Double.isFinite(meters) || meters < 0)
      throw new IllegalArgumentException("Invalid segment");
    int a =
        attributeIds.computeIfAbsent(
            metadata,
            k -> {
              attributes.add(k);
              return attributes.size() - 1;
            });
    from.add(u);
    to.add(v);
    distances.add(Float.floatToIntBits((float) meters));
    direction.add(directions);
    attr.add(a);
    originalEdges += Integer.bitCount(directions);
  }

  private record Chain(
      int start,
      int end,
      int[] points,
      int attr,
      boolean forward,
      boolean backward,
      float distance) {}

  public CompactRoadGraph build() {
    int n = lat.size(), m = from.size();
    int[] degree = new int[n];
    for (int s = 0; s < m; s++) {
      degree[from.get(s)]++;
      degree[to.get(s)]++;
    }
    int[] head = new int[n + 1];
    for (int u = 0; u < n; u++) head[u + 1] = head[u] + degree[u];
    int[] incident = new int[2 * m], cursor = head.clone();
    for (int s = 0; s < m; s++) {
      incident[cursor[from.get(s)]++] = s;
      incident[cursor[to.get(s)]++] = s;
    }
    boolean[] keep = new boolean[n];
    for (int u = 0; u < n; u++) {
      if (degree[u] != 2) {
        keep[u] = true;
        continue;
      }
      int a = incident[head[u]], b = incident[head[u] + 1];
      keep[u] =
          a == b
              || attr.get(a) != attr.get(b)
              || exits(a, u) != enters(b, u)
              || enters(a, u) != exits(b, u);
    }
    boolean[] used = new boolean[m];
    List<Chain> chains = new ArrayList<>();
    for (int u = 0; u < n; u++)
      if (keep[u])
        for (int i = head[u]; i < head[u + 1]; i++)
          if (!used[incident[i]]) chains.add(chain(u, incident[i], keep, used, head, incident));
    // Each remaining component is a pure cycle. Keep one real vertex as its anchor.
    for (int s = 0; s < m; s++)
      if (!used[s]) {
        int u = from.get(s);
        keep[u] = true;
        chains.add(chain(u, s, keep, used, head, incident));
      }
    int[] junction = new int[n];
    Arrays.fill(junction, -1);
    int junctions = 0;
    for (int u = 0; u < n; u++) if (keep[u]) junction[u] = junctions++;
    int edges = 0, points = 0;
    int[] outCount = new int[junctions];
    for (Chain c : chains) {
      int dirs = (c.forward ? 1 : 0) + (c.backward ? 1 : 0);
      edges += dirs;
      points += (c.points.length - 2) * dirs;
      if (c.forward) outCount[junction[c.start]]++;
      if (c.backward) outCount[junction[c.end]]++;
    }
    int[] y = new int[junctions], x = new int[junctions], h = new int[junctions + 1];
    double maxLat = 0;
    for (int u = 0; u < n; u++)
      if (junction[u] >= 0) {
        int j = junction[u];
        y[j] = lat.get(u);
        x[j] = lon.get(u);
        maxLat = Math.max(maxLat, Math.abs(y[j] * 1e-6));
      }
    for (int u = 0; u < junctions; u++) h[u + 1] = h[u] + outCount[u];
    int[] dest = new int[edges], geom = new int[edges + 1], reverse = new int[edges];
    Arrays.fill(reverse, -1);
    float[] dist = new float[edges], raw = new float[edges];
    byte[] speed = new byte[edges],
        modes = new byte[edges],
        cls = new byte[edges],
        flags = new byte[edges];
    short[] surf = new short[edges], acc = new short[edges];
    Chain[] edgeChain = new Chain[edges];
    boolean[] backward = new boolean[edges];
    cursor = h.clone();
    for (Chain c : chains) {
      int a = -1, b = -1;
      if (c.forward) {
        a = cursor[junction[c.start]]++;
        dest[a] = junction[c.end];
        edgeChain[a] = c;
      }
      if (c.backward) {
        b = cursor[junction[c.end]]++;
        dest[b] = junction[c.start];
        edgeChain[b] = c;
        backward[b] = true;
      }
      if (a >= 0 && b >= 0) {
        reverse[a] = b;
        reverse[b] = a;
      }
    }
    int[] gy = new int[points], gx = new int[points];
    int point = 0;
    double cos = Math.cos(Math.toRadians(Math.min(90, maxLat))), scale = 1;
    for (int u = 0; u < junctions; u++)
      for (int e = h[u]; e < h[u + 1]; e++) {
        Chain c = edgeChain[e];
        Attributes a = attributes.get(c.attr);
        dist[e] = c.distance;
        raw[e] = a.rawSpeed;
        speed[e] = a.speed;
        modes[e] = a.mode;
        cls[e] = a.fclass;
        flags[e] = a.flags;
        surf[e] = a.surface;
        acc[e] = a.access;
        geom[e] = point;
        for (int i = 1; i < c.points.length - 1; i++) {
          int rawNode = c.points[backward[e] ? c.points.length - 1 - i : i];
          gy[point] = lat.get(rawNode);
          gx[point++] = lon.get(rawNode);
        }
        double dy = (y[u] - (double) y[dest[e]]) * CompactRoadGraph.METERS_E6,
            dx = (x[u] - (double) x[dest[e]]) * CompactRoadGraph.METERS_E6 * cos;
        double metric = Math.sqrt(dx * dx + dy * dy);
        if (metric > 0) scale = Math.min(scale, dist[e] / metric);
      }
    geom[edges] = point;
    CompactRoadGraph graph =
        new CompactRoadGraph(
            y,
            x,
            h,
            dest,
            dist,
            speed,
            modes,
            geom,
            gy,
            gx,
            cls,
            flags,
            raw,
            surf,
            acc,
            reverse,
            surfaces.toArray(String[]::new),
            accesses.toArray(String[]::new),
            n,
            originalEdges,
            cos,
            Math.max(0, scale * 0.999999));
    System.out.printf(
        Locale.ROOT,
        "Raw graph: %,d nodes / %,d directed edges; compact: %,d nodes / %,d directed edges;"
            + " geometry: %,d points; primitive graph: %.2f MiB%n",
        n,
        originalEdges,
        junctions,
        edges,
        points,
        graph.storageBytes() / 1048576.0);
    return graph;
  }

  private Chain chain(
      int start, int first, boolean[] keep, boolean[] used, int[] h, int[] incident) {
    IntVector points = new IntVector();
    points.add(start);
    int node = start, seg = first;
    double meters = 0;
    boolean forward = exits(seg, start), backward = enters(seg, start);
    int metadata = attr.get(seg);
    do {
      if (used[seg]) throw new IllegalStateException("Invalid contraction cycle");
      used[seg] = true;
      meters += Float.intBitsToFloat(distances.get(seg));
      node = from.get(seg) == node ? to.get(seg) : from.get(seg);
      points.add(node);
      if (keep[node]) break;
      int a = incident[h[node]], b = incident[h[node] + 1];
      seg = a == seg ? b : a;
    } while (true);
    return new Chain(start, node, points.array(), metadata, forward, backward, (float) meters);
  }

  private boolean exits(int s, int u) {
    return (direction.get(s) & (from.get(s) == u ? 1 : 2)) != 0;
  }

  private boolean enters(int s, int u) {
    return (direction.get(s) & (from.get(s) == u ? 2 : 1)) != 0;
  }
}
