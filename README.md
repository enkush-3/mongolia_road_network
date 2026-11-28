# Mongolia Road Network

Монголын замын сүлжээн дээр A*, Dijkstra, BFS алгоритмаар маршрут тооцоолж, React + Leaflet газрын зурагт харуулах апп.

Backend нь Java 21 / Spring Boot 2.7.5. Shapefile-ийг **offline нэг удаа** боловсруулж, runtime дээр GeoTools/JTS-гүй компакт CSR граф уншина. Frontend: React 19, TypeScript, Vite, Leaflet.

## Ажиллуулах

Java 21, Maven 3.8+, Node.js 24+, pnpm 11.2.2 шаардлагатай. Java кодыг одоогийн Spring Framework-ийн class scanner-т нийцүүлэн Java 17 bytecode болгон compile хийдэг; runtime нь Java 21.

### 1. Dataset бэлтгэх

Дараах файлуудыг `backend/shapefiles/` хавтаст хамт байрлуулна:

- `gis_osm_roads_free_1.shp`
- `gis_osm_roads_free_1.dbf`
- `gis_osm_roads_free_1.shx`
- `gis_osm_roads_free_1.prj`
- `gis_osm_roads_free_1.cpg`

Төслийн үндсэн хавтаснаас:

```bash
cd backend
MAVEN_OPTS="-Xmx1024m" mvn -Ppreprocess -DskipTests compile exec:java \
  -Dexec.args="shapefiles/gis_osm_roads_free_1.shp data/road_graph.bin.gz"
```

Энэ build-only profile GeoTools-ийг ашиглана. Offline хөрвүүлэлтэд ойролцоогоор 1 GB heap боломжтой орчин ашиглана. **Runtime контейнерт Shapefile болон GeoTools хэрэггүй.**

Гаралт нь `backend/data/road_graph.bin.gz`. Баталгаажуулсан compact binary-г cloud build-д зориулан Git-д хадгална; raw dataset-ийг `.gitignore`-д оруулсан. Өгөгдөл шинэчлэгдэхэд дахин хөрвүүлнэ. App JAR-д raw dataset багцлагдахгүй.

Bridge/tunnel нь `yes`, `t`, `true`, `1` утгыг том жижиг үсгээс үл хамааран танина. 2026-11-28-ны засварын дараах binary: **184,214 зангилаа, 487,002 чиглэлт ирмэг**, эх 1,930,247 snap байрлалтай (`unknown` замыг хассан). Хуучин cache байвал шинэ binary-гаар солино; байгаа cache-ийг URL-аас автоматаар дахин татахгүй.

### 2. Backend

Өөрчлөлтийн дараа build, class-data archive бэлтгэх:

```bash
# backend/ хавтсанд
./scripts/prepare_runtime.sh
./scripts/run_backend.sh
```

API: `http://localhost:5000`.

Скрипт executable JAR-ийг library JAR-уудаас салгаж, тухайн JVM болон app хувилбарт зориулсан **CDS archive** бэлтгэнэ. Архивын training run жижиг хиймэл граф ашигладаг; бодит Shapefile-ийг дахин уншихгүй. App/JDK өөрчлөгдвөл runtime-ийг дахин бэлтгэнэ. Граф, индекс, workspace-ууд бүгд бэлэн болсны дараа HTTP сервер ажиллаж эхэлнэ.

CDS-гүй энгийн ажиллуулах хувилбар:

```bash
mvn clean package
java -Xms64m -Xmx256m -XX:+UseSerialGC -XX:+CompactStrings \
  -jar target/BiyDaalt_1_1-0.0.1-SNAPSHOT.jar
```

256 MiB **нийт RAM** хязгаарт heap-ийг 160 MiB болгоно:

```bash
JAVA_OPTS="-Xms64m -Xmx160m -XX:+UseSerialGC -XX:+CompactStrings -XX:TieredStopAtLevel=1 -XX:MinHeapFreeRatio=10 -XX:MaxHeapFreeRatio=20 -XX:ActiveProcessorCount=2 -Dspring.backgroundpreinitializer.ignore=true" \
  ./scripts/run_backend.sh
```

512 MiB контейнерт default `-Xmx256m` тохиргоо хэрэглэнэ. JVM heap болон нийт process/container memory нь өөр хэмжигдэхүүн.

### 3. Frontend

Төслийн үндсэн хавтаснаас, өөр terminal-д:

```bash
cd frontend
pnpm install --frozen-lockfile
pnpm dev --host 127.0.0.1 --port 5173
```

