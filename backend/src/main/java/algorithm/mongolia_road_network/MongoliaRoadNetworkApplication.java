package algorithm.mongolia_road_network;

import algorithm.mongolia_road_network.graph.GraphConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MongoliaRoadNetworkApplication {

  public static void main(String[] args) {
    SpringApplication application = new SpringApplication(MongoliaRoadNetworkApplication.class);
    GraphConfiguration.bootstrapEarly(application);
    application.run(args);
  }
}
