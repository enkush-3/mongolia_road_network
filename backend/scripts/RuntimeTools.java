import algorithm.mongolia_road_network.graph.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.jar.*;

/** Build-only helpers: flatten the executable jar and train a JVM-specific class-data archive. */
public final class RuntimeTools {
  public static void main(String[] args) throws Exception {
    if (args.length == 3 && args[0].equals("extract")) extract(Path.of(args[1]), Path.of(args[2]));
    else if (args.length == 2 && args[0].equals("train")) train(Path.of(args[1]).toAbsolutePath());
    else
      throw new IllegalArgumentException(
          "RuntimeTools extract <boot.jar> <directory> | train <directory>");
  }

  private static void extract(Path source, Path target) throws IOException {
    Files.createDirectories(target.resolve("lib"));
    try (JarFile boot = new JarFile(source.toFile())) {
      List<String> libs = new ArrayList<>();
      for (var entry : Collections.list(boot.entries()))
        if (entry.getName().startsWith("BOOT-INF/lib/") && entry.getName().endsWith(".jar")) {
          String name = Path.of(entry.getName()).getFileName().toString();
          libs.add("lib/" + name);
          try (InputStream in = boot.getInputStream(entry)) {
            Files.copy(
                in, target.resolve("lib").resolve(name), StandardCopyOption.REPLACE_EXISTING);
          }
        }
      Collections.sort(libs);
      Manifest manifest = new Manifest();
      var attributes = manifest.getMainAttributes();
      attributes.put(Attributes.Name.MANIFEST_VERSION, "1.0");
      attributes.put(
          Attributes.Name.MAIN_CLASS,
          "algorithm.mongolia_road_network.MongoliaRoadNetworkApplication");
      attributes.put(Attributes.Name.CLASS_PATH, String.join(" ", libs));
      Set<String> written = new HashSet<>(Set.of("META-INF/", "META-INF/MANIFEST.MF"));
      try (JarOutputStream out =
          new JarOutputStream(Files.newOutputStream(target.resolve("application.jar")), manifest)) {
        for (var entry : Collections.list(boot.entries()))
          if (entry.getName().startsWith("BOOT-INF/classes/")) {
            String name = entry.getName().substring("BOOT-INF/classes/".length());
            if (name.isEmpty() || !written.add(name)) continue;
            JarEntry copy = new JarEntry(name);
            copy.setTime(entry.getTime());
            out.putNextEntry(copy);
            if (!entry.isDirectory())
              try (InputStream in = boot.getInputStream(entry)) {
                in.transferTo(out);
              }
            out.closeEntry();
          }
      }
    }
    System.out.println("Prepared extracted runtime in " + target);
  }

  private static void train(Path runtime) throws Exception {
    Path fixture = Files.createTempFile(runtime, "cds-training-", ".bin.gz");
    Path archive = runtime.resolve("application.jsa");
    CompactGraphBuilder builder = new CompactGraphBuilder();
    int a = builder.node(47.9, 106.9),
        b = builder.node(47.901, 106.901),
        c = builder.node(47.902, 106.9);
    int cls = RoadRules.classId("residential");
    var metadata =
        new CompactGraphBuilder.Attributes(
            (byte) cls, (byte) 0, 40, (byte) 40, (byte) 15, (short) 0, (short) 0);
    builder.segment(a, b, 134, 3, metadata);
    builder.segment(b, c, 134, 3, metadata);
    GraphIO.write(fixture, builder.build());
    int port;
    try (ServerSocket available = new ServerSocket(0, 0, InetAddress.getByName("127.0.0.1"))) {
      port = available.getLocalPort();
    }
    List<String> command =
        new ArrayList<>(
            List.of(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-Xms64m",
                "-Xmx256m",
                "-XX:+UseSerialGC",
                "-XX:+CompactStrings",
                "-XX:TieredStopAtLevel=1",
                "-XX:ArchiveClassesAtExit=" + archive,
                "-jar",
                "application.jar",
                "--server.address=127.0.0.1",
                "--server.port=" + port,
                "--app.dataset.path=" + fixture));
    Process child = new ProcessBuilder(command).directory(runtime.toFile()).inheritIO().start();
    boolean successful = false;
    try {
      long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
      URL url =
          new URI(
                  "http://127.0.0.1:"
                      + port
                      + "/path?start_lat=47.9&start_lon=106.9&end_lat=47.902&end_lon=106.9&algo=all")
              .toURL();
      while (System.nanoTime() < deadline) {
        if (!child.isAlive())
          throw new IOException("CDS training process exited: " + child.exitValue());
        try {
          HttpURLConnection connection = (HttpURLConnection) url.openConnection();
          connection.setConnectTimeout(200);
          connection.setReadTimeout(2000);
          try {
            if (connection.getResponseCode() == 200) {
              try (InputStream in = connection.getInputStream()) {
                in.transferTo(OutputStream.nullOutputStream());
              }
              successful = true;
              break;
            }
          } finally {
            connection.disconnect();
          }
        } catch (IOException notReady) {
          Thread.sleep(20);
        }
      }
      if (!successful) throw new IOException("CDS training never served a real route");
    } finally {
      child.destroy();
      if (!child.waitFor(15, TimeUnit.SECONDS)) {
        child.destroyForcibly();
        child.waitFor();
      }
      Files.deleteIfExists(fixture);
    }
    if (!Files.isRegularFile(archive) || Files.size(archive) == 0)
      throw new IOException("JVM did not produce a CDS archive");
    System.out.println("Trained class-data archive " + archive);
  }
}
