package algorithm.mongolia_road_network.tools;

import algorithm.mongolia_road_network.graph.*;
import java.nio.file.*;
import java.util.Locale;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.*;
import org.opengis.feature.simple.SimpleFeature;
import org.opengis.referencing.operation.MathTransform;

/** Offline entry point, compiled only by -Ppreprocess. Normal app jars contain no GeoTools. */
public final class BuildGraphTool {
  public static void main(String[] args) throws Exception {
    Path input = Path.of(args.length > 0 ? args[0] : "shapefiles/gis_osm_roads_free_1.shp");
    Path output = Path.of(args.length > 1 ? args[1] : "data/road_graph.bin.gz");
    long begin = System.nanoTime();
    CompactGraphBuilder builder = new CompactGraphBuilder();
    ShapefileDataStore store = new ShapefileDataStore(input.toUri().toURL());
    int features = 0;
    try {
      var source = store.getFeatureSource();
      var sourceCrs = source.getSchema().getCoordinateReferenceSystem();
      if (sourceCrs == null)
        throw new IllegalArgumentException("Shapefile needs a .prj coordinate system");
      var target = CRS.decode("EPSG:4326", true);
      MathTransform transform = CRS.findMathTransform(sourceCrs, target, true);
      try (SimpleFeatureIterator it = source.getFeatures().features()) {
        while (it.hasNext()) {
          SimpleFeature f = it.next();
          features++;
          if (features % 25000 == 0) System.out.println("Read " + features + " features");
          String cls = lower(f, "fclass"), access = lower(f, "access");
          int classId = RoadRules.classId(cls);
          if (classId < 0 || "no".equals(access) || "private".equals(access)) continue;
          Geometry raw = (Geometry) f.getDefaultGeometry();
          if (raw == null) continue;
          Geometry geometry = transform.isIdentity() ? raw : JTS.transform(raw, transform);
          float speed = RoadRules.parseSpeedKmh(f.getAttribute("maxspeed"));
          byte flags =
              (byte)
                  ((RoadRules.isTrue(f.getAttribute("bridge")) ? 1 : 0)
                      | (RoadRules.isTrue(f.getAttribute("tunnel")) ? 2 : 0));
          var attr =
              new CompactGraphBuilder.Attributes(
                  (byte) classId,
                  flags,
                  speed,
                  (byte) RoadRules.inferredSpeed(classId, speed),
                  (byte) RoadRules.modeMask(classId),
                  builder.surface(lower(f, "surface")),
                  builder.access(access));
          String one = lower(f, "oneway");
          one = one == null ? "" : one.trim();
          int dirs =
              RoadRules.ignoresOneway(classId)
                  ? 3
                  : switch (one) {
                    case "f", "yes", "true", "1" -> 1;
                    case "t" -> 2;
                    default -> 3;
                  };
          for (int part = 0; part < geometry.getNumGeometries(); part++)
            if (geometry.getGeometryN(part) instanceof LineString line) {
              Coordinate[] c = line.getCoordinates();
              for (int i = 1; i < c.length; i++) {
                if (!Double.isFinite(c[i].x)
                    || !Double.isFinite(c[i].y)
                    || !Double.isFinite(c[i - 1].x)
                    || !Double.isFinite(c[i - 1].y))
                  throw new IllegalArgumentException("Non-finite road coordinate");
                int u = builder.node(c[i - 1].y, c[i - 1].x), v = builder.node(c[i].y, c[i].x);
                builder.segment(
                    u, v, RoadRules.distance(c[i - 1].y, c[i - 1].x, c[i].y, c[i].x), dirs, attr);
              }
            }
        }
      }
    } finally {
      store.dispose();
    }
    CompactRoadGraph graph = builder.build();
    GraphIO.write(output, graph);
    System.out.printf(
        Locale.ROOT,
        "Wrote %s: %,d bytes in %.3f seconds%n",
        output,
        Files.size(output),
        (System.nanoTime() - begin) / 1e9);
  }

  private static String lower(SimpleFeature f, String name) {
    Object v = f.getAttribute(name);
    return v == null ? null : v.toString().toLowerCase(Locale.ROOT);
  }
}
