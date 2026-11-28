package algorithm.mongolia_road_network.graph;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.time.Duration;

public final class DatasetInitializer {
  public CompactRoadGraph load(Path path, String url) throws IOException, InterruptedException {
    if (Files.exists(path)) return GraphIO.read(path);
    if (url == null || url.isBlank())
      throw new IOException(
          "Compact dataset is missing: "
              + path
              + ". Run BuildGraphTool with -Ppreprocess or set DATASET_URL.");
    Path target = path.toAbsolutePath();
    Files.createDirectories(target.getParent());
    Path tmp = Files.createTempFile(target.getParent(), ".road-graph-download-", ".tmp");
    try {
      HttpClient client =
          HttpClient.newBuilder()
              .followRedirects(HttpClient.Redirect.NORMAL)
              .connectTimeout(Duration.ofSeconds(10))
              .build();
      HttpRequest request =
          HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofMinutes(2)).GET().build();
      HttpResponse<Path> response = client.send(request, HttpResponse.BodyHandlers.ofFile(tmp));
      if (response.statusCode() < 200 || response.statusCode() >= 300)
        throw new IOException("Dataset download returned HTTP " + response.statusCode());
      CompactRoadGraph graph =
          GraphIO.read(tmp); // validate header, arrays and GZIP checksum before publishing
      GraphIO.move(tmp, target);
      return graph;
    } finally {
      Files.deleteIfExists(tmp);
    }
  }
}
