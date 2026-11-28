package algorithm.mongolia_road_network.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import algorithm.mongolia_road_network.controller.PathController;
import algorithm.mongolia_road_network.graph.*;
import algorithm.mongolia_road_network.service.GraphService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class PathControllerTest {
  private MockMvc mvc;

  @BeforeEach
  void setUp() {
    CompactRoadGraph g = GraphFixtures.diamond();
    mvc =
        MockMvcBuilders.standaloneSetup(
                new PathController(
                    new GraphService(
                        new SpatialGridIndex(g),
                        new RoutingEngine(g, new SearchWorkspacePool(g.nodeCount() + 2, 2)))))
            .build();
  }

  private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder query(
      String... overrides) {
    java.util.Map<String, String> params = new java.util.LinkedHashMap<>();
    params.put("start_lat", "47.9");
    params.put("start_lon", "106.9");
    params.put("end_lat", "47.902");
    params.put("end_lon", "106.902");
    for (int i = 0; i < overrides.length; i += 2) params.put(overrides[i], overrides[i + 1]);
    var request = get("/path");
    params.forEach(request::param);
    return request;
  }

  @Test
  void originalSingleAlgorithmJsonContract() throws Exception {
    mvc.perform(query())
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.path[0].lat").value(47.9))
        .andExpect(jsonPath("$.path[0].lng").value(106.9))
        .andExpect(jsonPath("$.dijkstra.total_distance").value(200.0))
        .andExpect(jsonPath("$.distance").value(200.0))
        .andExpect(jsonPath("$.time").isNumber())
        .andExpect(jsonPath("$.execution_time_ms").isNumber())
        .andExpect(jsonPath("$.dijkstra.node_count").isNumber());
  }

  @Test
  void compareAndCommaSeparatedLists() throws Exception {
    for (String s : new String[] {"all", "dijkstra,astar,bfs"})
      mvc.perform(query().param("algo", s))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.dijkstra.path").isArray())
          .andExpect(jsonPath("$.astar.path").isArray())
          .andExpect(jsonPath("$.bfs.path").isArray());
  }

  @Test
  void unknownSingleReturns400ButListSkipsIt() throws Exception {
    mvc.perform(query().param("algo", "unknown"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Unknown algorithm: unknown"));
    mvc.perform(query().param("algo", "unknown,astar"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.astar.path").isArray());
  }

  @Test
  void modeAliasesAndIgnoredCompatibilityFlags() throws Exception {
    for (String mode :
        new String[] {"all", "bike", "cycling", "car", "driving", "transit"})
      mvc.perform(
              query().param("mode", mode).param("oneway", "true").param("turn_restriction", "true"))
          .andExpect(status().isOk());
    for (String mode : new String[] {"walk", "walking"})
      mvc.perform(query().param("mode", mode)).andExpect(status().isNotFound());
  }

  @Test
  void connectorsStartAndEndAtUserCoordinates() throws Exception {
    mvc.perform(query("start_lat", "47.90001", "end_lat", "47.90201"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.path[0].lat").value(47.90001))
        .andExpect(jsonPath("$.path[-1:].lat").exists());
  }

  @Test
  void noRouteAndMissingParametersKeepHttpErrors() throws Exception {
    mvc.perform(query("end_lat", "49", "end_lon", "107"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("Path not found"));
    mvc.perform(get("/path")).andExpect(status().isBadRequest());
  }

  @Test
  void invalidCoordinatesRejected() throws Exception {
    mvc.perform(query("start_lat", "NaN")).andExpect(status().isBadRequest());
    mvc.perform(query("end_lon", "181")).andExpect(status().isBadRequest());
  }

  @Test
  void surfaceAndSpeedFiltersKeepBehavior() throws Exception {
    mvc.perform(query().param("surface", "asphalt")).andExpect(status().isNotFound());
    mvc.perform(query().param("maxspeed", "100")).andExpect(status().isNotFound());
    mvc.perform(query().param("maxspeed", "bad")).andExpect(status().isBadRequest());
  }

  @Test
  void invalidMinimumSpeedReturns400ForBothParameterNames() throws Exception {
    for (String parameter : new String[] {"maxspeed", "min_speed"})
      for (String value : new String[] {"NaN", "Infinity", "-1", "invalid"})
        mvc.perform(query(parameter, value)).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value(
                "Minimum speed must be a finite non-negative number in km/h"));
  }

  @Test
  void canonicalMinimumSpeedTakesPrecedenceOverLegacyName() throws Exception {
    mvc.perform(query("min_speed", "40", "maxspeed", "100"))
        .andExpect(status().isOk());
    mvc.perform(query("min_speed", "100")).andExpect(status().isNotFound());
    mvc.perform(query("algo", "dfs")).andExpect(status().isBadRequest());
  }
}
