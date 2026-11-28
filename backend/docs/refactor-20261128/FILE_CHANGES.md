# Phase 1–5 файлын өөрчлөлтийн яг жагсаалт

Workspace: `/home/enkush-3/Desktop/Git/mongolia_road_network`.

Суурь: Phase 1 эхлэхийн өмнөх 2026-11-28-ны source snapshot. Backup-д ороогүй таван raw resource-ийн устгалтыг Git HEAD-тай тулгасан. Өмнө нь байсан compact engine, script, түүхэн тайлангуудыг шинээр бүтээсэн гэж тооцоогүй. Шинэ evidence файлуудыг оруулсан. `Map.css` нь өмнө нь untracked байсан устгасан файл.

**21 устгасан, 9 шилжүүлсэн, 44 үүсгэсэн, 19 өөрчилсөн source/config/evidence файл.** Runtime binary дахин үүсгэсэн үйлдлийг тусад нь доор тэмдэглэв.

## Устгасан

- `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/controller/HomeController.java`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/model/Edge.java`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/model/Node.java`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/model/Response.java`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/resources/data/gis_osm_roads_free_1.cpg`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/resources/data/gis_osm_roads_free_1.dbf`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/resources/data/gis_osm_roads_free_1.prj`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/resources/data/gis_osm_roads_free_1.shp`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/resources/data/gis_osm_roads_free_1.shx`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/Controller/HomeControllerTest.java`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/model/EdgeTest.java`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/model/NodeTest.java`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/api/Waypoints.tsx`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/MapComponent/Map.css`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/MapComponent/map.tsx`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/SideBar/Sidebar.css`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/SideBar/sidebar.tsx`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/shared/Buttons.tsx`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/pages/Home/Home.css`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/pages/Home/Home.tsx`
- `/home/enkush-3/Desktop/Git/mongolia_road_network/pipeline.md`

## Шилжүүлсэн

| Өмнөх зам | Шинэ зам |
| --- | --- |
| `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/Algorithm/AStarAlgorithm.java` | [backend/src/main/java/algorithm/mongolia_road_network/service/algorithm/AStarAlgorithm.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/algorithm/AStarAlgorithm.java) |
| `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/Algorithm/Algorithm.java` | [backend/src/main/java/algorithm/mongolia_road_network/service/algorithm/Algorithm.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/algorithm/Algorithm.java) |
| `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/Algorithm/BreadthFirstSearchAlgorithm.java` | [backend/src/main/java/algorithm/mongolia_road_network/service/algorithm/BreadthFirstSearchAlgorithm.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/algorithm/BreadthFirstSearchAlgorithm.java) |
| `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/Algorithm/DijkstraAlgorithm.java` | [backend/src/main/java/algorithm/mongolia_road_network/service/algorithm/DijkstraAlgorithm.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/algorithm/DijkstraAlgorithm.java) |
| `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/Controller/PathControllerTest.java` | [backend/src/test/java/algorithm/mongolia_road_network/controller/PathControllerTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/controller/PathControllerTest.java) |
| `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/service/Algorithm/AStarAlgorithmTests.java` | [backend/src/test/java/algorithm/mongolia_road_network/service/algorithm/AStarAlgorithmTests.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/service/algorithm/AStarAlgorithmTests.java) |
| `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/service/Algorithm/AlgorithmTests.java` | [backend/src/test/java/algorithm/mongolia_road_network/service/algorithm/AlgorithmTests.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/service/algorithm/AlgorithmTests.java) |
| `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/service/Algorithm/BreadthFirstSearchAlgorithmTest.java` | [backend/src/test/java/algorithm/mongolia_road_network/service/algorithm/BreadthFirstSearchAlgorithmTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/service/algorithm/BreadthFirstSearchAlgorithmTest.java) |
| `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/service/Algorithm/DijkstraAlgorithmTest.java` | [backend/src/test/java/algorithm/mongolia_road_network/service/algorithm/DijkstraAlgorithmTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/service/algorithm/DijkstraAlgorithmTest.java) |

## Үүсгэсэн

- [.github/workflows/ci.yml](/home/enkush-3/Desktop/Git/mongolia_road_network/.github/workflows/ci.yml)
- [backend/docs/refactor-20261128/FILE_CHANGES.md](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/FILE_CHANGES.md)
- [backend/docs/refactor-20261128/PHASE5_REPORT.md](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/PHASE5_REPORT.md)
- [backend/docs/refactor-20261128/VERIFICATION.md](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/VERIFICATION.md)
- [backend/docs/refactor-20261128/api-verification-cds-256m.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/api-verification-cds-256m.json)
- [backend/docs/refactor-20261128/api-verification-cds-512m.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/api-verification-cds-512m.json)
- [backend/docs/refactor-20261128/core-preservation.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/core-preservation.json)
- [backend/docs/refactor-20261128/dataset-comparison.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/dataset-comparison.json)
- [backend/docs/refactor-20261128/file-changes.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/file-changes.json)
- [backend/docs/refactor-20261128/frontend-regression.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/frontend-regression.json)
- [backend/docs/refactor-20261128/memory-verification.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/memory-verification.json)
- [backend/docs/refactor-20261128/microbenchmark.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/microbenchmark.json)
- [backend/docs/refactor-20261128/phase5-verification.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/phase5-verification.json)
- [backend/docs/refactor-20261128/snapping-benchmark.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/snapping-benchmark.json)
- [backend/docs/refactor-20261128/verification-summary.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/verification-summary.json)
- [backend/src/main/java/algorithm/mongolia_road_network/config/WebConfiguration.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/config/WebConfiguration.java)
- [backend/src/test/java/algorithm/mongolia_road_network/controller/CorsConfigurationTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/controller/CorsConfigurationTest.java)
- [backend/src/test/java/algorithm/mongolia_road_network/graph/RouteFilterTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/graph/RouteFilterTest.java)
- [frontend/deployment-config.test.ts](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/deployment-config.test.ts)
- [frontend/e2e/routing.spec.ts](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/e2e/routing.spec.ts)
- [frontend/nginx.conf](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/nginx.conf)
- [frontend/playwright.config.ts](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/playwright.config.ts)
- [frontend/src/features/map/components/MapView.css](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/map/components/MapView.css)
- [frontend/src/features/map/components/MapView.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/map/components/MapView.tsx)
- [frontend/src/features/map/hooks/useLeafletMap.ts](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/map/hooks/useLeafletMap.ts)
- [frontend/src/features/map/mapLayers.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/map/mapLayers.tsx)
- [frontend/src/features/routing/api/routingApi.test.ts](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/routing/api/routingApi.test.ts)
- [frontend/src/features/routing/api/routingApi.ts](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/routing/api/routingApi.ts)
- [frontend/src/features/routing/components/EndpointFields.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/routing/components/EndpointFields.tsx)
- [frontend/src/features/routing/components/FilterPanel.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/routing/components/FilterPanel.tsx)
- [frontend/src/features/routing/components/ManualCoordDialog.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/routing/components/ManualCoordDialog.tsx)
- [frontend/src/features/routing/components/RouteResults.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/routing/components/RouteResults.tsx)
- [frontend/src/features/routing/components/RoutingPanel.css](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/routing/components/RoutingPanel.css)
- [frontend/src/features/routing/components/RoutingPanel.test.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/routing/components/RoutingPanel.test.tsx)
- [frontend/src/features/routing/components/RoutingPanel.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/routing/components/RoutingPanel.tsx)
- [frontend/src/features/routing/components/TravelModeSelector.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/routing/components/TravelModeSelector.tsx)
- [frontend/src/features/routing/constants.ts](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/routing/constants.ts)
- [frontend/src/features/routing/hooks/useRouting.test.ts](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/routing/hooks/useRouting.test.ts)
- [frontend/src/features/routing/hooks/useRouting.ts](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/routing/hooks/useRouting.ts)
- [frontend/src/features/routing/types.ts](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/features/routing/types.ts)
- [frontend/src/index.css](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/index.css)
- [frontend/src/test/deferred.ts](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/test/deferred.ts)
- [frontend/src/test/setup.ts](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/test/setup.ts)
- [frontend/vitest.config.ts](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/vitest.config.ts)

## Өөрчилсөн

- [.gitignore](/home/enkush-3/Desktop/Git/mongolia_road_network/.gitignore)
- [README.md](/home/enkush-3/Desktop/Git/mongolia_road_network/README.md)
- [backend/scripts/verify_api.py](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/scripts/verify_api.py)
- [backend/scripts/verify_memory.py](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/scripts/verify_memory.py)
- [backend/src/main/java/algorithm/mongolia_road_network/controller/PathController.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/controller/PathController.java)
- [backend/src/main/java/algorithm/mongolia_road_network/graph/RoadRules.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/RoadRules.java)
- [backend/src/main/java/algorithm/mongolia_road_network/graph/RouteFilter.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/RouteFilter.java)
- [backend/src/main/java/algorithm/mongolia_road_network/graph/RoutingEngine.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/RoutingEngine.java)
- [backend/src/main/resources/application.properties](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/resources/application.properties)
- [backend/src/preprocess/java/algorithm/mongolia_road_network/tools/BuildGraphTool.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/preprocess/java/algorithm/mongolia_road_network/tools/BuildGraphTool.java)
- [backend/src/test/java/algorithm/mongolia_road_network/graph/WorkspaceAndRulesTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/graph/WorkspaceAndRulesTest.java)
- [backend/src/test/java/algorithm/mongolia_road_network/service/GraphServiceTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/service/GraphServiceTest.java)
- [docker-compose.yaml](/home/enkush-3/Desktop/Git/mongolia_road_network/docker-compose.yaml)
- [frontend/Dockerfile](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/Dockerfile)
- [frontend/README.md](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/README.md)
- [frontend/package.json](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/package.json)
- [frontend/pnpm-lock.yaml](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/pnpm-lock.yaml)
- [frontend/src/App.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/App.tsx)
- [frontend/vite.config.ts](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/vite.config.ts)

## Runtime өгөгдөл

Дахин үүсгэсэн: `/home/enkush-3/Desktop/Git/mongolia_road_network/backend/data/road_graph.bin.gz`. 20,486,032 byte; SHA-256 `cff04ac1d48782f33f4c8d430b984111380070ffa37b6853c29ca2bcb157eff3`. Binary болон raw shapefile нь Git-д нэмэгдээгүй.

Machine-readable жагсаалт: [file-changes.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/file-changes.json).
