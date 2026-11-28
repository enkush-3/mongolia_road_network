package algorithm.mongolia_road_network.graph;

import java.util.Locale;

/** One tiny immutable request object; no per-edge predicates, strings or boxing in searches. */
public final class RouteFilter {
  public final int mode;
  public final boolean unrestricted;
  private final long classes;
  private final String surface, access;
  private final boolean bridge, tunnel, paved, unpaved;
  private final float minSpeed;
  private final boolean speedFiltered;

  public RouteFilter(
      String mode,
      String fclass,
      String surface,
      Boolean bridge,
      Boolean tunnel,
      String access,
      String maxspeed) {
    this.mode = RoadRules.mode(mode);
    long bits = 0;
    if (fclass == null || fclass.isBlank()) bits = -1L;
    else {
      boolean hasClass = false;
      for (String raw : fclass.toLowerCase(Locale.ROOT).split(",")) {
        String c = raw.trim();
        if (!c.isEmpty()) hasClass = true;
        int id = RoadRules.classId(c);
        if (id >= 0) bits |= 1L << id;
        if (c.equals("track")) for (int i = 16; i <= 20; i++) bits |= 1L << i;
        int link = RoadRules.classId(c + "_link");
        if (link >= 0) bits |= 1L << link;
      }
      if (!hasClass) bits = -1L;
    }
    classes = bits;
    this.surface = normalized(surface);
    this.access = normalized(access);
    this.bridge = Boolean.TRUE.equals(bridge);
    this.tunnel = Boolean.TRUE.equals(tunnel);
    paved = RoadRules.pavedSurface(this.surface);
    unpaved = RoadRules.unpavedSurface(this.surface);
    speedFiltered = maxspeed != null && !maxspeed.isBlank();
    minSpeed = minimumSpeed(maxspeed);
    unrestricted =
        this.mode == RoadRules.ALL
            && classes == -1L
            && this.surface == null
            && this.access == null
            && !this.bridge
            && !this.tunnel
            && !speedFiltered;
  }

  private static String normalized(String s) {
    return s == null || s.isBlank() ? null : s.trim().toLowerCase(Locale.ROOT);
  }

  /** Both min_speed and the legacy maxspeed query mean a minimum raw speed in km/h. */
  private static float minimumSpeed(String value) {
    if (value == null || value.isBlank()) return Float.NaN;
    try {
      double speed = Double.parseDouble(value.trim());
      if (Double.isFinite(speed) && Double.compare(speed, 0) >= 0 && speed <= Float.MAX_VALUE)
        return (float) speed;
    } catch (NumberFormatException ignored) {
      // All malformed/non-finite/negative thresholds share the same explicit validation error.
    }
    throw new IllegalArgumentException("Minimum speed must be a finite non-negative number in km/h");
  }

  public boolean accepts(CompactRoadGraph g, int edge) {
    int cls = g.edgeClass(edge);
    if (mode != RoadRules.ALL && (RoadRules.modeMask(cls) & mode) == 0) return false;
    // Also enforce the rule for previously generated datasets with permissive WALK bits.
    if (mode == RoadRules.WALK && !RoadRules.pedestrianClass(cls)) return false;
    if ((g.edgeMode(edge) & mode) == 0 || (classes & (1L << cls)) == 0) return false;
    if (bridge && (g.edgeFlags(edge) & 1) == 0 || tunnel && (g.edgeFlags(edge) & 2) == 0)
      return false;
    if (speedFiltered && !(g.edgeRawSpeed(edge) >= minSpeed)) return false;
    if (access != null) {
      String a = g.edgeAccess(edge);
      if (a != null && !a.equals(access)) return false;
    }
    if (surface != null) {
      String s = g.edgeSurface(edge);
      if (s != null && !s.isBlank()) return RoadRules.surfaceMatches(s, surface);
      boolean rural = cls >= 15 && cls <= 20 || cls == 23;
      return paved ? !rural : unpaved && (rural || cls == 10);
    }
    return true;
  }
}
