package algorithm.mongolia_road_network.graph;

import java.nio.file.*;
import java.util.concurrent.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;

@Configuration(proxyBeanMethods = false)
public class GraphConfiguration {
  private static final Logger LOG = LoggerFactory.getLogger(GraphConfiguration.class);

  private record State(
      CompactRoadGraph graph,
      SpatialGridIndex index,
      SearchWorkspacePool pool,
      RoutingEngine engine) {}

  static final class Bootstrap {
    private final CompletableFuture<State> ready;

    Bootstrap(CompletableFuture<State> ready) {
      this.ready = ready;
    }

    State await() {
      try {
        return ready.join();
      } catch (CompletionException e) {
        throw new IllegalStateException("Road dataset initialization failed", e.getCause());
      }
    }
  }

  public static void bootstrapEarly(SpringApplication application) {
    application.addListeners(
        (ApplicationListener<ApplicationEnvironmentPreparedEvent>)
            event -> {
              Bootstrap bootstrap = start(event.getEnvironment());
              event
                  .getSpringApplication()
                  .addInitializers(
                      context ->
                          context
                              .getBeanFactory()
                              .registerSingleton("routingBootstrap", bootstrap));
            });
  }

  /**
   * Load the graph alongside web-server construction, and join before any routing bean is ready.
   */
  @Bean
  public static BeanFactoryPostProcessor prepareDataset(Environment environment) {
    return factory -> {
      if (!factory.containsSingleton("routingBootstrap"))
        factory.registerSingleton("routingBootstrap", start(environment));
    };
  }

  private static Bootstrap start(Environment environment) {
    String configured =
        environment.getProperty("app.dataset.path", "backend/data/road_graph.bin.gz");
    String url = environment.getProperty("app.dataset.url", "");
    boolean allowEmpty = environment.getProperty("app.dataset.allow-empty", Boolean.class, false);
    int workspaces = environment.getProperty("app.routing.workspaces", Integer.class, 2);
    CompletableFuture<State> ready = new CompletableFuture<>();
    Thread loader =
        new Thread(
            () -> {
              try {
                ready.complete(load(configured, url, allowEmpty, workspaces));
              } catch (Throwable failure) {
                ready.completeExceptionally(failure);
              }
            },
            "road-dataset-loader");
    loader.setDaemon(true);
    loader.start();
    return new Bootstrap(ready);
  }

  private static State load(String configured, String url, boolean allowEmpty, int workspaces)
      throws Exception {
    Path path = Path.of(configured);
    if (!path.isAbsolute()
        && path.startsWith("backend")
        && Path.of("").toAbsolutePath().getFileName().toString().equals("backend"))
      path = path.subpath(1, path.getNameCount());
    long start = System.nanoTime();
    CompactRoadGraph g =
        allowEmpty && !Files.exists(path) && url.isBlank()
            ? CompactRoadGraph.empty()
            : new DatasetInitializer().load(path, url);
    LOG.info(
        "MRNG loaded: nodes={}, directedEdges={}, geometryPoints={}, arraysMiB={}, loadMs={}",
        g.nodeCount(),
        g.edgeCount(),
        g.geometryPointCount(),
        g.storageBytes() / 1048576,
        (System.nanoTime() - start) / 1_000_000);
    start = System.nanoTime();
    SpatialGridIndex index = new SpatialGridIndex(g);
    LOG.info(
        "Spatial grid: points={}, arraysMiB={}, buildMs={}",
        index.indexedPointCount(),
        index.storageBytes() / 1048576,
        (System.nanoTime() - start) / 1_000_000);
    SearchWorkspacePool pool = new SearchWorkspacePool(g.nodeCount() + 2, workspaces);
    LOG.info(
        "Routing pool: workspaces={}, arraysMiB={}", workspaces, pool.storageBytes() / 1048576);
    return new State(g, index, pool, new RoutingEngine(g, pool));
  }

  @Bean
  public CompactRoadGraph roadGraph(Bootstrap b) {
    return b.await().graph;
  }

  @Bean
  public SpatialGridIndex spatialGridIndex(Bootstrap b) {
    return b.await().index;
  }

  @Bean
  public SearchWorkspacePool searchWorkspacePool(Bootstrap b) {
    return b.await().pool;
  }

  @Bean
  public RoutingEngine routingEngine(Bootstrap b) {
    return b.await().engine;
  }
}
