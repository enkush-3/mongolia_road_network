package algorithm.mongolia_road_network.graph;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.*;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DatasetInitializerTest {
  @TempDir Path dir;

  @Test
  void followsRedirectValidatesAtomicallyAndReusesCachedGraph() throws Exception {
    Path source = dir.resolve("source.gz");
    GraphIO.write(source, GraphFixtures.curve(3));
    byte[] payload = Files.readAllBytes(source);
    AtomicInteger requests = new AtomicInteger();
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/redirect",
        x -> {
          x.getResponseHeaders().add("Location", "/graph");
          x.sendResponseHeaders(302, -1);
          x.close();
        });
    server.createContext(
        "/graph",
        x -> {
          requests.incrementAndGet();
          x.sendResponseHeaders(200, payload.length);
          x.getResponseBody().write(payload);
          x.close();
        });
    server.start();
    try {
      String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/redirect";
      Path target = dir.resolve("cache/graph.gz");
      DatasetInitializer loader = new DatasetInitializer();
      assertEquals(2, loader.load(target, url).nodeCount());
      assertTrue(Files.exists(target));
      assertEquals(2, loader.load(target, url).nodeCount());
      assertEquals(1, requests.get());
      try (var files = Files.list(target.getParent())) {
        assertEquals(1, files.count());
      }
    } finally {
      server.stop(0);
    }
  }

  @Test
  void failedDownloadNeverPublishesATargetOrLeavesTempFiles() throws Exception {
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/bad",
        x -> {
          byte[] body = {1, 2, 3};
          x.sendResponseHeaders(200, body.length);
          x.getResponseBody().write(body);
          x.close();
        });
    server.createContext(
        "/missing",
        x -> {
          x.sendResponseHeaders(404, -1);
          x.close();
        });
    server.start();
    try {
      for (String suffix : new String[] {"bad", "missing"}) {
        Path target = dir.resolve(suffix + ".gz");
        assertThrows(
            IOException.class,
            () ->
                new DatasetInitializer()
                    .load(
                        target,
                        "http://127.0.0.1:" + server.getAddress().getPort() + "/" + suffix));
        assertFalse(Files.exists(target));
      }
      try (var files = Files.list(dir)) {
        assertEquals(0, files.count());
      }
    } finally {
      server.stop(0);
    }
  }

  @Test
  void missingArtifactHasActionableError() {
    IOException e =
        assertThrows(
            IOException.class, () -> new DatasetInitializer().load(dir.resolve("absent.gz"), ""));
    assertTrue(e.getMessage().contains("BuildGraphTool"));
  }
}
