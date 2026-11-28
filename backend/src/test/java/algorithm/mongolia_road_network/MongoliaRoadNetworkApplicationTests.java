package algorithm.mongolia_road_network;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
    properties = {
      "app.dataset.allow-empty=true",
      "app.dataset.url=",
      "app.dataset.path=target/absent-context-test.bin.gz"
    })
class MongoliaRoadNetworkApplicationTests {

  @Test
  void contextLoads() {}
}
