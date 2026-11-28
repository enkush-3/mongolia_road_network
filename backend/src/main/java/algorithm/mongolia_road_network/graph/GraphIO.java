package algorithm.mongolia_road_network.graph;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Version 1 is the requested base CSR format followed by a required filter/geometry metadata
 * extension.
 */
public final class GraphIO {
  private static final int MAGIC = 0x4D524E47, VERSION = 1, EXTENSION = 0x46494C54;

  private GraphIO() {}

  public static void write(Path path, CompactRoadGraph g) throws IOException {
    Path absolute = path.toAbsolutePath();
    Files.createDirectories(absolute.getParent());
    Path tmp = Files.createTempFile(absolute.getParent(), ".mrng-", ".tmp");
    try {
      try (DataOutputStream out =
          new DataOutputStream(
              new BufferedOutputStream(
                  new GZIPOutputStream(
                      new BufferedOutputStream(Files.newOutputStream(tmp), 65536), 65536),
                  65536))) {
        out.writeInt(MAGIC);
        out.writeInt(VERSION);
        out.writeInt(g.nodeCount());
        out.writeInt(g.edgeCount());
        out.writeInt(g.geometryPointCount());
        ints(out, g.lat);
        ints(out, g.lon);
        ints(out, g.head);
        ints(out, g.to);
        for (float d : g.distance) out.writeFloat(d);
        out.write(g.speed);
        out.write(g.mode);
        ints(out, g.geomStart);
        deltas(out, g.geomLat);
        deltas(out, g.geomLon);
        out.writeInt(EXTENSION);
        out.writeInt(g.originalNodes);
        out.writeInt(g.originalEdges);
        out.writeDouble(g.longitudeScale);
        out.writeDouble(g.heuristicScale);
        out.write(g.fclass);
        out.write(g.flags);
        for (float s : g.rawSpeed) out.writeFloat(s);
        for (short s : g.surface) out.writeShort(s);
        for (short a : g.access) out.writeShort(a);
        ints(out, g.reverse);
        strings(out, g.surfaces);
        strings(out, g.accesses);
      }
      move(tmp, absolute);
    } finally {
      Files.deleteIfExists(tmp);
    }
  }

  public static CompactRoadGraph read(Path path) throws IOException {
    try (DataInputStream in =
        new DataInputStream(
            new BufferedInputStream(
                new GZIPInputStream(
                    new BufferedInputStream(Files.newInputStream(path), 65536), 65536),
                65536))) {
      if (in.readInt() != MAGIC) throw new IOException("Not an MRNG graph");
      if (in.readInt() != VERSION) throw new IOException("Unsupported MRNG graph version");
      int n = count(in, 10_000_000), m = count(in, 20_000_000), p = count(in, 50_000_000);
      long bytes = 16L * n + 32L * m + 8L * p;
      if (bytes > Runtime.getRuntime().maxMemory() * 0.75)
        throw new IOException("Graph exceeds the configured JVM heap budget: " + bytes);
      int[] lat = ints(in, n), lon = ints(in, n), head = ints(in, n + 1), to = ints(in, m);
      offsets(head, m, "CSR head");
      for (int i = 0; i < n; i++) coordinate(lat[i], lon[i]);
      for (int v : to) if (v < 0 || v >= n) throw new IOException("Invalid destination node");
      float[] dist = floats(in, m);
      for (float d : dist)
        if (!Float.isFinite(d) || d < 0) throw new IOException("Invalid edge distance");
      byte[] speed = bytes(in, m), mode = bytes(in, m);
      int[] geom = ints(in, m + 1);
      offsets(geom, p, "Geometry offsets");
      int[] glat = deltas(in, p), glon = deltas(in, p);
      for (int i = 0; i < p; i++) coordinate(glat[i], glon[i]);
      if (in.readInt() != EXTENSION) throw new IOException("Missing MRNG filter metadata");
      int originalNodes = count(in, 50_000_000), originalEdges = count(in, 100_000_000);
      double cos = in.readDouble(), scale = in.readDouble();
      if (!Double.isFinite(cos)
          || cos < 0
          || cos > 1
          || !Double.isFinite(scale)
          || scale < 0
          || scale > 1) throw new IOException("Invalid heuristic bounds");
      byte[] cls = bytes(in, m), flags = bytes(in, m);
      float[] rawSpeed = floats(in, m);
      short[] surface = shorts(in, m), access = shorts(in, m);
      int[] reverse = ints(in, m);
      String[] surfaces = strings(in), accesses = strings(in);
      for (int u = 0; u < n; u++)
        for (int e = head[u]; e < head[u + 1]; e++) {
          int r = reverse[e];
          if ((cls[e] & 255) >= RoadRules.CLASSES.length
              || (mode[e] & 255) == 0
              || (mode[e] & ~15) != 0
              || (surface[e] & 65535) >= surfaces.length
              || (access[e] & 65535) >= accesses.length
              || r < -1
              || r >= m
              || r >= 0
                  && (reverse[r] != e || to[r] != u || r < head[to[e]] || r >= head[to[e] + 1]))
            throw new IOException("Invalid edge metadata");
        }
      if (in.read() != -1)
        throw new IOException("Trailing data in MRNG graph"); // also checks GZIP CRC
      return new CompactRoadGraph(
          lat,
          lon,
          head,
          to,
          dist,
          speed,
          mode,
          geom,
          glat,
          glon,
          cls,
          flags,
          rawSpeed,
          surface,
          access,
          reverse,
          surfaces,
          accesses,
          originalNodes,
          originalEdges,
          cos,
          scale);
    } catch (NegativeArraySizeException | ArithmeticException e) {
      throw new IOException("Invalid MRNG dimensions", e);
    }
  }

