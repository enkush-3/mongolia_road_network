package algorithm.mongolia_road_network.graph;

/** Dense cell heads and one int per indexed vertex. Reverse duplicate curves are indexed once. */
public final class SpatialGridIndex {
  private final CompactRoadGraph graph;
  private final int cellE6, minX, minY, width, height;
  private final int[] head, refs;
  private final byte[] pointModes, cellModes;

  public SpatialGridIndex(CompactRoadGraph g) {
    graph = g;
    if (g.nodeCount() == 0) {
      cellE6 = 10000;
      minX = minY = width = height = 0;
      head = new int[] {0};
      refs = new int[0];
      pointModes = cellModes = new byte[0];
      return;
    }
    int left = Integer.MAX_VALUE,
        right = Integer.MIN_VALUE,
        bottom = Integer.MAX_VALUE,
        top = Integer.MIN_VALUE;
    for (int u = 0; u < g.nodeCount(); u++) {
      left = Math.min(left, g.nodeLon(u));
      right = Math.max(right, g.nodeLon(u));
      bottom = Math.min(bottom, g.nodeLat(u));
      top = Math.max(top, g.nodeLat(u));
    }
    for (int i = 0; i < g.geometryPointCount(); i++) {
      left = Math.min(left, g.geometryLon(i));
      right = Math.max(right, g.geometryLon(i));
      bottom = Math.min(bottom, g.geometryLat(i));
      top = Math.max(top, g.geometryLat(i));
    }
    int size = 10000, w, h, x, y;
    do {
      x = Math.floorDiv(left, size);
      y = Math.floorDiv(bottom, size);
      w = Math.floorDiv(right, size) - x + 1;
      h = Math.floorDiv(top, size) - y + 1;
      if ((long) w * h <= 4_000_000) break;
      size *= 2;
    } while (true);
    cellE6 = size;
    minX = x;
    minY = y;
    width = w;
    height = h;
    head = new int[w * h + 1];
    int count = g.nodeCount();
    for (int u = 0; u < g.nodeCount(); u++) head[cell(g.nodeLat(u), g.nodeLon(u)) + 1]++;
    for (int e = 0; e < g.edgeCount(); e++)
      if (g.reverseEdge(e) < 0 || e < g.reverseEdge(e))
        for (int p = g.geometryStart(e); p < g.geometryEnd(e); p++) {
          head[cell(g.geometryLat(p), g.geometryLon(p)) + 1]++;
          count++;
        }
    for (int i = 1; i < head.length; i++) head[i] += head[i - 1];
    refs = new int[count];
    pointModes = new byte[count];
    cellModes = new byte[w * h];
    int[] cursor = head.clone();
    byte[] nodeModes = new byte[g.nodeCount()];
    for (int u = 0; u < g.nodeCount(); u++)
      for (int e = g.firstEdge(u); e < g.endEdge(u); e++) {
        nodeModes[u] |= (byte) g.edgeMode(e);
        nodeModes[g.edgeTo(e)] |= (byte) g.edgeMode(e);
      }
    for (int u = 0; u < g.nodeCount(); u++) {
      int c = cell(g.nodeLat(u), g.nodeLon(u)), at = cursor[c]++;
      refs[at] = u;
      pointModes[at] = nodeModes[u];
      cellModes[c] |= nodeModes[u];
    }
    for (int e = 0; e < g.edgeCount(); e++)
      if (g.reverseEdge(e) < 0 || e < g.reverseEdge(e))
        for (int p = g.geometryStart(e); p < g.geometryEnd(e); p++) {
          int c = cell(g.geometryLat(p), g.geometryLon(p)), at = cursor[c]++;
          refs[at] = -p - 1;
          pointModes[at] =
              (byte) (g.edgeMode(e) | (g.reverseEdge(e) < 0 ? 0 : g.edgeMode(g.reverseEdge(e))));
          cellModes[c] |= pointModes[at];
        }
  }

  private int cell(int lat, int lon) {
    return (Math.floorDiv(lat, cellE6) - minY) * width + Math.floorDiv(lon, cellE6) - minX;
  }

