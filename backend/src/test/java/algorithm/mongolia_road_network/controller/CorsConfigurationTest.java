package algorithm.mongolia_road_network.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import algorithm.mongolia_road_network.config.WebConfiguration;
import algorithm.mongolia_road_network.service.GraphService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(value = PathController.class,
    properties = "app.cors.allowed-origins=https://maps.example.test, http://localhost:3000")
@Import(WebConfiguration.class)
class CorsConfigurationTest {
  @Autowired private MockMvc mvc;
  @MockBean private GraphService graphService;

  @Test
  void configuredOriginsCanPreflightGetRequests() throws Exception {
    for (String origin : new String[] {"https://maps.example.test", "http://localhost:3000"})
      mvc.perform(options("/path").header("Origin", origin)
              .header("Access-Control-Request-Method", "GET"))
          .andExpect(status().isOk())
          .andExpect(header().string("Access-Control-Allow-Origin", origin));
  }

  @Test
  void unconfiguredOriginAndMethodAreRejected() throws Exception {
    mvc.perform(options("/path").header("Origin", "https://unknown.example.test")
            .header("Access-Control-Request-Method", "GET"))
        .andExpect(status().isForbidden())
        .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    mvc.perform(options("/path").header("Origin", "https://maps.example.test")
            .header("Access-Control-Request-Method", "POST"))
        .andExpect(status().isForbidden());
  }
}
