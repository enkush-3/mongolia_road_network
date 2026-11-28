package algorithm.mongolia_road_network.graph;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RouteFilterTest {
  private CompactRoadGraph road(String roadClass, String surface, float speed) {
    CompactGraphBuilder b = new CompactGraphBuilder();
    int a = b.node(47.9, 106.9), z = b.node(47.901, 106.901);
    b.segment(a, z, 100, 3, GraphFixtures.attributes(b, roadClass, surface, null, speed, 0));
    return b.build();
  }

  private RouteFilter surface(String value) {
    return new RouteFilter(null, null, value, null, null, null, null);
  }

  @Test
  void pavedAndUnpavedNeverMatchEachOther() {
    for (String actual : new String[] {"unpaved", " UNPAVED ", "gravel", "dirt", "compacted"}) {
      CompactRoadGraph g = road("primary", actual, 40);
      assertFalse(surface("paved").accepts(g, 0), actual);
      assertTrue(surface("unpaved").accepts(g, 0), actual);
    }
    for (String actual : new String[] {"paved", "asphalt", "concrete:plates", "paving_stones"}) {
      CompactRoadGraph g = road("track", actual, 40);
      assertTrue(surface("paved").accepts(g, 0), actual);
      assertFalse(surface("unpaved").accepts(g, 0), actual);
    }
  }

  @Test
  void surfaceTokensAreExactNormalizedAndDelimited() {
    CompactRoadGraph g = road("primary", " concrete:plates ; ASPHALT|gravel,dirt ", 40);
    assertTrue(surface(" AsPhAlT ").accepts(g, 0));
    assertTrue(surface("gravel").accepts(g, 0));
    assertFalse(surface("halt").accepts(g, 0));
    assertFalse(surface("concrete").accepts(g, 0));
    assertFalse(surface("paved").accepts(road("primary", "unpaved_road", 40), 0));
  }

  @Test
  void missingSurfaceInferenceUsesExactVocabulary() {
    assertTrue(surface("paved").accepts(road("primary", null, 40), 0));
    assertFalse(surface("unpaved").accepts(road("primary", null, 40), 0));
    assertTrue(surface("unpaved").accepts(road("track", null, 40), 0));
    assertFalse(surface("paved").accepts(road("track", null, 40), 0));
    assertFalse(surface("unknown_value").accepts(road("track", null, 40), 0));
  }

  @Test
  void speedThresholdRejectsEveryInvalidValue() {
    for (String value : new String[] {"NaN", "Infinity", "-Infinity", "-1", "-0", "-1e-100", "-1e-400", "bad", "1e50"})
      assertThrows(IllegalArgumentException.class,
          () -> new RouteFilter(null, null, null, null, null, null, value), value);
  }

  @Test
  void speedIsAMinimumRawKilometersPerHourThreshold() {
    CompactRoadGraph g = road("primary", null, 40);
    assertTrue(new RouteFilter(null, null, null, null, null, null, "40").accepts(g, 0));
    assertTrue(new RouteFilter(null, null, null, null, null, null, "0").accepts(g, 0));
    assertFalse(new RouteFilter(null, null, null, null, null, null, "40.1").accepts(g, 0));
    assertFalse(new RouteFilter(null, null, null, null, null, null, "0")
        .accepts(road("primary", null, Float.NaN), 0));
  }

  @Test
  void shapefileBooleanVocabularyIncludesGeofabrikFlags() {
    for (String value : new String[] {"yes", "YES", " t ", "T", "true", "True", "1"})
      assertTrue(RoadRules.isTrue(value), value);
    for (Object value : new Object[] {null, "no", "F", "false", "0", "", "truthy"})
      assertFalse(RoadRules.isTrue(value), String.valueOf(value));
  }
}
