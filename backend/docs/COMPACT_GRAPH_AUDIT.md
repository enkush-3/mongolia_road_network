# Routing contract and migration audit

Audit of the working tree before the compact graph refactor (2026-11-27).

## HTTP contract

* `GET /` resolves the existing `index` view.
* `GET /path`: required double query parameters `start_lat`, `start_lon`, `end_lat`, `end_lon`.
* Optional parameters: `algo` (default `dijkstra`, comma-separated, or `all`), `mode`, `fclass`, `surface`, `bridge`, `tunnel`, `access`, `maxspeed`, `oneway`.
* Algorithm aliases: `astar`, `a*`, `dfs` select A*. Keys in responses retain the lowercased requested name. `all` orders Dijkstra, A*, BFS. Unknown single algorithm: 400; unknown entries in a list are skipped. Missing/unparseable required query parameters: 400. No snap or route: 404 with `error`.
* Each successful algorithm object contains `path`, `total_distance`, `distance`, `execution_time_ms`, `total_time`, `time`, `node_count`. The top level repeats the first successful algorithm's fields except `node_count`, and also contains objects keyed by algorithm.
* Preserve `path` as **objects `{lat,lng}`**, including user-clicked endpoints and any off-road connectors. Although the frontend also accepts coordinate arrays, changing to arrays would change the existing REST schema.
* Distance is meters, duration seconds, compute time milliseconds. Weighted algorithms minimize distance. Existing durations use mode constants: walk 1.39 m/s, bicycle 4.17, transit 6.94, other/all/car 11.11. Preserve this observable duration model; inferred per-road speed is retained separately.
* Existing `node_count` incorrectly counts output coordinates. The requested migration corrects it to settled/expanded road junction vertices, excluding the two synthetic endpoints and polyline reconstruction.

## Existing import and filter rules

* Allowed classes: motorway/trunk/primary/secondary/tertiary and their `_link` forms; unclassified, residential, service, living_street, unknown; track and track_grade1..5; pedestrian, footway, path, steps, cycleway.
* `access=no/private` roads are discarded at import time. Missing `fclass` is discarded. Null geometry is skipped. Coordinate identity was decimal degrees rounded to 7 places; new storage quantizes to E6 without merging distinct topology vertices.
* `oneway=f/yes/true/1` is forward only; `t` is reverse only. All other values (including `-1`, preserving the current rule) are bidirectional. Footway/pedestrian/path/steps/cycleway/living_street ignore oneway. The request's `oneway` is currently accepted but ignored; physical direction is always respected. `turn_restriction` is sent by the frontend but not bound/enforced by the backend. Do not silently invent turn restrictions.
* Walking excludes motorway classes, includes cycleway/steps/footway, trunk and trunk_link. Cycling excludes motorway/footway/pedestrian/steps, but includes path, trunk and trunk_link. Transit includes major roads, unclassified/residential/service/living_street, excludes tracks/unknown/paths. Driving includes tracks/unknown, excludes dedicated walking/cycling classes. `all` permits the entire imported graph.
* Existing aliases: walking/pedestrian/yvgan, cycling/bicycle/dugui, transit/bus/niitiin_teever, driving/car/mashin. Add walk/bike as non-breaking aliases requested by the verification matrix.
* Explicit `fclass` intersects mode classes. primary/secondary/tertiary/trunk/motorway also include their link classes; track includes all grades. Unknown class matches nothing.
* Surface uses case-insensitive substring match. For missing/empty surface, requests containing asphalt/paved/concrete infer every class except tracks and path; other surface requests infer tracks/path/unclassified. Preserve the existing substring behavior, including `unpaved` containing `paved`.
* bridge/tunnel=true require the imported boolean; false/absent add no restriction. Import considers literal `yes` true (Geofabrik `T` is not `yes` under the current implementation).
* Access filter accepts a null imported value or exact lowercased match. maxspeed is a minimum in km/h; unknown speed fails this filter, malformed query adds no filter. Imported numeric speed supports mph (x1.609344) and km/h.
* Filter-aware snapping accepts eligible outgoing edges for starts; incoming OR outgoing for destinations. If no eligible point exists anywhere, old code falls back to unfiltered snapping, then generally returns Path not found.

## Compact format choices

Filter attributes cannot all be dropped while preserving frontend filters. Keep compact class IDs, dictionary-coded surface/access, raw maxspeed, and two boolean flag bits as a versioned extension after the requested CSR and delta geometry layout. Names, OSM IDs, refs, codes, JTS objects and turn-restriction strings are discarded. The runtime has no GeoTools/JTS dependency. The spatial grid also stores one mode-mask byte per point/cell to skip ineligible buckets before inspecting edges.

Contraction preserves junctions, direction/attribute changes, and closed-loop anchors. Geometry vertices remain in the spatial index. A snapped middle-of-edge position connects through partial directed edges, never through a fictitious straight shortcut to a junction. Search includes only two virtual endpoints.

BFS operates on the contracted graph's unweighted edges as requested. It therefore minimizes junction-to-junction hops, rather than the number of original shape vertices. Weighted shortest-distance algorithms retain the distance objective; quantization/float storage can introduce sub-meter differences. These representation changes do not change API field names or frontend interaction contracts.

Performance targets are measured, not assumed: report process-to-ready, Spring startup, heap, process RSS, sample snapping percentiles, and route compute percentiles. A 256 MB Java heap is not the same thing as a 256 MB container limit. Cold downloads are reported separately from local-file startup.
