# Compact road graph

`BuildGraphTool` is compiled only with Maven profile `preprocess`. Its GeoTools feature iterator streams the Shapefile once. Original coordinate identity remains rounded E7, while stored coordinates are E6, so quantization does not merge unrelated road topology.

## Offline contraction

The build-only `CompactGraphBuilder` uses primitive segment buffers and temporary coordinate/attribute dictionaries. It builds undirected incident CSR, then retains vertices with degree other than two, any filter/speed/class change, incompatible directed flows, and one anchor in every otherwise degree-two cycle. Traversal consumes each physical segment once. Each valid direction receives a directed CSR edge; reverse edges have their exact reverse curve and a paired-edge ID. Per-segment distances are summed, not replaced with straight-line junction distances.

All original shape vertices remain in the snapping grid: retained junctions plus one copy of each physical chain's intermediate vertices. Paired reverse geometry is not indexed twice. Runtime never creates a map/list of edge objects or JTS geometry.

## Version 1 on-disk format

All numeric values are big-endian inside one GZIP stream. Counts and indices are signed int32; E6 coordinates fit signed int32. A writer uses a sibling temp file and rename. GZIP CRC and the complete payload are checked before publishing downloaded data.

1. ASCII `MRNG` (four bytes), int32 version `1`, int32 node count N, edge count M, intermediate geometry count P.
2. int32 `nodeLatE6[N]`, `nodeLonE6[N]`, `head[N+1]`.
3. int32 `edgeTo[M]`, float32 `edgeDistM[M]`, uint8 inferred `edgeSpeedKmh[M]`, uint8 `edgeModeMask[M]`, int32 `edgeGeomStart[M+1]`.
4. int32 delta streams `geomLatE6[P]`, `geomLonE6[P]`. Each stream uses a running previous value starting at zero; runtime reconstructs absolute E6 coordinates in place.
5. Required extension ASCII `FILT`, int32 original vertex/edge counts, float64 conservative longitude cosine, float64 calibrated heuristic scale.
6. uint8 class IDs and bridge/tunnel flag bits, float32 raw maxspeed (NaN = missing), uint16 surface/access dictionary IDs, int32 paired reverse edge IDs (-1 = no reverse).
7. Two dictionaries: int32 size, Java DataOutput UTF strings for IDs 1..size-1. ID 0 represents null. Empty strings retain their own nonzero ID.

Classes follow `RoadRules.CLASSES`. Mode bits are car=1, bike=2, walk=4, transit=8. Flag bits are bridge=1 and tunnel=2. Raw maxspeed is kept separately from inferred uint8 speed so the legacy minimum-speed filter still rejects missing speed. Class, surface, access and flag metadata are necessary for existing API filters; names/OSM IDs/refs/raw geometries/turn-restriction strings are absent.

The loader validates magic/version, bounded dimensions and heap budget, monotone offsets, E6 bounds, destinations, finite/nonnegative lengths, mode masks, dictionary references, paired-edge topology, and GZIP integrity. The application has no fallback to a raw Shapefile load.

## Runtime ownership and snapping

`CompactRoadGraph` owns private primitive arrays and exposes scalar accessors. Derived incoming CSR supports destination snapping without object adjacency lists. `SpatialGridIndex` stores dense cell heads (normally 0.01 degrees), one int reference per original vertex, and byte mode masks per cell/point to skip ineligible candidates. Cell size grows if needed to cap dense heads at four million cells. Expanding rings terminate only after a lower bound proves outside cells cannot improve the best candidate. Distances use a local cosine-scaled planar metric for nearest-vertex comparisons.

A geometry snap keeps its directed edge and curve position. The routing problem has at most two virtual vertices: source and sink. Partial-edge connections respect direction and filters. A direct source-to-sink connection is offered only for correctly ordered points on the same permitted physical chain. Other routes must use the real junction graph. Reconstruction slices intermediate geometry at snapped positions, including reverse traversal, and preserves the original clicked endpoint connector behavior. Partial lengths are apportioned according to quantized curve length; the full contracted edge retains its original summed length.

## Searches and concurrency

A configurable pool defaults to two workspaces and permits 1..4. Each workspace uses 28 bytes per search vertex: distance, parents, stamp, heap position, heap node and heap priority arrays. Heap-node storage doubles as BFS's circular queue. Stamps reset in O(1); a one-time full clear handles integer wraparound safely. No allocations occur in the relaxation loop.

A*/Dijkstra retain the existing shortest-distance objective. A* uses a fixed-cosine equirectangular norm, with its scale calibrated at build time against **every** contracted edge. Triangle inequality then makes it a consistent lower bound despite coordinate quantization, rather than assuming a local approximation is globally admissible. Goal estimates account for possible directed partial-edge target connections. No trigonometry occurs inside relaxation. Dividing by maximum speed would apply to a shortest-time objective; this API's objective remains distance for compatibility.

The nanosecond timer covers only the search, excluding snapping, workspace wait, stamp setup, polyline reconstruction and JSON serialization. Node count excludes the two virtual vertices. All reconstruction/DTO allocations happen after the timed search. Compare All uses bounded workspace borrowing, with no unbounded executor queue. Tomcat accepts at most eight concurrent request workers.

## Startup

Dataset loading starts after environment/configuration resolution and runs alongside Spring initialization. Every graph/index/pool bean joins the same future before serving requests. Tests that do not invoke the main method use a BeanFactoryPostProcessor fallback. Failed graph validation fails startup; no lazy first-request graph load is used.

`RuntimeTools` extracts application/library jars and trains CDS using a tiny synthetic graph in the final runtime JVM. It does not reread the source dataset and is not included in application code. The CDS archive must be regenerated when application jars or JVM change. The Dockerfile trains it inside the final JRE Alpine stage. `prepare_runtime.sh` provides the same workflow locally.

[Oracle Java 21 CDS documentation](https://docs.oracle.com/en/java/javase/21/vm/class-data-sharing.html) describes class archive use; Spring also documents the [startup benefit of extracted application jars](https://docs.spring.io/spring-boot/reference/packaging/efficient.html). This repository retains Spring Boot 2.7.5 and implements its own build helper instead of using newer Boot jarmode commands.