[http://localhost:5173](http://localhost:5173) нээнэ. Dev үед `/path` хүсэлтийг Vite backend руу proxy хийнэ; proxy target нь `VITE_API_URL` эсвэл `http://localhost:5000`. Production build-д `VITE_API_URL` өгвөл тэр API руу, өгөөгүй бол same-origin `/path` руу холбогдоно. Compose-ийн Nginx нь `/path`-г backend руу дамжуулна.

### Docker

Эхлээд dataset-ийг бэлтгэсний дараа төслийн үндсэн хавтаст:

```bash
docker compose up --build -d
docker compose logs -f backend
```

Frontend: `http://localhost:3000`; API: `http://localhost:5000`. Backend default RAM limit 512 MiB. Docker build CDS archive-ийг **runtime image-ийн JVM дээр** бэлтгэдэг. `backend/data` нь binary cache-ийн persistent mount.

Frontend Nginx container-ийн порт **80**, Compose mapping **3000:80**. `docker compose config -q` тохиргоог шалгана. Docker daemon ажиллаагүй орчинд image build-ийн баталгаа өгөхгүй; доорх cgroup хэмжилт Docker image test биш.

## Vercel deploy

Root `vercel.json` нь Beta Vercel Services ашиглана: Vite frontend, Java 21 container backend. `/path` нь backend руу, бусад хүсэлт frontend руу орно. Project root нь repository root; Node.js 24 сонгоно. Project-ийн production/preview environment-д `PORT=80` өгнө; локал backend default 5000 хэвээр. `VITE_API_URL` өгөх шаардлагагүй, frontend same-origin `/path` ашиглана. Баталгаажуулсан `backend/data/road_graph.bin.gz` нь Git-д хадгалагдаж, backend image-д багтана.

Домэйн: `direction.enkush.site`. Domain тохиргооноос буцаасан CNAME target-ийг authoritative DNS provider дээр `direction` host-д тавина. Vercel DNS руу бүх nameserver-ийг солих шаардлагагүй.

## Dataset автоматаар татах

```properties
app.dataset.path=${DATASET_PATH:backend/data/road_graph.bin.gz}
app.dataset.url=${DATASET_URL:}
app.routing.workspaces=${ROUTING_WORKSPACES:2}
app.cors.allowed-origins=${CORS_ALLOWED_ORIGINS:http://localhost:5173,http://localhost:3000}
```

Локал файл байхгүй үед `DATASET_URL` өгөгдсөн бол татна. GitHub Releases-ийн 302 redirect дэмжинэ. Түр файлд татаж, binary header/array bounds/GZIP checksum-ийг шалгасны дараа atomic rename хийнэ. Бэлэн cache-ийг дахин татахгүй. URL байхгүй, файл олдохгүй бол BuildGraphTool ажиллуулах тухай тодорхой алдаа өгнө.

```bash
DATASET_URL="https://your-host.example/road_graph.bin.gz" ./backend/scripts/run_backend.sh
# Docker Compose нь DATASET_URL environment variable-ийг backend рүү дамжуулна.
```

Dataset татах хугацаа нь локал файлтай startup хэмжилтэд орохгүй. `DATASET_PATH`-аар cache файлын байршлыг өөрчилж болно.

## API

```text
GET /path?start_lat=47.921&start_lon=106.918&end_lat=47.925&end_lon=106.930&algo=all&mode=walking
```

- Заавал: `start_lat`, `start_lon`, `end_lat`, `end_lon`.
- `algo`: `dijkstra` (default), `astar`, `bfs`, `all`, эсвэл таслалаар тусгаарласан нэрс. `a*` alias хэвээр; төөрөгдүүлдэг `dfs` alias хасагдсан тул 400 хариу өгнө.
- `mode`: `all`, `walking`/`walk`, `cycling`/`bike`, `transit`, `driving`/`car`; хуучин Mongolian/English alias-ууд хэвээр.
- `walking` нь зөвхөн `footway`, `pedestrian`, `path`, `steps` ангиллын сүлжээгээр явна. Авто зам болон `cycleway`-ийг явган зам гэж таамаглахгүй; явган сүлжээ тасарсан бол авто зам руу fallback хийхгүй, 404 өгнө. Сонгосон цэгээс явган сүлжээний ойр node хүртэлх зөрүүг тусад нь харуулна; явган горимд тэр зөрүүг шулуун зам болгон зурахгүй. Mode bit-ийн шинэ binary-г offline preprocess-оор дахин үүсгэсэн; runtime шүүлтүүр нь хуучин binary-ийн өргөн WALK bit-ийг мөн хязгаарлана.
- Шүүлтүүр: `fclass`, `surface`, `bridge`, `tunnel`, `access`, `min_speed`.
- `min_speed` нь **km/h нэгжтэй raw хурдын доод босго**. Хуучин `maxspeed` нь ижил утгатай alias; хоёул ирвэл хоосон биш `min_speed` давамгайлна. NaN, Infinity, сөрөг болон parse болохгүй утга 400; missing raw speed босгыг давахгүй. Энэ нь ETA хурдыг өөрчлөхгүй.
- `surface` нь normalized бүтэн token тааруулна. `paved` нь asphalt/concrete/paving_stones зэрэг тодорхой хучилтын бүлэг; `unpaved` нь gravel/dirt/ground зэрэг өөр бүлэг. `unpaved` нь `paved`-д substring-аар таарахгүй. Raw surface байхгүй үед танигдсан paved/unpaved ангиллыг замын төрлөөс таамагладаг.
- Замын импортод хадгалсан чиглэлийг үргэлж мөрдөнө. UI-ийн ажилладаггүй oneway/turn restriction control болон unused waypoints field хасагдсан; хуучин query параметрүүдийг backend тэвчинэ.
- CORS-ийг `CORS_ALLOWED_ORIGINS`-оор таслалаар жагсаан тохируулна. Default нь зөвхөн `http://localhost:5173,http://localhost:3000`.

Nested алгоритмын хариу:

```json
{
  "astar": {
    "path": [{"lat":47.921,"lng":106.918},{"lat":47.925,"lng":106.930}],
    "total_distance": 1243.1,
    "distance": 1243.1,
    "execution_time_ms": 0.11,
    "total_time": 111.9,
    "time": 111.9,
    "node_count": 334
  }
}
```

Энэ нь талбаруудын жишээ; бодит polyline бүх муруй координатыг агуулна. Top level дээр анхны амжилттай алгоритмын `path`, зай, хугацаа, compute time давхар ирдэг. Polyline нь өмнөх schema болох `{lat,lng}` объектуудаа хадгална. Зай метр, хугацаа секунд, compute time миллисекунд.

Маршрутын зайг weighted алгоритмууд багасгана. Зорчих хугацаа өмнөх mode-specific хурдны загварыг хадгална: явган 1.39 m/s, дугуй 4.17, автобус 6.94, бусад 11.11. `node_count` нь одоо polyline point count биш, бодит хайлтаар expanded хийсэн графын оройн тоо; хоёр synthetic endpoint орохгүй.

**BFS-ийн тайлбар:** BFS шахсан графын ирмэгийн тоогоор богино зам олно. Анхны shape vertex-ийн hop count-оос ялгаатай тул өмнөх BFS polyline/зай өөр байж болно. A*/Dijkstra-ийн distance objective хэвээр; E6/float хадгалалтаас жижиг тоон зөрүү гарч болно.

## Зорчих төрөл, явган шилжилт ба зураглал

- Машины горим `unknown` ангиллыг ашиглахгүй. Дугуйн горим `motorway`, `motorway_link`, `trunk`, `trunk_link`, `unknown` ангиллыг хасна. Энэ нь тусгай зорчих эрхийн мэдээлэлгүй одоогийн dataset-д хэрэглэж буй болгоомжтой бодлого; хуулийн зөвшөөрлийг батлахгүй.
- `living_street` болон `cycleway` дээр импортын нэг чиглэлийг мөрдөнө. `F/yes/true/1` урагш, `T/-1/reverse` урвуу, `B` хоёр чиглэл. Явган ангиллуудыг хоёр чиглэлтэй импортолно.
- Машин/дугуй/автобусны цэгээс илүү ойр явган node байвал холбогдсон явган сүлжээгээр үндсэн замын шилжилтийн node хайна. Эхлэлд явган → үндсэн горим, төгсгөлд үндсэн горим → явган хэсэг байж болно. Шилжилтийн node нь тухайн аяллын үндсэн замаар хүрч болох эсэхийг чиглэлийг нь дагуулан шалгана.
- Тогтсон метрийн босго хэрэглээгүй. Холбогдсон явган хэсэггүй бол үндсэн замын ойр node дээр дуусгана; сонгосон цэг хүртэлх зөрүүг `start_gap_m`, `end_gap_m`-ээр харуулна. Тэр зөрүүг зам гэж зохиож зурахгүй. Явган горим мөн бодит сүлжээний эхлэл/төгсгөлийн node дээр зогсоно.
- Шинэ `segments` массивын leg бүр `mode`, `path`, `distance`, `duration`, `mapped` талбартай. Нийт зай/хугацаа нь leg-үүдийн нийлбэр. Алгоритмууд ижил бэлтгэсэн шилжилтийн цэгүүдийн хооронд зам олно; энэ нь бүх боломжит олон горимын аяллыг хамтад нь глобал оновчлох бодлого биш.
- Газрын зурагт үндсэн горимын шугамууд өөр өнгийн үргэлжилсэн зураас, явган хэсэг тасархай байна. Давхцах геометрийг зөвхөн дэлгэцийн зургаар 6 pixel зайтай ялгана; API координат, зай өөрчлөгдөхгүй. Zoom өөрчлөгдөхөд дэлгэцийн зайг дахин тооцно.
- Хуучин `all` горимын raw endpoint холболтыг нийцлийн үүднээс API-д хадгалж, `mapped:false`, `mode:connector` гэж тэмдэглэнэ. Зурагт жижиг цэгэн шугам бөгөөд баталгаажуулсан явган зам биш.
- Автобусны горим нь авто замын ангиллын тооцоо хэвээр: бодит чиглэл, буудал, хуваарийн dataset байхгүй. Эх Shapefile-д `access`, `foot`, `bicycle`, `motor_vehicle`, `oneway:bicycle` мэдээлэл байхгүй тул эдгээр эрхийг нөхөж таамаглаагүй.

## Frontend бүтэц

```text
frontend/src/
  features/map/
    components/MapView.tsx
    hooks/useLeafletMap.ts
    mapLayers.tsx
  features/routing/
    api/routingApi.ts
    hooks/useRouting.ts
    components/
      RoutingPanel.tsx
      EndpointFields.tsx
      ManualCoordDialog.tsx
      TravelModeSelector.tsx
      FilterPanel.tsx
      RouteResults.tsx
    constants.ts
    types.ts
  App.tsx
  main.tsx
  index.css
```

`useRouting` нь endpoint, filter, result-ийн нэг эх үүсвэр. Цэг солих, swap, Clear, filter/algorithm өөрчлөх болон шинэ тооцоолол эхлэхэд өмнөх fetch-ийг AbortController-оор цуцалж, monotonic request ID-аар оройтож ирсэн success/error/finally-г үл хэрэгсдэг. Result карт болон map path хамт хүчингүй болно. A/B цэгүүд тусдаа nullable slot-той тул A-г арилгахад B-ийн байрлал, нэр хадгалагдана.

Runtime frontend dependency нь React, React DOM, Leaflet, Lucide. Java package нь `service.algorithm`, controller тестүүд `controller` нэртэй. Ашиглагддаггүй MVC root controller, Node/Edge/Response model, raw runtime resource, хуучин planning файл хасагдсан.


## Тест ба хэмжилт

GitHub Actions-ийн `.github/workflows/ci.yml` нь push/PR үед Java 21 дээр backend тест, Node 24 дээр frozen pnpm install, lint, unit test, production build ажиллуулна. [Phase 5-ийн локал баталгаажуулалт ба файлын жагсаалт](backend/docs/refactor-20261128/PHASE5_REPORT.md).

Frontend:

```bash
cd frontend
pnpm test
pnpm lint
pnpm build
pnpm exec playwright install chromium
pnpm test:browser
# Суулгасан Chrome ашиглах бол PLAYWRIGHT_CHANNEL=chrome pnpm test:browser
```

Browser тест нь backend-ийн бэлтгэсэн runtime шаардана; server байхгүй бол Playwright backend ба Vite-ийг асаана, ажиллаж буй server-ийг дахин ашиглана. Зургаан viewport, бодит маршрут, маркер чирэх, Clear болон хуучин хариуг үл хэрэгсэх ажиллагааг шалгана.

```bash
cd backend
mvn clean test
python3 scripts/verify_api.py

# Бэлдсэн CDS runtime-ийг Linux cgroup v2 / systemd user service-ээр шалгах:
python3 scripts/verify_memory.py

# Spring-гүй primitive graph/snapping/algorithm benchmark:
mvn test-compile
java -Xmx256m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 \
  -cp target/classes:target/test-classes \
  algorithm.mongolia_road_network.graph.CompactGraphBenchmark data/road_graph.bin.gz
```

- [Аудит, нийцлийн дүрэм](backend/docs/COMPACT_GRAPH_AUDIT.md)
- [Хэмжилтийн тайлан](backend/docs/PERFORMANCE.md)
- [Binary format ба архитектур](backend/docs/COMPACT_GRAPH_FORMAT.md)
- [2026-11-28 засвар ба шинэ баталгаажуулалт](backend/docs/refactor-20261128/VERIFICATION.md)

`PROJECT_CODE_REPORT_MN.md` болон Word тайлан нь 2026-11-27-ны аудитын snapshot; дээрх засварын дараах код, зам, хэмжилтийн одоогийн тайлбарыг энэ README болон шинэ баталгаажуулалтаас харна.

Startup нь JVM, дискний cache, CPU болон host-ийн ачааллаас хамаарна. Тайланд Spring startup, process-to-TCP, анхны route response хугацааг тусад нь хэмжсэн; `<2s`-ийг бүх cold boot-д баталгаажуулсан гэж үзэхгүй.
