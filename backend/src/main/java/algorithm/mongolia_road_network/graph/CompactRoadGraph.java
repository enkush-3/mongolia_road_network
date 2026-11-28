package algorithm.mongolia_road_network.graph;

/** Immutable, owned primitive storage. Arrays are never exposed by the public API. */
public final class CompactRoadGraph {
  final int[] lat, lon, head, to, geomStart, geomLat, geomLon, reverse;
  final float[] distance, rawSpeed;
  final byte[] speed, mode, fclass, flags;
  final short[] surface, access;
  final String[] surfaces, accesses;
  final int[] incomingHead, incomingEdge;
  final int originalNodes, originalEdges;
  final double longitudeScale, heuristicScale;
  public static final double METERS_E6 = Math.PI * 6_371_000 / 180_000_000;

  // Package-private ownership transfer: only graph builders and the validated file reader call
  // this.
  CompactRoadGraph(
      int[] lat,
      int[] lon,
      int[] head,
      int[] to,
      float[] distance,
      byte[] speed,
      byte[] mode,
      int[] geomStart,
      int[] geomLat,
      int[] geomLon,
      byte[] fclass,
      byte[] flags,
      float[] rawSpeed,
      short[] surface,
      short[] access,
      int[] reverse,
      String[] surfaces,
      String[] accesses,
      int originalNodes,
      int originalEdges,
      double longitudeScale,
      double heuristicScale) {
    this.lat = lat;
    this.lon = lon;
    this.head = head;
    this.to = to;
    this.distance = distance;
    this.speed = speed;
    this.mode = mode;
    this.geomStart = geomStart;
    this.geomLat = geomLat;
    this.geomLon = geomLon;
    this.fclass = fclass;
    this.flags = flags;
    this.rawSpeed = rawSpeed;
    this.surface = surface;
    this.access = access;
    this.reverse = reverse;
    this.surfaces = surfaces;
    this.accesses = accesses;
    this.originalNodes = originalNodes;
    this.originalEdges = originalEdges;
    this.longitudeScale = longitudeScale;
    this.heuristicScale = heuristicScale;
    incomingHead = new int[lat.length + 1];
    for (int v : to) incomingHead[v + 1]++;
    for (int i = 1; i < incomingHead.length; i++) incomingHead[i] += incomingHead[i - 1];
    int[] cursor = incomingHead.clone();
    incomingEdge = new int[to.length];
    for (int e = 0; e < to.length; e++) incomingEdge[cursor[to[e]]++] = e;
  }

  public static CompactRoadGraph empty() {
    return new CompactRoadGraph(
        new int[0],
        new int[0],
        new int[] {0},
        new int[0],
        new float[0],
        new byte[0],
        new byte[0],
        new int[] {0},
        new int[0],
        new int[0],
        new byte[0],
        new byte[0],
        new float[0],
        new short[0],
        new short[0],
        new int[0],
        new String[] {null},
        new String[] {null},
        0,
        0,
        1,
        0);
  }

  public int nodeCount() {
    return lat.length;
  }

  public int edgeCount() {
    return to.length;
  }

  public int geometryPointCount() {
    return geomLat.length;
  }

  public int originalNodeCount() {
    return originalNodes;
  }

  public int originalEdgeCount() {
    return originalEdges;
  }

  public int nodeLat(int node) {
    return lat[node];
  }

  public int nodeLon(int node) {
    return lon[node];
  }

  public int firstEdge(int node) {
    return head[node];
  }

  public int endEdge(int node) {
    return head[node + 1];
  }

  public int edgeTo(int edge) {
    return to[edge];
  }

  public float edgeDistance(int edge) {
    return distance[edge];
  }

  public int edgeSpeed(int edge) {
    return speed[edge] & 255;
  }

  public int edgeMode(int edge) {
    return mode[edge] & 255;
  }

  public int edgeClass(int edge) {
    return fclass[edge] & 255;
  }

  public int edgeFlags(int edge) {
    return flags[edge] & 255;
  }

  public float edgeRawSpeed(int edge) {
    return rawSpeed[edge];
  }

  public String edgeSurface(int edge) {
    return surfaces[surface[edge] & 65535];
  }

  public String edgeAccess(int edge) {
    return accesses[access[edge] & 65535];
  }

  public int reverseEdge(int edge) {
    return reverse[edge];
  }

  public int geometryStart(int edge) {
    return geomStart[edge];
  }

  public int geometryEnd(int edge) {
    return geomStart[edge + 1];
  }

  public int geometryLat(int point) {
    return geomLat[point];
  }

  public int geometryLon(int point) {
    return geomLon[point];
  }

  public int edgeFrom(int edge) {
    return owner(head, edge);
  }

  public int geometryOwner(int point) {
    return owner(geomStart, point);
  }

  private static int owner(int[] offsets, int position) {
    int lo = 0, hi = offsets.length - 1;
    while (lo < hi) {
      int mid = (lo + hi + 1) >>> 1;
      if (offsets[mid] <= position) lo = mid;
      else hi = mid - 1;
    }
    return lo;
  }

  public boolean eligibleNode(int node, RouteFilter filter, boolean source) {
    if (source) {
      for (int e = head[node]; e < head[node + 1]; e++) if (filter.accepts(this, e)) return true;
    } else
      for (int i = incomingHead[node]; i < incomingHead[node + 1]; i++)
        if (filter.accepts(this, incomingEdge[i])) return true;
    return false;
  }

  public double heuristic(int node, int targetLat, int targetLon) {
    double y = (lat[node] - (double) targetLat) * METERS_E6;
    double x = (lon[node] - (double) targetLon) * METERS_E6 * longitudeScale;
    return Math.sqrt(x * x + y * y) * heuristicScale;
  }

  public long storageBytes() {
    return 4L
            * (lat.length
                + lon.length
                + head.length
                + to.length
                + geomStart.length
                + geomLat.length
                + geomLon.length
                + reverse.length
                + distance.length
                + rawSpeed.length
                + incomingHead.length
                + incomingEdge.length)
        + speed.length
        + mode.length
        + fclass.length
        + flags.length
        + 2L * (surface.length + access.length);
  }
}