  public Snap nearest(double latitude, double longitude, RouteFilter filter, boolean source) {
    if (filter != null && filter.unrestricted) filter = null;
    int ref = search(latitude, longitude, filter, source);
    if (ref == Integer.MIN_VALUE && filter != null) ref = search(latitude, longitude, null, source);
    return ref == Integer.MIN_VALUE
        ? null
        : ref >= 0 ? Snap.node(graph, ref) : Snap.geometry(graph, -ref - 1);
  }

  private int search(double latitude, double longitude, RouteFilter filter, boolean source) {
    if (refs.length == 0) return Integer.MIN_VALUE;
    double lat = latitude * 1e6,
        lon = longitude * 1e6,
        cos = Math.max(1e-9, Math.cos(Math.toRadians(latitude)));
    int cx = Math.max(0, Math.min(width - 1, (int) Math.floor(lon / cellE6) - minX));
    int cy = Math.max(0, Math.min(height - 1, (int) Math.floor(lat / cellE6) - minY));
    int max = Math.max(Math.max(cx, width - 1 - cx), Math.max(cy, height - 1 - cy));
    Candidate best = new Candidate();
    for (int r = 0; r <= max; r++) {
      int l = cx - r, rr = cx + r, t = cy - r, b = cy + r;
      if (t >= 0)
        for (int x = Math.max(0, l); x <= Math.min(width - 1, rr); x++)
          scan(t * width + x, lat, lon, cos, filter, source, best);
      if (b != t && b < height)
        for (int x = Math.max(0, l); x <= Math.min(width - 1, rr); x++)
          scan(b * width + x, lat, lon, cos, filter, source, best);
      for (int y = Math.max(0, t + 1); y <= Math.min(height - 1, b - 1); y++) {
        if (l >= 0) scan(y * width + l, lat, lon, cos, filter, source, best);
        if (rr != l && rr < width) scan(y * width + rr, lat, lon, cos, filter, source, best);
      }
      if (best.ref != Integer.MIN_VALUE) {
        double outside = Double.POSITIVE_INFINITY;
        if (l > 0) outside = Math.min(outside, Math.abs(lon - (minX + (double) l) * cellE6) * cos);
        if (rr < width - 1)
          outside = Math.min(outside, Math.abs((minX + rr + 1.0) * cellE6 - lon) * cos);
        if (t > 0) outside = Math.min(outside, Math.abs(lat - (minY + (double) t) * cellE6));
        if (b < height - 1) outside = Math.min(outside, Math.abs((minY + b + 1.0) * cellE6 - lat));
        if (best.squared <= outside * outside) break;
      }
    }
    return best.ref;
  }

  private static final class Candidate {
    int ref = Integer.MIN_VALUE;
    double squared = Double.POSITIVE_INFINITY;
  }

  private void scan(
      int cell,
      double lat,
      double lon,
      double cos,
      RouteFilter filter,
      boolean source,
      Candidate best) {
    if (filter != null && (cellModes[cell] & filter.mode) == 0) return;
    for (int i = head[cell]; i < head[cell + 1]; i++) {
      if (filter != null && (pointModes[i] & filter.mode) == 0) continue;
      int ref = refs[i], y, x;
      if (ref >= 0) {
        y = graph.nodeLat(ref);
        x = graph.nodeLon(ref);
      } else {
        int p = -ref - 1;
        y = graph.geometryLat(p);
        x = graph.geometryLon(p);
      }
      double dy = y - lat, dx = (x - lon) * cos, d = dx * dx + dy * dy;
      if (d >= best.squared) continue;
      if (filter != null) {
        if (ref >= 0) {
          if (!graph.eligibleNode(ref, filter, source)) continue;
        } else {
          int e = graph.geometryOwner(-ref - 1), rev = graph.reverseEdge(e);
          if (!filter.accepts(graph, e) && (rev < 0 || !filter.accepts(graph, rev))) continue;
        }
      }
      best.ref = ref;
      best.squared = d;
    }
  }

  public long storageBytes() {
    return 4L * (head.length + refs.length) + pointModes.length + cellModes.length;
  }

  public int indexedPointCount() {
    return refs.length;
  }
}
