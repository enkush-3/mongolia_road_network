package algorithm.mongolia_road_network.graph;

import java.util.Locale;

/** Shared import/filter vocabulary. Bit order is car, bicycle, pedestrian, transit. */
public final class RoadRules {
  public static final int CAR = 1, BIKE = 2, WALK = 4, TRANSIT = 8, ALL = 15;
  public static final String[] CLASSES = {
    "motorway",
    "motorway_link",
    "trunk",
    "trunk_link",
    "primary",
    "primary_link",
    "secondary",
    "secondary_link",
    "tertiary",
    "tertiary_link",
    "unclassified",
    "residential",
    "service",
    "living_street",
    "unknown",
    "track",
    "track_grade1",
    "track_grade2",
    "track_grade3",
    "track_grade4",
    "track_grade5",
    "pedestrian",
    "footway",
    "path",
    "steps",
    "cycleway"
  };

  private RoadRules() {}

  /** Shapefile boolean values, including Geofabrik's T/F representation. */
  public static boolean isTrue(Object value) {
    if (value == null) return false;
    return switch (value.toString().trim().toLowerCase(Locale.ROOT)) {
      case "yes", "t", "true", "1" -> true;
      default -> false;
    };
  }

  private static final String[] PAVED = {
    "paved", "asphalt", "concrete", "concrete:lanes", "concrete:plates",
    "paving_stones", "sett", "cobblestone", "unhewn_cobblestone"
  };
  private static final String[] UNPAVED = {
    "unpaved", "compacted", "fine_gravel", "gravel", "ground", "dirt", "earth",
    "sand", "mud", "grass", "woodchips"
  };

  public static boolean pavedSurface(String value) {
    for (String token : PAVED) if (token.equals(value)) return true;
    return false;
  }

  public static boolean unpavedSurface(String value) {
    for (String token : UNPAVED) if (token.equals(value)) return true;
    return false;
  }

  /** Exact semicolon/comma/pipe-delimited tokens; no allocations in edge relaxation. */
  public static boolean surfaceMatches(String actual, String requested) {
    for (int start = 0; start < actual.length(); ) {
      int end = start;
      while (end < actual.length() && ";,|".indexOf(actual.charAt(end)) < 0) end++;
      int left = start, right = end;
      while (left < right && Character.isWhitespace(actual.charAt(left))) left++;
      while (right > left && Character.isWhitespace(actual.charAt(right - 1))) right--;
      if (surfaceToken(actual, left, right, requested)) return true;
      String[] group = requested.equals("paved") ? PAVED : requested.equals("unpaved") ? UNPAVED : null;
      if (group != null)
        for (String token : group) if (surfaceToken(actual, left, right, token)) return true;
      start = end + 1;
    }
    return false;
  }

  private static boolean surfaceToken(String actual, int start, int end, String token) {
    return end - start == token.length() && actual.regionMatches(true, start, token, 0, token.length());
  }

  public static int classId(String value) {
    for (int i = 0; i < CLASSES.length; i++) if (CLASSES[i].equals(value)) return i;
    return -1;
  }

  public static int modeMask(int id) {
    if (id < 0 || id >= CLASSES.length) return 0;
    String c = CLASSES[id];
    int mask = 0;
    if (id <= 20 && id != 14) mask |= CAR;
    if (id >= 4 && id != 14 && !c.equals("pedestrian") && !c.equals("footway") && !c.equals("steps"))
      mask |= BIKE;
    if (pedestrianClass(id)) mask |= WALK;
    if (id <= 13) mask |= TRANSIT;
    return mask;
  }

  /** Only explicitly mapped pedestrian ways; never infer a sidewalk from a road centerline. */
  public static boolean pedestrianClass(int id) {
    return id >= 21 && id <= 24; // pedestrian, footway, path, steps
  }

  public static boolean ignoresOneway(int id) {
    return pedestrianClass(id);
  }

  public static int directions(int classId, String value) {
    if (ignoresOneway(classId)) return 3;
    return switch (value == null ? "" : value.trim().toLowerCase(Locale.ROOT)) {
      case "f", "yes", "true", "1" -> 1;
      case "t", "-1", "reverse" -> 2;
      default -> 3;
    };
  }

  public static int mode(String mode) {
    if (mode == null) return ALL;
    return switch (mode.trim().toLowerCase(Locale.ROOT)) {
      case "walking", "walk", "pedestrian", "yvgan" -> WALK;
      case "cycling", "bike", "bicycle", "dugui" -> BIKE;
      case "transit", "bus", "niitiin_teever" -> TRANSIT;
      case "driving", "car", "mashin" -> CAR;
      default -> ALL;
    };
  }

  public static double speedMps(int mode) {
    return switch (mode) {
      case WALK -> 1.39;
      case BIKE -> 4.17;
      case TRANSIT -> 6.94;
      default -> 11.11;
    };
  }

  public static float parseSpeedKmh(Object value) {
    if (value == null) return Float.NaN;
    try {
      String s = value.toString().trim().toLowerCase(Locale.ROOT);
      double speed = Double.parseDouble(s.replaceAll("[^0-9.\\-]", ""));
      return (float) (s.contains("mph") ? speed * 1.609344 : speed);
    } catch (NumberFormatException ignored) {
      return Float.NaN;
    }
  }

  public static int inferredSpeed(int id, float raw) {
    if (Float.isFinite(raw) && raw > 0) return Math.max(1, Math.min(255, Math.round(raw)));
    return switch (id) {
      case 0, 1 -> 100;
      case 2, 3 -> 80;
      case 4, 5 -> 60;
      case 6, 7 -> 50;
      case 8, 9, 10 -> 40;
      case 11, 12 -> 30;
      case 13 -> 10;
      case 21, 22, 23, 24 -> 5;
      case 25 -> 15;
      default -> 20;
    };
  }

  public static double distance(double lat1, double lon1, double lat2, double lon2) {
    double a = Math.toRadians(lat2 - lat1), b = Math.toRadians(lon2 - lon1);
    double h =
        Math.sin(a / 2) * Math.sin(a / 2)
            + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(b / 2)
                * Math.sin(b / 2);
    return 12_742_000 * Math.asin(Math.sqrt(Math.min(1, h)));
  }

  public static double distanceE6(int a, int b, int c, int d) {
    return distance(a * 1e-6, b * 1e-6, c * 1e-6, d * 1e-6);
  }
}
