# Performance verification — 2026-11-27

Measured locally on the existing Mongolia road dataset, using Java 21.0.13.1 and the same host. All MiB values use 1,048,576 bytes; MB values below are decimal. Timings are observations, not hardware-independent guarantees.

## Before / after

| Metric | Before | After |
|---|---:|---:|
| Dataset on disk | 62.77 MB raw bundle | 20.43 MB GZIP graph |
| Routing vertices | 1,934,136 | 182,129 |
| Directed edges | 3,973,537 | 483,239 |
| Indexed snap vertices | 1,934,136 | 1,934,136 |
| Application startup (Spring log) | 23,792 ms | 1536–1765 ms with prepared CDS runtime |
| Heap used after full GC | 1267.4 MiB | 91.8–91.8 MiB at readiness |
| Executable application JAR | 61.90 MB | 17.69 MB |

The extracted runtime also has a JVM-specific CDS archive (31.25 MiB). This is a build artifact, separate from the dataset. Primitive storage: graph 44.16 MiB, grid 26.49 MiB, two workspaces 9.73 MiB. The runtime grid contains every original shape vertex; contraction does not remove snapping positions.

## Real memory limits and readiness

Limits were enforced with kernel cgroup v2 via transient systemd user services, with MemorySwapMax=0. Docker Engine is unavailable on this machine, so these are **not** claims of a built/tested Docker image. The Dockerfile uses the same extracted/CDS runtime workflow, trained on its own final JVM.

| Hard memory limit | Heap cap | TCP ready range | First real Compare All response range | Max cgroup memory | Max process RSS |
|---|---:|---:|---:|---:|---:|
| 512 MiB, no swap | 256 MiB | 1838–2067 ms | 1922–2203 ms | 185.6 MiB | 210.0 MiB |
| 256 MiB, no swap | 160 MiB | 1837–1921 ms | 1927–2011 ms | 182.5 MiB | 207.1 MiB |

**Startup target:** the Spring startup timer is below 2 seconds in these final runs; process-to-TCP is close to the limit and some runs exceed 2 seconds. The strict requirement that every cold boot or first HTTP response finish below 2 seconds is **not established**. Reported process times include JVM launch and systemd dispatch; the local dataset and class archive were filesystem-cached. Cold network bootstrap is additional. Readiness never hides graph/index/workspace loading behind the first request.

A heap cap is not a process/container cap. Use -Xmx160m for a 256 MiB hard limit; the required -Xmx256m configuration was verified under 512 MiB. C1-only compilation, two JVM ergonomic processors, Serial GC and compact free-heap ratios keep native/JIT memory bounded. JAVA_OPTS can be overridden for other CPU/memory tradeoffs.

## Compute latency

Sample: (47.921,106.918) → (47.925,106.930), all road types. Before: median of three warmed API samples. After: 100 warmed standalone search samples. The new timer excludes snapping, workspace wait, reconstruction and JSON; the legacy timer included its algorithm's path reconstruction, so this is not a controlled end-to-end speedup claim.

| Algorithm | Before median | After median | After p95 | Distance | Expanded real road vertices |
|---|---:|---:|---:|---:|---:|
| astar | 0.78 ms | 0.11 ms | 0.21 ms | 1243.1 m | 334 |
| dijkstra | 3.87 ms | 0.55 ms | 0.68 ms | 1243.1 m | 1410 |
| bfs | 2.21 ms | 0.30 ms | 0.40 ms | 1247.1 m | 2144 |

A*/Dijkstra keep the shortest-distance objective and match the old 1243.1 m sample. BFS now minimizes hops on contracted junction edges; its valid route may differ from the old raw-vertex BFS. Duration preserves the legacy travel-mode constants. node_count now counts expanded real graph vertices, not output coordinates or the two synthetic endpoints.

## Snapping by travel mode

Seed 20261127; 1,000 retained-junction neighborhoods nationwide, each perturbed within approximately 33 m; 500 warm-up and 2,000 measured calls per mode. This is a reproducible representative sample, not a worst-case bound for remote clicks or highly restrictive attribute filters.

| Mode | p50 | p95 | p99 |
|---|---:|---:|---:|
| all | 0.010438 ms | 0.045250 ms | 0.172328 ms |
| walk | 0.008843 ms | 0.036911 ms | 0.129991 ms |
| bike | 0.007787 ms | 0.032889 ms | 0.122373 ms |
| transit | 0.008802 ms | 0.044541 ms | 0.136230 ms |
| car | 0.009174 ms | 0.041797 ms | 0.134244 ms |

All five modes meet the <0.2 ms target at p99 in this sample. The grid caches mode eligibility in one byte per cell/point before the full filter checks.

## Validation

* 55 Maven tests passed: binary round-trip/corruption, contraction, cycles, attribute/direction changes, same-edge and reverse snapping, E6 topology isolation, heap decrease-key, circular queue/stamp overflow, randomized A* consistency vs Dijkstra, pooled concurrency, HTTP contract and atomic/redirected dataset bootstrap.
* Each hard-limit configuration passed 32 algorithm/mode/alias requests, all four frontend presets, error/alias behavior, and 40 concurrent Compare All requests with eight clients. The two-workspace pool bounds search memory.
* Frontend browser regression passed at six viewport sizes: drawer/map sizing, presets, manual coordinates, swap, all modes/algorithms, visibility toggles, marker dragging, geolocation, clearing and loaded tile coverage. Axe scans reported zero violations. Evidence: frontend-regression.json.
* The local prepared backend is served on port 5000; the frontend continues on 5173.
* Runtime JAR inspection confirms no GeoTools/JTS/HSQLDB libraries, source Shapefiles, or BuildGraphTool.

## Reproduce

From backend/:

```sh
mvn clean package
./scripts/prepare_runtime.sh
./scripts/run_backend.sh
python3 scripts/verify_api.py
python3 scripts/verify_memory.py
mvn test-compile
java -Xmx256m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -cp target/classes:target/test-classes algorithm.mongolia_road_network.graph.CompactGraphBenchmark data/road_graph.bin.gz
java -Xmx256m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -cp target/classes:target/test-classes algorithm.mongolia_road_network.graph.ModeSnapBenchmark data/road_graph.bin.gz
```

Evidence: performance-baseline.json, microbenchmark.json, snapping-benchmark.json, memory-verification-final.json, api-verification-cds-256m.json, api-verification-cds-512m.json. Binary SHA-256: cf69e8e86c0d86a799434ba1d5e69638ea418fc4b0ebed2ea5dd555a81c54c70.

The binary is intentionally gitignored; it exists at backend/data/road_graph.bin.gz and is reproducible using the documented preprocessing profile.
