package algorithm.mongolia_road_network.config;

import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration(proxyBeanMethods = false)
public class WebConfiguration implements WebMvcConfigurer {
  private final String[] allowedOrigins;

  public WebConfiguration(@Value("${app.cors.allowed-origins:http://localhost:5173,http://localhost:3000}") String origins) {
    allowedOrigins = Arrays.stream(origins.split(",")).map(String::trim)
        .filter(origin -> !origin.isEmpty()).toArray(String[]::new);
  }

  @Override
  public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/path").allowedOrigins(allowedOrigins).allowedMethods("GET");
  }
}
