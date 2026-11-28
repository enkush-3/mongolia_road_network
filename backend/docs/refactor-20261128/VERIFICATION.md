# 2026-11-28 засварын баталгаажуулалт

Phase 5-аар CI нэмж, clean backend test болон frontend lint/build-ийг дахин ажиллуулсан. Lint/build одоо 0 error, 0 warning; [Phase 5 тайлан](PHASE5_REPORT.md)-аас эцсийн команд, файлын яг жагсаалтыг харна.

`PROJECT_CODE_REPORT_MN.md`-ийн аудитад үндэслэсэн дөрвөн үе шатны засвар. Энэ файл нь засварын дараах төлөвийг тэмдэглэнэ; 2026-11-27-ны тайланг түүхэн snapshot хэвээр хадгалсан.

## Хийгдсэн өөрчлөлт

- Frontend Nginx `80` порт сонсож, Compose `3000:80` mapping ашиглана. Nginx болон Vite `/path` хүсэлтийг backend руу proxy хийнэ. Production `VITE_API_URL` тохиргоо дэмжигдэнэ.
- `surface` бүтэн normalized token болон тодорхой paved/unpaved ангиллаар таарна. `unpaved` нь `paved`-д substring-аар таарахгүй. Bridge/tunnel импорт `yes`, `t`, `true`, `1` утгыг танина.
- `min_speed` нь km/h нэгжтэй raw хурдын доод босго; `maxspeed` хуучин alias хэвээр. Хоёул ирвэл хоосон биш `min_speed` давамгайлна. Parse болохгүй, non-finite, сөрөг болон float-д багтахгүй утгыг HTTP 400 болгосон.
- Ажилладаггүй oneway/turn restriction control, unused waypoints, `dfs` alias хасагдсан. Замын графт хадгалсан чиглэл үргэлж мөрдөгдөнө. CORS зөвшөөрөх origin-уудыг `CORS_ALLOWED_ORIGINS`-оор тохируулна.
- `useRouting` endpoint, filter, result, loading, error state-ийг нэг дор эзэмшинэ. Endpoint өөрчлөх, swap, Clear, filter/algorithm солих, шинэ хүсэлт эхлэх үед өмнөх хүсэлтийг abort хийж, request ID-аар оройтсон success/error/finally-г үл хэрэгсэнэ. GPS хариу мөн ID хамгаалалттай. Маркер чирэхэд sidebar карт болон map path хамт цэвэрлэгдэнэ.
- Frontend `features/map`, `features/routing` бүтэцтэй болсон. Runtime dependency нь React, React DOM, Leaflet, Lucide. Ашиглагддаггүй map dependency, Buttons, хуучин MVC controller/model, давхардсан raw runtime resource, `pipeline.md` хасагдсан. Java package-ийн `algorithm`, `controller` нэрийг жижиг үсэгт шилжүүлсэн.
- `47.8540, 106.7645` preset-ийн нэрийг «Буянт-Ухаа нисэх буудал» болгосон.

## Dataset ба алгоритмын хадгалалт

Offline preprocess-ийг `backend/shapefiles/gis_osm_roads_free_1.shp` дээр дахин ажиллуулсан. Runtime файл: `backend/data/road_graph.bin.gz`, хэмжээ **20,486,032 byte**.

```text
SHA-256 cff04ac1d48782f33f4c8d430b984111380070ffa37b6853c29ca2bcb157eff3
```

| Үзүүлэлт | Өмнө | Дахин хөрвүүлсний дараа |
| --- | ---: | ---: |
| Эх зангилаа / snap байрлал | 1,934,136 | 1,934,136 |
| Эх чиглэлт сегмент | 3,973,537 | 3,973,537 |
| Компакт зангилаа | 182,129 | 184,546 |
| Компакт чиглэлт ирмэг | 483,239 | 487,851 |
| Bridge flag-тай ирмэг | 0 | 2,469 |
| Tunnel flag-тай ирмэг | 0 | 280 |

Зөв flag-ууд нь contraction-ийн attribute boundary-г хадгалах тул компакт зангилаа/ирмэгийн тоо нэмэгдсэн. Дөрвөн preset дээр A* ба Dijkstra хоорондоо болон өмнөх binary-тай ижил зай өгсөн: **4,173.5; 14,199.5; 10,844.9; 224,812.1 m**.

BFS компакт ирмэгийн тоогоор зам сонгодог. Airport preset-ийн BFS зай шинэ boundary-тай холбоотойгоор 41,493.3 → 41,263.1 m болсон; бусад гурван preset хэвээр. BFS-ийг weighted shortest-distance алгоритм гэж үзэхгүй.