  private static int count(DataInputStream in, int max) throws IOException {
    int n = in.readInt();
    if (n < 0 || n > max) throw new IOException("Invalid MRNG count: " + n);
    return n;
  }

  private static void coordinate(int lat, int lon) throws IOException {
    if (Math.abs((long) lat) > 90_000_000 || Math.abs((long) lon) > 180_000_000)
      throw new IOException("Invalid E6 coordinate");
  }

  private static void offsets(int[] a, int end, String name) throws IOException {
    if (a[0] != 0 || a[a.length - 1] != end) throw new IOException("Invalid " + name);
    for (int i = 1; i < a.length; i++)
      if (a[i] < a[i - 1] || a[i] > end) throw new IOException("Invalid " + name);
  }

  private static void ints(DataOutputStream out, int[] a) throws IOException {
    for (int v : a) out.writeInt(v);
  }

  private static int[] ints(DataInputStream in, int n) throws IOException {
    int[] a = new int[n];
    byte[] buffer = new byte[65536];
    var view = ByteBuffer.wrap(buffer).asIntBuffer();
    for (int at = 0; at < n; ) {
      int count = Math.min(n - at, buffer.length / 4);
      in.readFully(buffer, 0, count * 4);
      view.position(0);
      view.get(a, at, count);
      at += count;
    }
    return a;
  }

  private static float[] floats(DataInputStream in, int n) throws IOException {
    float[] a = new float[n];
    byte[] buffer = new byte[65536];
    var view = ByteBuffer.wrap(buffer).asFloatBuffer();
    for (int at = 0; at < n; ) {
      int count = Math.min(n - at, buffer.length / 4);
      in.readFully(buffer, 0, count * 4);
      view.position(0);
      view.get(a, at, count);
      at += count;
    }
    return a;
  }

  private static short[] shorts(DataInputStream in, int n) throws IOException {
    short[] a = new short[n];
    byte[] buffer = new byte[65536];
    var view = ByteBuffer.wrap(buffer).asShortBuffer();
    for (int at = 0; at < n; ) {
      int count = Math.min(n - at, buffer.length / 2);
      in.readFully(buffer, 0, count * 2);
      view.position(0);
      view.get(a, at, count);
      at += count;
    }
    return a;
  }

  private static byte[] bytes(DataInputStream in, int n) throws IOException {
    byte[] a = new byte[n];
    in.readFully(a);
    return a;
  }

  private static void deltas(DataOutputStream out, int[] a) throws IOException {
    int prev = 0;
    for (int v : a) {
      out.writeInt(v - prev);
      prev = v;
    }
  }

  private static int[] deltas(DataInputStream in, int n) throws IOException {
    int[] a = ints(in, n);
    int prev = 0;
    for (int i = 0; i < n; i++) {
      prev = Math.addExact(prev, a[i]);
      a[i] = prev;
    }
    return a;
  }

  private static void strings(DataOutputStream out, String[] a) throws IOException {
    out.writeInt(a.length);
    for (int i = 1; i < a.length; i++) out.writeUTF(a[i]);
  }

  private static String[] strings(DataInputStream in) throws IOException {
    int n = count(in, 65536);
    if (n == 0) throw new IOException("Empty dictionary");
    String[] a = new String[n];
    for (int i = 1; i < n; i++) a[i] = in.readUTF();
    return a;
  }

  public static void move(Path from, Path to) throws IOException {
    try {
      Files.move(from, to, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } catch (AtomicMoveNotSupportedException e) {
      Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
    }
  }
}