`CompactRoadGraph`, `SpatialGridIndex`, `SearchWorkspacePool`, `SearchWorkspace`, `SearchProblem` нь энэ засвар эхлэхийн өмнөх source backup-тай byte-for-byte ижил. A*, Dijkstra, BFS болон суурь Algorithm source нь package нэрээс бусдаар ижил. [Source харьцуулалт](core-preservation.json), [dataset ба preset харьцуулалт](dataset-comparison.json).

Runtime JAR дотор raw dataset, GeoTools/JTS/HSQLDB, offline BuildGraphTool, устгасан legacy class болон том үсэгтэй package үлдээгүйг ZIP entry-ээр шалгасан.

## Автомат шалгалт

| Шалгалт | Үр дүн |
| --- | --- |
| `mvn -q test` | 57 тэнцсэн; failure/error/skip 0 |
| `pnpm test` | 23 тэнцсэн |
| `pnpm lint` | Тэнцсэн |
| `pnpm build` | Тэнцсэн |
| `PLAYWRIGHT_CHANNEL=chrome pnpm test:browser` | 8 тэнцсэн |
| `pnpm install --frozen-lockfile --offline` | Тэнцсэн |
| `docker compose config -q` | Тэнцсэн |
| `git diff --check` | Тэнцсэн |

Тестүүд surface vocabulary/token, boolean импорт, invalid speed ба alias precedence, CORS, `dfs` rejection, request cancellation, оройтсон success/error/finally, unmount, A/B-ийн тусдаа state, оройтсон GPS, API response normalization, preset, manual coordinate validation, порт болон proxy тохиргоог хамарна.

Браузерын тест бодит Vite proxy + backend, гурван алгоритмын карт, visibility toggle, Leaflet marker drag, Clear, оройтсон HTTP response болон **320×568, 390×844, 767×1024, 768×1024, 1440×1000, 844×390** viewport-уудын drawer/map/mode control-ыг шалгасан. [Нэмэлт browser шалгалтын үр дүн](frontend-regression.json).

## RAM ба startup

Эцсийн source-оос executable runtime болон CDS archive-ийг дахин бэлтгээд Linux systemd user service / cgroup v2 дээр хэмжсэн. Нийт RAM хязгаар тус бүрт гурван startup, swap хязгаар 0. Dataset локал файлтай; сүлжээнээс татах хугацаа ороогүй.

| Нийт RAM хязгаар | JVM heap cap | Process → TCP | Process → анхны Compare All route | GC дараах heap | Cgroup peak |
| --- | --- | --- | --- | --- | --- |
| 512 MiB | 256 MiB | 981.9–1,292.8 ms | 1,024.0–1,370.1 ms | 92.05–92.09 MiB | 182.62–195.84 MiB |
| 256 MiB | 160 MiB | 908.6–986.5 ms | 958.9–1,045.3 ms | 92.08–92.09 MiB | 178.02–179.18 MiB |

Хоёр RAM хязгаар тус бүрт 32 algorithm/mode хүсэлт, дөрвөн preset, alias/error шалгалт, 8 client-ийн 40 concurrent хүсэлт тэнцсэн. Weighted алгоритмуудын зай болон route geometry хүчинтэйг шалгасан. [Бүрэн RAM/startup evidence](memory-verification.json), [512 MiB API matrix](api-verification-cds-512m.json), [256 MiB API matrix](api-verification-cds-256m.json).

Графын primitive array **46,449,468 byte**, grid **27,773,444 byte**, хоёр workspace **10,334,688 byte**. [Algorithm microbenchmark](microbenchmark.json), [snapping benchmark](snapping-benchmark.json). Эдгээр нь тухайн host-ийн хэмжилт бөгөөд бүх cold boot эсвэл өөр hardware дээрх хугацааны баталгаа биш.

## Баталгаажуулалтын хязгаар

- Docker daemon (`/var/run/docker.sock`) ажиллаагүй тул image build болон container startup-ийг ажиллуулж шалгаагүй. Compose syntax, портын нийцлийг шалгасан; дээрх RAM тест нь Docker image test биш.
- Phase 5-аар React/Leaflet-ийг тусдаа bundle болгосон; өмнөх chunk-size warning арилсан. Application 53.09 kB, Leaflet 148.82 kB, React 377.55 kB; default warning threshold хэвээр.
- Binary dataset болон raw shapefile нь `.gitignore`-д байдаг. Өөр орчинд шинэ binary-г хуулж байрлуулах эсвэл offline preprocess-ийг дахин ажиллуулах шаардлагатай.
