# Монголын замын сүлжээний төслийн кодын дэлгэрэнгүй тайлан

Mongolia Road Network эх кодын бүтэц ба дотоод ажиллагаа

Тайлангийн огноо: 2026 оны 11 сарын 27

Шалгасан төсөл: `/home/enkush-3/Desktop/Git/mongolia_road_network`

Энэ тайлан нь ажлын хавтас дахь одоогийн эх код, тохиргоо, тестийн үр дүн болон хадгалсан хэмжилтэд тулгуурлав. Репозиторт commit хийгдээгүй өөрчлөлт байгаа тул тайланг Git үндсэн салбарын тогтмол хувилбар бус, шалгалтын үеийн ажлын хуулбарын тайлбар гэж ойлгоно. Тайлан бэлтгэхдээ програмын ажиллагааг өөрчлөөгүй.

Төсөл нь Монголын авто замын өгөгдөл дээр хоёр цэгийн хооронд маршрут олох веб систем юм. React хэрэглэгчийн интерфэйс, Leaflet газрын зураг, Spring Boot HTTP API, санах ойд байрлах компакт граф гэсэн үндсэн хэсгүүдтэй. Өгөгдлийг ажиллах бүрд Shapefile файлаас уншихгүй; тусдаа бэлтгэсэн `road_graph.bin.gz` граф файлыг ачаалдаг.

## Тайлангийн агуулга

1. Төслийн зорилго ба хэрэгжсэн боломжууд
2. Технологи ба архитектур
3. Хавтас болон эх кодын бүтэц
4. Dataset ба урьдчилсан боловсруулалт
5. Компакт граф ба хоёртын файлын формат
6. Програм эхлэх болон өгөгдөл ачаалах урсгал
7. Газрын зургийн цэгийг замтай холбох ажиллагаа
8. Маршрут хайх алгоритмууд
9. Санах ой ба зэрэгцээ хүсэлтийн зохицуулалт
10. Замын шүүлтүүр ба хөдөлгөөний горим
11. HTTP API ба хариу өгөгдөл
12. Frontend компонент ба төлөвийн удирдлага
13. Leaflet зураг ба responsive интерфэйс
14. Ажиллуулах ба бүтээх тохиргоо
15. Тест ба гүйцэтгэлийн нотолгоо
16. Одоогийн хязгаарлалт ба сайжруулах чиглэл
17. Код унших дараалал ба нэр томьёо
18. Файл бүрийн лавлах ба эх сурвалж

## 1 Төслийн зорилго ба хэрэгжсэн боломжууд

Хэрэглэгч газрын зураг дээр эхлэл болон төгсгөлийн цэг сонгож, алгоритм болон зорчих горимоо тохируулаад маршрут тооцоолно. Backend сонгосон координатыг замын графын боломжтой цэгтэй холбож, сонгосон алгоритмаар хайлт хийнэ. Олдсон замын муруйг координатын жагсаалт болгон буцааж, frontend өнгөөр ялгасан шугам болон зай, хугацаа, алгоритмын тооцооллын мэдээллийг харуулна.

| Боломж | Одоогийн хэрэгжилт |
| --- | --- |
| Маршрут хайх | A star, Dijkstra, BFS гурван алгоритм |
| Алгоритм харьцуулах | Гурвын үр дүн, тооцооллын хугацаа, өргөжүүлсэн оройн тоо |
| Зорчих горим | Бүгд, явган, дугуй, нийтийн тээвэр, машин |
| Цэг сонгох | Газрын зураг дарах, маркер чирэх, координат оруулах, preset ашиглах |
| Байршил ашиглах | Browser geolocation ашиглан нэг удаа одоогийн байршил авах |
| Замын шүүлтүүр | Ангилал, гадаргуу, access, bridge, tunnel, maxspeed нөхцөл |
| Газрын зураг | OSM болон Esri растер суурь зургууд |
| Дэлгэцийн зохицол | Desktop хажуугийн самбар, mobile доод самбар |

Энд нийтийн тээврийн горим гэдэг нь замын ангиллаар шүүсэн маршрутын хувилбар юм. Автобусны бодит буудал, шугам, цагийн хуваарь, дамжин суух тооцоо хэрэгжээгүй. Мөн газрын нэрээр хайх geocoding, хэрэглэгчийн бүртгэл, database, төлбөр, бодит түгжрэл, олон завсрын цэгтэй маршрут одоогийн үндсэн урсгалд байхгүй.

Хоёр гол хэмжигдэхүүнийг ялгах хэрэгтэй. `total_time` нь замын уртаас тогтмол хурд ашиглан гаргасан зорчих хугацааны таамаг; `execution_time_ms` нь сервер дээр алгоритм хайлт хийсэн хугацаа. Эдгээр нь өөр зориулалттай бөгөөд интерфэйс дээрх “хамгийн хурдан алгоритм” нь зорчих хугацааг бус тооцооллын хугацааг харьцуулдаг.

Эх код: [PathController.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/controller/PathController.java:18), [sidebar.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/SideBar/sidebar.tsx:273).

## 2 Технологи ба архитектур

| Давхарга | Технологи | Үүрэг |
| --- | --- | --- |
| Хэрэглэгчийн тал | React 19, TypeScript 6, Vite 8 | Компонент, төлөв, хөгжүүлэлт ба build |
| Газрын зураг | Leaflet 1.9.4 | Tile, маркер, шугам, zoom, pan |
| Интерфэйс | CSS, lucide react | Layout, өнгө, icon, responsive дүрэм |
| HTTP сервер | Spring Boot 2.7.5 | REST endpoint, JSON, dependency injection |
| Java орчин | Java 21, release 17 bytecode | Runtime ба Spring 5.3 нийцэл |
| Өгөгдөл бэлтгэх | GeoTools 27.2 | Shapefile болон CRS хувиргалт |
| Хайлт | Өөрийн primitive array хэрэгжилт | CSR граф, heap, FIFO, spatial grid |
| Түгээлт | Maven, pnpm, Docker тохиргоо | Build ба ажиллуулах скриптүүд |

Хувилбарууд нь `pom.xml`, `package.json` дахь зарласан тохиргоог илэрхийлнэ. Frontend package дотор `^` болон `~` хүрээтэй хувилбарууд байгаа бөгөөд `pnpm-lock.yaml` тухайн dependency шийдлийг түгжинэ. GeoTools нь зөвхөн `preprocess` Maven profile идэвхжүүлсэн үед ордог; ердийн ажиллах серверийн dependency биш.

![Төслийн архитектур](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/report-assets/architecture.png)

Зураг 1. Хэрэглэгчийн интерфэйс HTTP API ашиглан санах ойд ачаалагдсан графтай харилцана. Dataset бэлтгэх ажил серверийн хүсэлтийн урсгалаас тусдаа.

Backend дотор controller нь HTTP гэрээг, `GraphService` нь үйлчилгээний жижиг фасадыг, `graph` package нь граф ба хайлтын гол логикийг хариуцна. Энэ зааг нь өгөгдлийн бүтэц болон алгоритмыг Spring эсвэл React-ээс тусад нь тестлэх боломж олгодог. Граф нэг удаа үүсэж, хүсэлтүүд түүнийг хамтран уншина; хүсэлт тус бүрийн хайлтын өөрчлөгдөх төлөв workspace дотор тусгаарлагдана.

Frontend нь Tailwind ашиглаагүй, энгийн CSS файлуудтай. Package дотор Mapbox, MapLibre, Deck gl, Google Maps, React Leaflet dependency байгаа боловч одоогийн `map.tsx` нь `leaflet` санг шууд ашигладаг. Dependency суусан байгаа нь тухайн технологи идэвхтэй ажиллаж байна гэсэн үг биш.

Эх код: [pom.xml](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/pom.xml), [package.json](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/package.json), [GraphService.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/GraphService.java), [map.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/MapComponent/map.tsx:1).

## 3 Хавтас болон эх кодын бүтэц

```text
mongolia_road_network/
  README.md
  docker-compose.yaml
  pipeline.md
  backend/
    pom.xml
    Dockerfile
    data/road_graph.bin.gz
    shapefiles/gis_osm_roads_free_1.*
    scripts/
    docs/
    src/main/java/algorithm/mongolia_road_network/
      MongoliaRoadNetworkApplication.java
      controller/
      service/Algorithm/
      graph/
      model/
    src/main/resources/application.properties
    src/preprocess/java/.../tools/BuildGraphTool.java
    src/test/java/algorithm/mongolia_road_network/
  frontend/
    package.json
    pnpm-lock.yaml
    vite.config.ts
    index.html
    src/main.tsx
    src/App.tsx
    src/pages/Home/
    src/api/Waypoints.tsx
    src/components/SideBar/
    src/components/MapComponent/
    src/components/shared/Buttons.tsx
```

| Эх кодын бүлэг | Файл | Мөр |
| --- | --- | --- |
| Backend үндсэн Java | 27 | 2184 |
| Offline preprocess Java | 1 | 98 |
| Backend тест ба benchmark Java | 17 | 960 |
| Frontend src доторх TSX ба CSS | 10 | 2127 |
| Backend скриптүүд | 5 | 338 |
| Эдгээрийн нийлбэр | 60 | 5707 |

Энэ тооллогод хоосон мөр, тайлбар орсон. Dataset, lockfile, JSON нотолгоо, generated `target`, `node_modules`, build output, README болон бусад тохиргоог оруулаагүй. Иймээс бүх репозиторын хэмжээ бус, дээрх тодорхой эх кодын бүлгийн хэмжээ юм.

`backend/target` нь Maven build-ийн үр дүн; `frontend/dist` нь frontend build-ийн үр дүн. Эдгээрийг гол эх код гэж үзэхгүй. `backend/docs` дотор графын формат, гүйцэтгэлийн тайлан болон машинд уншигдах JSON нотолгоонууд байна. `pipeline.md` нь өмнөх төлөвлөгөөний шинжтэй: түүнд дурдсан GeoJSON, Redis, WebSocket, Greedy зэрэг санааг одоо бүрэн хэрэгжсэн гэж үзэж болохгүй.

`src/main/resources/data` дотор хуучин raw өгөгдлийн файлууд үлдсэн ч Maven тохиргоо тэдгээрийг runtime resource болон JAR-аас хасдаг. `.gitignore` шинэ dataset файлыг үл тоомсорлодог боловч өмнө Git-д бүртгэгдсэн файлыг өөрөө буцааж бүртгэлээс хасдаггүй.

Эх код: [README.md](/home/enkush-3/Desktop/Git/mongolia_road_network/README.md), [pipeline.md](/home/enkush-3/Desktop/Git/mongolia_road_network/pipeline.md), [.gitignore](/home/enkush-3/Desktop/Git/mongolia_road_network/.gitignore).

## 4 Dataset ба урьдчилсан боловсруулалт

### 4 1 Ямар файлууд dataset болдог вэ

Төслийн raw замын dataset нь ганц `.shp` файл биш, ижил суурь нэртэй Shapefile багц юм. Одоогийн үндсэн байрлал нь `backend/shapefiles/`, суурь нэр нь `gis_osm_roads_free_1` байна.

| Өргөтгөл | Үүрэг | Хэмжээ байтаар |
| --- | --- | --- |
| shp | Замын шугамын геометр | 40 381 996 |
| dbf | Замын ангилал болон атрибут | 21 451 065 |
| shx | Геометрийн индекс | 937 836 |
| prj | Координатын системийн тодорхойлолт | 144 |
| cpg | Текстийн кодчиллын мэдээлэл | 6 |
| Нийт | Raw өгөгдлийн багц | 62 771 047 |

Серверийн өдөр тутам ашиглах dataset нь `backend/data/road_graph.bin.gz` бөгөөд 20 434 566 байт буюу 20.43 MB байна. Энэ файл Shapefile-ийн оронд замын графын зангилаа, чиглэлт ирмэг, геометрийн цэг, шүүлтүүрийн мета өгөгдлийг агуулна. Gitignore-д орсон тул шинэ checkout дээр заавал байж байна гэж үзэж болохгүй; локал үүсгэх эсвэл тохируулсан URL-аас авах шаардлагатай.

Энэ өгөгдөл нь замын сүлжээний өгөгдөл. Үүнийг machine learning сургалтын dataset гэж тайлбарлах үндэслэл одоогийн кодод байхгүй. Файлын нэр OSM замын схемийг илтгэх боловч эх таталтын огноо, нийлүүлэгчийн хувилбар, лицензийн дагалдах баримтыг зөвхөн файлын нэрээс баталж болохгүй.

### 4 2 BuildGraphTool хэрхэн уншдаг вэ

![Dataset боловсруулах урсгал](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/report-assets/data-pipeline.png)

Зураг 2. Raw Shapefile-ийг нэг удаа дараалан уншиж, чиглэл ба атрибут хадгалсан компакт граф файл үүсгэнэ.

`BuildGraphTool.main()` нь эх `.shp` болон гаралтын `.bin.gz` замыг аргументаас авна. `.prj` дахь CRS байхгүй бол алдаа гаргана. Зорилтот координатын системийг EPSG 4326, longitude first байдлаар сонгож, эх систем өөр бол JTS хувиргалт хийнэ. Одоогийн `.prj` нь WGS 1984 тодорхойлолттой.

Feature iterator өгөгдлийг дараалан уншина. `fclass` нь дэмжигдсэн 26 ангиллын аль нэг биш, эсвэл `access` нь `no` эсвэл `private` бол тухайн feature-г алгасана. Геометргүй feature мөн алгасагдана. Олон хэсэгтэй геометрийн LineString бүрийг авч, хөрш координатуудын хооронд segment үүсгэнэ. Хоёр цэгийн зайг анхны координатаас Haversine аргаар метрээр тооцно.

Замын атрибутыг ангилал, bridge ба tunnel flag, raw maxspeed, таамагласан хурд, зорчих mode mask, surface болон access dictionary ID болгон хувиргана. Oneway талбарын `f`, `yes`, `true`, `1` утгыг урагш, `t` утгыг урвуу, бусдыг хоёр чиглэл гэж тайлбарлана. `living_street` болон pedestrian төрлийн зарим ангилалд oneway-г үл хэрэглэнэ. Ийм дүрэм нь кодын одоогийн үйлдэл бөгөөд бүх OSM тэмдэглэгээний бүрэн тайлбар биш.

### 4 3 Зангилааг хэрхэн багасгадаг вэ

Замын муруйн дагуух бүх жижиг цэг дээр шийдвэр гаргах шаардлагагүй. Салаалалтгүй, атрибут ба чиглэл нь тохирох хоёр хөрштэй завсрын цэгүүдийг нэгтгэж, зөвхөн шаардлагатай зангилааг хайлтын графт үлдээдэг. Үүнийг degree two contraction гэж нэрлэнэ.

```text
Эх геометр    A — p1 — p2 — p3 — B
Хайлтын граф A ═════════════════ B
Ирмэгийн муруйд p1 p2 p3 цэгүүд хадгалагдана
```

`CompactGraphBuilder` нь degree нь хоёр биш цэг, замын ангилал эсвэл хурд зэрэг атрибут солигдсон цэг, чиглэлийн залгалт тохирохгүй цэгийг хадгална. Бүх цэг нь degree хоёр тойрогт нэг anchor үлдээж, тойргийг устахаас хамгаална. Чиглэл бүр тусдаа ирмэг, эсрэг чиглэл байвал reverse edge ID үүсгэнэ. Шинэ ирмэгийн урт нь segment-үүдийн нийлбэр бөгөөд хоёр төгсгөлийн шулуун зайгаар орлуулдаггүй.

Координатын identity-г E7 буюу долоон орны нарийвчлалтай тоймлон ялгана; файлд хадгалах координат E6 буюу зургаан орны нарийвчлалтай. Ийм ялгалт нь хадгалсан координат ойртлоо гээд тусдаа замын topology-г автоматаар нэгтгэхээс сэргийлнэ. E6 өргөргийн алхам ойролцоогоор 0.11 метр, уртрагийн алхам өргөргөөс хамаарна. Геометрийн огтлолцсон шугам бүрийг шинэ уулзвар болгон таслах тусдаа noding ажиллагаа кодод байхгүй; холболт нь өгөгдлийн координатын нийтлэг орой болон импортын дүрмээс хамаарна.

Хэмжилтийн snapshot дээр 1 934 136 анхны орой 182 129 хайлтын зангилаа, 3 973 537 чиглэлт segment 483 239 компакт чиглэлт ирмэг болсон. Гэхдээ snapping-д анхны 1 934 136 байрлалыг хадгалсан тул хайлтын зангилаа цөөрсөн нь цэг сонгох бүх байрлал устсан гэсэн үг биш.

Эх код: [BuildGraphTool.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/preprocess/java/algorithm/mongolia_road_network/tools/BuildGraphTool.java:16), [CompactGraphBuilder.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/CompactGraphBuilder.java), [RoadRules.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/RoadRules.java).

## 5 Компакт граф ба хоёртын файлын формат

### 5 1 CSR бүтэц

`CompactRoadGraph` нь орой бүрт Java объект, ирмэг бүрт `Edge` объект үүсгэхийн оронд primitive массивууд эзэмшинэ. CSR буюу Compressed Sparse Row бүтэц нь нэг оройгоос гарах ирмэгүүдийг массивын үргэлжилсэн хэсэгт байрлуулна.

```text
head = [0 2 3 3]
to   = [1 2 2]

Орой 0 гарах ирмэгийн индекс 0 ба 1
Орой 1 гарах ирмэгийн индекс 2
Орой 2 гарах ирмэггүй
Ерөнхий муж head[u] <= e < head[u + 1]
```

Энэ жишээ нь бүтцийг тайлбарлах жижиг жишээ бөгөөд бодит dataset-ийн эхний массивууд биш. Хайлтын үндсэн давталт `firstEdge(u)`-ээс `endEdge(u)` хүртэл гүйж, `edgeTo(e)`, `edgeDistance(e)` болон шүүлтүүрийн талбаруудыг уншина. Объектын холбоос дагаж унших ажиллагаа багасаж, санах ойн хэрэглээ болон allocation багасна.

| Массивын бүлэг | Төрөл | Агуулга |
| --- | --- | --- |
| lat ба lon | int | Зангилааны E6 координат |
| head | int | Оройн outgoing ирмэгийн эхлэх offset |
| to ба distance | int ба float | Ирмэгийн төгсгөл ба урт метрээр |
| geomStart | int | Ирмэгийн завсрын геометрийн муж |
| geomLat ба geomLon | int | Муруйн завсрын E6 цэгүүд |
| mode ба fclass | byte | Зорчих горимын бит ба ангиллын ID |
| flags ба speed | byte | Bridge tunnel бит ба inferred хурд |
| rawSpeed | float | Эх maxspeed утга эсвэл NaN |
| surface ба access | short | Dictionary доторх ID |
| reverse | int | Эсрэг чиглэлийн ирмэгийн ID эсвэл хасах нэг |
| incomingHead ба incomingEdge | int | Ирж буй ирмэгийн runtime индекс |

`surface` болон `access` утгуудыг ирмэг бүрт давтагдсан String хэлбэрээр хадгалахгүй. Давтагдах утгыг dictionary-д нэг удаа байрлуулж, ирмэг дээр богино ID хадгална. Нуль ID нь missing утга; хоосон String тусдаа ID байж болно. Short ID-г unsigned утгаар тайлбарлах accessor ашигладаг.

Граф нь гаднаас массивыг хүссэнээр солих API өгөхгүй; хайлтын үед унших байдлаар хэрэглэгдэнэ. `incoming` индекс нь destination snapping хийхэд тустай. `storageBytes()` нь primitive массивын payload хэмжээг тооцдог; Java массивын header, dictionary String, Spring объект, thread stack, JVM native санах ойг багтаадаггүй.

### 5 2 Файлын формат ба баталгаажуулалт

`GraphIO` нь big endian тоонуудыг нэг GZIP урсгалд бичнэ. Эхэнд `MRNG` magic, version 1, зангилаа N, чиглэлт ирмэг M, завсрын геометр P тоо орно. Дараа нь зангилаа, CSR, ирмэгийн үндсэн массивууд, delta хэлбэрийн геометр орно. Шаардлагатай `FILT` өргөтгөлд эх графын тооллого, heuristic тохируулга, ангилал, flags, raw speed, dictionary ID, reverse холбоос, dictionary текстүүд хадгалагдана.

Геометрийн координатыг файлд өмнөх утгаас зөрүү болгон бичиж шахалтыг дэмждэг. Уншихдаа prefix sum хийж массив дотор нь буцааж абсолют E6 координат болгоно. Incoming CSR-г файлд давхар хадгалахгүй, runtime дээр үүсгэнэ. Одоогийн snapshot дахь завсрын geometry point 3 490 298 бөгөөд эсрэг чиглэлийн муруй тусдаа орсон учраас snapping индексийн цэгийн тооноос их байна.

Уншигч magic ба version, массивын боломжит хэмжээ, heap budget, offset өсөх дараалал, координатын хязгаар, destination ID, finite ба сөрөг биш урт, mode mask, dictionary reference, reverse topology, төгсгөл болон GZIP CRC-г шалгана. Эвдэрсэн файлтай сервер дуугүй хоосон граф үүсгэж үргэлжлэхгүй; initialization алдаатай дуусна.

Бичихдээ эхлээд ижил хавтас дахь түр файлд гаргаад rename хийнэ. Татаж авсан dataset ч мөн шалгагдсаны дараа cache нэр рүү шилжинэ. Ингэснээр хагас бичигдсэн файлыг хүчинтэй dataset мэт ашиглах эрсдэлийг багасгана. Runtime код Shapefile рүү автоматаар fallback хийдэггүй.

Эх код: [CompactRoadGraph.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/CompactRoadGraph.java), [GraphIO.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/GraphIO.java), [COMPACT_GRAPH_FORMAT.md](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/COMPACT_GRAPH_FORMAT.md).

## 6 Програм эхлэх болон өгөгдөл ачаалах урсгал

`MongoliaRoadNetworkApplication.main()` нь SpringApplication үүсгээд `GraphConfiguration.bootstrapEarly()` дуудсаны дараа Spring-ийг ажиллуулна. Environment болон property шийдэгдсэн үед dataset loader thread эхэлж, Spring сервер болон bean-үүдээ үүсгэх ажилтай давхцан ажиллана.

Loader нь дарааллаар `DatasetInitializer`, `SpatialGridIndex`, `SearchWorkspacePool`, `RoutingEngine` үүсгэнэ. Үр дүнг нэг `CompletableFuture<State>` дотор байрлуулна. Графтай холбоотой Spring bean бүр ижил future-г `await()` хийдэг тул хүсэлт ирсний дараа анх удаа нууцаар dataset ачаалах урсгал байхгүй. Loader алдаа гаргавал алдаа future-ээр дамжин startup-д илэрнэ.

Тест нь `main()` дуудахгүй Spring context үүсгэж болох тул static `BeanFactoryPostProcessor` fallback байна. Энэ нь `routingBootstrap` аль хэдийн бүртгэлтэй бол давхар dataset ачаалахгүй. `allow-empty` нь тестийн зориулалтын боломж бөгөөд ердийн property файлд идэвхжээгүй.

| Нөхцөл | DatasetInitializer үйлдэл |
| --- | --- |
| Локал файл байна | GraphIO ашиглан шууд уншиж шалгана |
| Локал файл алга URL байна | HTTP таталт, түр файл, шалгалт, cache rename |
| Локал файл алга URL алга | BuildGraphTool ашиглахыг заасан алдаа |
| Таталт эсвэл файл буруу | Түр файлыг цэвэрлэж initialization алдаа |

HTTP client нь redirect дагана, холболтын timeout 10 секунд, хүсэлтийн timeout хоёр минуттай. Амжилттай HTTP status болон файлын бүтцийг шалгасны дараа cache болгон нийтэлнэ. Dataset URL нь одоогийн тохиргоонд credentials дамжуулах тусгай API-гүй.

Startup-ийг дэмжих өөр нэг хэсэг нь CDS archive. `RuntimeTools` нь Spring Boot JAR-ыг application JAR болон dependency JAR-ууд болгон задлаад, жижиг хиймэл графтай JVM ажиллуулж class archive бэлтгэдэг. Энэ training нь Монголын raw dataset-ийг дахин боловсруулахгүй. Application JAR эсвэл JVM өөрчлөгдвөл archive-г тухайн орчинд дахин бэлтгэх шаардлагатай.

Эх код: [MongoliaRoadNetworkApplication.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/MongoliaRoadNetworkApplication.java), [GraphConfiguration.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/GraphConfiguration.java:46), [DatasetInitializer.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/DatasetInitializer.java), [RuntimeTools.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/scripts/RuntimeTools.java).

## 7 Газрын зургийн цэгийг замтай холбох ажиллагаа

### 7 1 SpatialGridIndex

Хэрэглэгчийн сонгосон координат ихэнхдээ замын яг нэг орой дээр таарахгүй. `SpatialGridIndex.nearest()` нь түүнтэй ойр, шаардлагатай горим болон шүүлтүүрт нийцэх графын байрлалыг хайна. Индекс нь хадгалж үлдээсэн зангилаа болон contraction-оор ирмэгийн муруйд шилжсэн завсрын цэгүүдийг хамарна.

Ердийн grid cell нь 0.01 градусын хэмжээтэй. Хамрах хүрээ их бол cell тоог дөрвөн саяас хэтрүүлэхгүйгээр хэмжээг өсгөнө. Cell-ийн offset массив, цэгийн reference массив, cell болон point тус бүрийн mode mask ашигладаг. Эсрэг чиглэлийн ижил муруйг давхар индексэлдэггүй.

Эхлээд тухайн cell, дараа нь түүнийг тойрсон цагираг cell-үүдийг шалгана. Local cosine засвартай хавтгайн хэмжүүрээр ойрыг харьцуулж, шалгаагүй гаднах cell илүү сайн хариу өгөх боломжгүй болсон үед зогсоно. Mode cache нь боломжгүй cell ба цэгийг хурдан алгасна; атрибут, чиглэлийн эцсийн зөвшөөрлийг graph болон filter шалгана.

Source цэгийн хувьд ашиглаж болох outgoing чиглэл шаардлагатай. Destination цэгт incoming эсвэл outgoing боломжийг шалгана. Хэрэв ямар ч шүүсэн байрлал олдохгүй бол хуучин үйлдлийг хадгалсан unfiltered fallback snapping хийнэ; харин маршрут хайх үед filter дахин хэрэгжинэ. Иймээс snap олдлоо гэдэг нь заавал зам олдоно гэсэн баталгаа биш.

Энэ хэрэгжилт нь хадгалсан vertex-үүдийн дундаас ойрыг сонгодог. Замын segment бүр дээр перпендикуляр проекц буулгаж тасралтгүй хамгийн ойр цэг олох map matching биш. Замын муруйн цэгүүд хол зайтай газар энэ ялгаа харагдаж болно. Сонгосон координатаас зам хүртэл зөвшөөрөх хамгийн их зай гэсэн хүсэлтийн параметр одоогоор байхгүй.

### 7 2 Snap ба виртуал эхлэл төгсгөл

`Snap` record нь жинхэнэ junction дээр таарсан эсвэл ирмэгийн geometry point дээр таарсныг ялгана. Junction бол node ID; geometry бол edge ID, point index, E6 координат, ирмэгийн эхлэлээсх offset метрийг хадгална. Offset-ийг хадгалсан муруйн хэсгүүдийн Haversine харьцаагаар эх ирмэгийн бодит уртад хуваарилдаг.

`SearchProblem` нь эхлэлд N, төгсгөлд N нэмэх нэг гэсэн хоёр виртуал орой ашиглана. Ингэснээр үндсэн графын массивыг хүсэлт бүрт өөрчлөхгүйгээр ирмэгийн дундаас хайлт эхлүүлэх боломжтой. Хоёр чиглэлтэй ирмэг дээрх эхлэл хамгийн ихдээ хоёр junction руу холбогдоно; нэг чиглэлтэй бол зөвхөн зөвшөөрөгдсөн чиглэлд явна.

```text
Нэг чиглэлтэй муруй A → p1 → p2 → B
Эхлэл p1  төгсгөл p2  шууд хэсэг ашиглаж болно
Эхлэл p2  төгсгөл p1  урвуу ирмэггүй бол шууд буцаж болохгүй
```

Эхлэл ба төгсгөл нэг физик ирмэг дээр зөв дарааллаар байрлавал `directEdge` холбоос үүсгэнэ. Бусад тохиолдолд бодит junction графаар явна. Хариу үүсгэхдээ хэсэгчилсэн муруйг зөв байрлалаас тасалж, reverse чиглэлийн цэгийн дарааллыг хөрвүүлнэ. Хэрэглэгчийн анхны координатыг үр дүнгийн эхлэл төгсгөлд нэмдэг тул зам хүртэлх холбоос хэсэг нийт зайд ордог.

Эх код: [SpatialGridIndex.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/SpatialGridIndex.java), [Snap.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/Snap.java), [SearchProblem.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/SearchProblem.java:19).

## 8 Маршрут хайх алгоритмууд

### 8 1 Нэг үндсэн давталт гурван бодлого

`Algorithm` abstract class дотор хайлтын бодит давталт нэг удаа бичигдсэн. `AStarAlgorithm`, `DijkstraAlgorithm`, `BreadthFirstSearchAlgorithm` нь FIFO хэрэглэх эсэх, heuristic нэмэх эсэхийг өөрчилнө. Тиймээс гурван тусдаа том хайлтын код давхардаагүй.

| Алгоритм | Дараагийн орой сонгох | Зорилго | Ерөнхий хугацааны төвөгшил |
| --- | --- | --- | --- |
| Dijkstra | g зайгаар indexed heap | Хамгийн бага нийт урт | O V нэмэх E үржих log V |
| A star | g дээр h нэмсэн heap | Хамгийн бага нийт урт | Worst case Dijkstra-тай ижил |
| BFS | FIFO queue | Хамгийн цөөн шилжилт | O V нэмэх E |

Энд V нь компакт графын орой, E нь чиглэлт ирмэгийн тоо. Dijkstra болон A star-ийн тэмдэглэгээг ердийн хэлбэрээр `O((V + E) log V)`, BFS-ийг `O(V + E)` гэж бичнэ. Хязгаарлагдсан workspace-ийн массивын санах ой `O(V)`. A star нь сайн heuristic-тэй үед бодит өргөжүүлэх оройг цөөрүүлж чадна; бүх граф дээр тогтмол хурдан байх баталгаа биш.

Хайлт virtual source-оос эхэлнэ. Оройг дарааллаас авч settled болгоод goal мөн эсэхийг шалгана. Source бол шууд хэсэг болон эхлэлийн partial холбоосуудыг, бодит junction бол төгсгөлийн partial холбоос болон зөвшөөрөгдсөн outgoing ирмэгүүдийг relax хийнэ. Goal руу холбоосыг энгийн outgoing жагсаалтаас өмнө шалгадаг.

```text
эхлэлийг discover хийж dist утгыг тэг болгох
дараалал хоосон биш үед
  хамгийн түрүүнд боловсруулах u оройг авах
  u оройг settled болгох
  u нь goal бол хайлт амжилттай
  зөвшөөрөгдсөн холбоос бүрийн хувьд
    candidate = dist[u] + тухайн шилжилтийн өртөг
    өмнөхөөс бага бол dist ба parent шинэчлэх
    FIFO эсвэл heap дараалалд оруулах
```

Dijkstra ба A star нь шилжилтийн өртөгт метрээрх зай хэрэглэнэ. BFS нь нэг шилжилтийг нэг гэж тоолно. Contraction хийсний дараах BFS нь анхны raw муруйн цэгийн тоогоор биш, компакт ирмэг болон виртуал холбоосын тоогоор хайдаг. Иймээс BFS-ийн гаргасан зам метрээр хамгийн богино байх албагүй, өмнөх raw graph BFS-ээс өөр зам гарч болно.

### 8 2 A star heuristic

A star-ийн h утга нь fixed cosine ашигласан хавтгайн зайг conservative scale-аар үржүүлсэн доод үнэлгээ юм. Offline build бүх компакт ирмэг дээр endpoint-ийн хавтгайн зай болон хадгалсан ирмэгийн уртыг харьцуулж scale-г тохируулна. Энэ нь E6 тоймлолт болон муруй замын уртыг тооцоонд тусгана.

Ирмэг бүрийн урт тухайн scaled нормоос багагүй байхаар тохируулсан тул гурвалжны тэнцэтгэл бишээр зорилтот junction хүртэлх consistent доод үнэлгээ үүснэ. Төгсгөл ирмэгийн дунд байвал боломжит төгсгөлийн junction-уудын үнэлгээнд үлдсэн partial уртыг нэмж хамгийн багыг авна. Virtual оройд heuristic тэг байна.

Хайлтын халуун давталт дотор sin, cos, asin дахин тооцохгүй. Haversine нь offline урт тооцох, snap offset болон зам хүртэлх connector зэрэгт ашиглагдана. Одоогийн зорилго хамгийн богино зай учраас heuristic-г maxspeed-д хуваасан хамгийн бага хугацааны heuristic гэж тайлбарлахгүй.

### 8 3 Хайлтын үр дүнг муруй болгох

`RoutingEngine.route()` нь алгоритмын нэрийг тайлбарлаж, `SearchProblem` үүсгээд pool-оос workspace авна. `begin()`-ийн дараа зөвхөн `findPath()` дуудлагыг nanosecond timer-аар хэмжинэ. Хайлт олдоогүй бол null буцаана. Олдсон бол parent node болон parent edge массивын мөрөөр буцаж явж, зөв дараалалтай ирмэгүүдийг сэргээнэ.

Дараа нь junction болон завсрын geometry point-уудыг нийлүүлж `List<PathResponse>` үүсгэнэ. Partial edge-ийн зөв хэсэг, reverse муруйн дараалал, анхны дарсан координат, зам хүртэлх connector-уудыг нэмнэ. Зэргэлдээ хоёр координатын lat ба lon зөрүү тус бүр нэг микроградусаас ихгүй бол давхардлыг багасгана.

Зайг 0.1 метр, зорчих хугацааг 0.1 секунд, хайлтын хугацааг 0.01 миллисекундээр тоймлоно. `node_count` нь settled болсон бодит замын орой бөгөөд виртуал хоёр оройг хасдаг. Замын output координатын тоо болон бүх харсан оройн тоотой ижил утга биш. Workspace нь амжилт, замгүй үр дүн, exception-ийн аль ч тохиолдолд finally хэсэгт pool руу буцна.

Эх код: [Algorithm.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/Algorithm/Algorithm.java:12), [RoutingEngine.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/RoutingEngine.java:19), [SearchProblem.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/SearchProblem.java:80).

## 9 Санах ой ба зэрэгцээ хүсэлтийн зохицуулалт

### 9 1 SearchWorkspace

Хүсэлт бүрт хэдэн зуун мянган шинэ объект үүсгэж хаяхгүйгээр workspace массивуудыг дахин ашигладаг. Нэг workspace нь N нэмэх хоёр оройн багтаамжтай. Distance, parent node, parent edge, stamp, heap node, heap position, heap priority гэсэн долоон дөрвөн байтын массивтай тул орой тутам primitive payload 28 байт зарцуулна.

| Талбар | Үүрэг |
| --- | --- |
| dist | Эхлэлээс олдсон хамгийн сайн өртөг |
| parentNode ба parentEdge | Замыг дараа нь сэргээх холбоос |
| visitedStamp | Энэ хайлтад discovered эсвэл settled эсэх |
| heapNode ба heapPosition | Heap доторх орой ба байрлал |
| heapPriority | Dijkstra эсвэл A star priority |

`begin()` нь массив бүрийг дүүргэн цэвэрлэхийн оронд stamp тоог өсгөнө. Одоогийн эерэг stamp нь discovered, сөрөг нь settled төлөвийг илэрхийлнэ. Stamp дээд утгад хүрэх онцгой тохиолдолд бүтэн цэвэрлэгээ хийж дахин эхэлнэ. Ердийн хүсэлт эхлүүлэх reset нь O 1 байдаг.

Indexed binary heap нь орой бүрийн байрлалыг мэддэг тул илүү сайн зай олдвол decrease key хийж, ижил оройг олон heap entry болгон давхардуулахгүй. Priority тэнцвэл node ID-аар дараалал тогтооно. BFS ажиллах үед heap node массивыг circular FIFO queue болгон дахин ашиглаж, тусдаа том queue массив нэмдэггүй.

### 9 2 Workspace pool ба хүсэлтийн ачаалал

`SearchWorkspacePool` нь `ArrayBlockingQueue` ашиглаж workspace-уудыг урьдчилан үүсгэнэ. Default хоёр, зөвшөөрөх тохиргоо нэгээс дөрөв. Бүх workspace завгүй байвал дараагийн хүсэлт `take()` дээр хүлээнэ. Ингэснээр нэгэн зэрэг хайлт хийж санах ой ашиглах тоо тогтмол хязгаартай байна.

Tomcat үндсэн worker thread-ийн дээд тоо найм, min spare нэг, connection дээд 64, accept count 32 гэж тохируулсан. HTTP хүсэлт боловсруулах thread тоо workspace тоотой ижил биш: найман request thread байлаа ч default хоёр хайлт л зэрэг workspace эзэмшинэ. CPU тоогоор өсдөг тусдаа algorithm executor эсвэл хязгааргүй task queue үүсгэдэггүй.

`algo=all` нэг хүсэлтийн дотор алгоритмууд controller-ийн for давталтаар дараалан ажиллана. Compare All гурван алгоритмыг нэг хүсэлтэд гурван thread-ээр зэрэг ажиллуулдаг гэж тайлбарлах нь буруу. Харин тусдаа хэрэглэгчийн хүсэлтүүд pool-ийн боломжийн хүрээнд зэрэг ажиллаж болно. Snapping нь workspace авахаас өмнө хийгддэг.

Одоогийн массивын payload нь graph 44.16 MiB, spatial grid 26.49 MiB, хоёр workspace 9.73 MiB буюу нийлээд ойролцоогоор 80.37 MiB. JVM heap, process RSS, container эсвэл cgroup memory нь үүнээс өөр хэмжигдэхүүнүүд юм. `Xmx` нь Java heap-ийн хязгаар болохоос бүх процессын санах ойн хязгаар биш.

Эх код: [SearchWorkspace.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/SearchWorkspace.java:14), [SearchWorkspacePool.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/SearchWorkspacePool.java), [application.properties](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/resources/application.properties).

## 10 Замын шүүлтүүр ба хөдөлгөөний горим

### 10 1 Зорчих горимын дүрэм

`RoadRules` нь нийтлэг ангилал, mode bit, хурд, зайны туслах дүрмийг агуулна. CAR нь 1, BIKE нь 2, WALK нь 4, TRANSIT нь 8, ALL нь 15. Нэг ирмэг олон горимд зөвшөөрөгдөж болох тул bit mask хэрэглэнэ. Хүсэлтийн mode тодорхойгүй эсвэл танигдахгүй бол одоогийн код ALL гэж тайлбарлана.

| Горим | Дэмжих нэрийн жишээ | Ангиллын гол нөхцөл | Хугацааны хурд |
| --- | --- | --- | --- |
| Машин | driving car mashin | ID 0 ээс 20 | 11.11 метр секунд |
| Дугуй | cycling bike bicycle dugui | Motorway биш, pedestrian footway steps биш | 4.17 метр секунд |
| Явган | walking walk pedestrian yvgan | Motorway болон motorway link биш | 1.39 метр секунд |
| Нийтийн тээвэр | transit bus niitiin_teever | ID 0 ээс 13 | 6.94 метр секунд |
| Бүгд | all эсвэл default | Аль нэг mode зөвшөөрсөн ирмэг | 11.11 метр секунд |

Энэ нь төслийн хялбаршуулсан замын ангиллын бодлого. Бүх замын хууль ёсны нэвтрэх эрх, автобусны үйлчилгээ эсвэл тухайн газрын бодит нөхцөлийн бүрэн баталгаа гэж ойлгохгүй. Хугацааны тооцоонд edge бүрийн maxspeed эсвэл inferred speed нийлүүлж ашиглаагүй, горимын нэг тогтмол хурд хэрэглэнэ.

26 ангилал нь motorway ба link, trunk ба link, primary ба link, secondary ба link, tertiary ба link, unclassified, residential, service, living street, unknown, track, track grade нэгээс тав, pedestrian, footway, path, steps, cycleway юм. Ангиллын массивын дараалал нь binary ID-тай холбоотой тул дарааллыг өөрчилбөл файлын нийцэлд нөлөөлнө.

### 10 2 RouteFilter

`RouteFilter` хүсэлт бүрт нэг удаа үүсэж, mode, class bitset болон бусад нөхцөлийг хадгална. `fclass=primary` сонговол `primary_link` автоматаар орно; `track` сонговол бүх track grade орно. Хоосон ангилал бүх ангиллыг, зөвхөн танигдахгүй ангилал ямар ч ангилалгүй битийг үүсгэнэ.

| Параметр | Одоогийн утгын тайлбар |
| --- | --- |
| surface | Lowercase substring; raw утга алга бол ангиллаар таамаглана |
| access | Raw утга байвал яг тэнцүүлэх; missing утга шүүлтүүрийг давна |
| bridge true | Bridge flag заавал байх |
| tunnel true | Tunnel flag заавал байх |
| bridge false эсвэл tunnel false | Тухайн шинжийг заавал хориглохгүй |
| maxspeed | Raw speed сонгосон тооноос багагүй байх доод босго |
| oneway | Параметр хүлээн авдаг ч тусдаа request filter хэрэгжээгүй |
| turn_restriction | Frontend илгээж болох ч backend хэрэгжүүлээгүй |

`maxspeed` нэртэй ч нөхцөл нь raw speed их буюу тэнцүү эсэх юм. Missing speed NaN нь идэвхтэй босгыг давахгүй. Parse болохгүй ердийн текст ирвэл filter идэвхгүй үлдэнэ; тоон parser-ийн NaN утга идэвхтэй босго болбол харьцуулалт амжилтгүй. Импортын raw speed parser нь mph тэмдэглэгээг km h болгон хувиргадаг бөгөөд inferred byte speed тусдаа хадгалагдана.

Surface missing үед хүсэлтийн текст `asphalt`, `paved`, `concrete` агуулбал paved гэж таамаглана. Ийм substring дүрмээр `unpaved` ч `paved` агуулж таарах онцлог бий. Import дахь bridge ба tunnel нь зөвхөн literal `yes` утгаар true болдог; `T` зэрэг өөр тэмдэглэгээ ерөнхий normalize дүрмээр true болохгүй. Эдгээрийг тайлан одоогийн compatibility дүрэм гэж тэмдэглэж байна.

Oneway checkbox тусдаа ажиллаагүй ч импортод үүссэн чиглэлт ирмэгийн чиглэлийг хайлт үргэлж дагана. Өөрөөр хэлбэл checkbox унтраасан нь бүх нэг чиглэлийн замыг хоёр чиглэлтэй болгож байгаа хэрэг биш. Turn restriction хэрэгжүүлэхэд ирмэгийн атрибут нэмэхээс гадна өмнөх ирмэгээс дараагийн ирмэг рүү шилжих төлөв шаардлагатай болно.

Эх код: [RoadRules.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/RoadRules.java:48), [RouteFilter.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/RouteFilter.java:16), [BuildGraphTool.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/preprocess/java/algorithm/mongolia_road_network/tools/BuildGraphTool.java:42).

## 11 HTTP API ба хариу өгөгдөл

### 11 1 Хүсэлт боловсруулах урсгал

Endpoint нь `GET /path`. Шаардлагатай дөрвөн координатыг Spring double болгон bind хийнэ. `PathController` нь finite эсэх, өргөрөг хасах 90 ээс 90, уртраг хасах 180 аас 180 хүрээнд эсэхийг шалгана. RouteFilter үүсгээд эхлэл төгсгөлийн Snap-ийг нэг удаа авна. Compare All үед эдгээрийг дахин ашиглана.

![Маршрут хүсэлтийн урсгал](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/report-assets/request-flow.png)

Зураг 3. Snapping нэг удаа хийгдэж, хүссэн алгоритмууд pool ашиглан дараалан тооцоологдоно. JSON үүсгэхээс өмнө замын геометрийг сэргээнэ.

| Параметр | Шаардлага | Тайлбар |
| --- | --- | --- |
| start_lat ба start_lon | Заавал | Эхлэлийн latitude longitude |
| end_lat ба end_lon | Заавал | Төгсгөлийн latitude longitude |
| algo | Сонголт | Default dijkstra; all эсвэл таслалаар жагсаалт |
| mode | Сонголт | Зорчих горим ба aliases |
| fclass | Сонголт | Таслалаар замын ангиллууд |
| surface ба access | Сонголт | Текст атрибутын нөхцөл |
| bridge ба tunnel | Сонголт | Boolean нөхцөл |
| maxspeed | Сонголт | Raw хурдын доод босго |
| oneway | Сонголт | Bind хийнэ, тусдаа filter нөлөөгүй |

Алгоритмын alias-ийг `RoutingEngine` тайлбарлана. `astar`, `a*`, `dfs` гурван нэр одоогийн кодод A star руу заадаг; `dfs` нэр нь тусдаа depth first search хэрэгжүүлсэн гэсэн үг биш. `algo=all` нь `dijkstra`, `astar`, `bfs` дараалалтай. Таслалаар өгсөн жагсаалт өөрийн дарааллаа хадгална. Frontend-ийн “бүгд” сонголт `astar,dijkstra,bfs` гэж илгээдэг тул түүний primary үр дүнгийн дараалал `algo=all` хүсэлтээс өөр байна.

### 11 2 Хариуны бүтэц

Алгоритм бүрийн үр дүн өөрийн нэрийн key дотор байна. Мөн эхний амжилттай алгоритмын зарим талбарыг top level дээр хуулж, өмнөх хэрэглэгчийн кодтой нийцүүлдэг. Top level дээр `node_count` хуулдаггүй. Доорх нь бүтцийн хялбаршуулсан жишээ бөгөөд тоон хэмжилтийн бодит sample биш.

```json
{
  "dijkstra": {
    "path": [{"lat": 47.921, "lng": 106.918}],
    "total_distance": 1200.0,
    "distance": 1200.0,
    "execution_time_ms": 0.55,
    "total_time": 108.0,
    "time": 108.0,
    "node_count": 100
  },
  "path": [{"lat": 47.921, "lng": 106.918}],
  "total_distance": 1200.0,
  "distance": 1200.0,
  "execution_time_ms": 0.55,
  "total_time": 108.0,
  "time": 108.0
}
```

`path` дахь coordinate нь `{lat, lng}` объект. Зай метр, зорчих хугацаа секунд, execution хугацаа миллисекунд. `distance` болон `total_distance`, `time` болон `total_time` нь нийцлийн давхар нэр. Хэмжих timer нь snapping, workspace хүлээлт, geometry reconstruction, JSON serialization, network, browser rendering-ийг багтаадаггүй. HTTP нийт latency-г энэ талбараар орлуулж тайлбарлаж болохгүй.

| Нөхцөл | HTTP | Хариуны гол үйлдэл |
| --- | --- | --- |
| Зөв зам олдсон | 200 | Алгоритмын үр дүн ба primary талбарууд |
| Координатын хүрээ буруу | 400 | Invalid coordinates |
| Ганц танигдахгүй алгоритм | 400 | Unknown algorithm гэсэн error |
| Snap олдохгүй | 404 | Nearest node not found гэсэн error |
| Амжилттай маршрут байхгүй | 404 | Path not found |
| Шаардлагатай параметр дутуу эсвэл bind буруу | 400 | Spring binding алдаа |

Олон алгоритмын жагсаалт дотор танигдахгүй нэр байвал түүнийг алгасаж, бусад амжилттай үр дүнг буцааж болно. API нь authentication шаардахгүй, `CrossOrigin` нь бүх origin зөвшөөрсөн. Энэ нь одоогийн хөгжүүлэлтийн хандалтын бодлого бөгөөд хэрэглэгчийн эрхийн тусдаа давхарга байхгүй.

Жишээ хүсэлт, ажиллаж буй локал серверт:

```sh
curl --get 'http://localhost:5000/path' \
  --data-urlencode 'start_lat=47.921' \
  --data-urlencode 'start_lon=106.918' \
  --data-urlencode 'end_lat=47.925' \
  --data-urlencode 'end_lon=106.930' \
  --data-urlencode 'algo=all' \
  --data-urlencode 'mode=walking'
```

Эх код: [PathController.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/controller/PathController.java:18), [Waypoints.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/api/Waypoints.tsx:58).

## 12 Frontend компонент ба төлөвийн удирдлага

### 12 1 Компонентуудын хамаарал

```text
main.tsx
  App.tsx
    HomePage
      MapComponent
      SideBar
        FindPath HTTP adapter
```

`main.tsx` нь React root үүсгэж StrictMode дотор App-ийг render хийнэ. `App.tsx` нь HomePage-г харуулна. Одоогийн үндсэн интерфэйс нэг хуудастай; олон route page удирдах routing layer энэ урсгалд ашиглаагүй.

HomePage нь газрын зураг болон самбарын нийтлэг төлөвийн эзэн. `pathPoints` нь сонгосон цэгүүд, `pathsByAlgo` нь алгоритм бүрийн координат, `pathMetadata` нь зай хугацааны мэдээлэл, `activeTarget` нь дараагийн сонголт start эсвэл end болохыг илэрхийлнэ. `clearCounter` өөрчлөгдөхөд map доторх clear effect ажиллана. `sidebarCollapsed` нь самбарын харагдах байдлыг удирдана.

| HomePage төлөв | Шинэчлэгдэх шалтгаан | Үр нөлөө |
| --- | --- | --- |
| pathPoints | Click drag preset manual swap | Маркер болон endpoint шинэчлэгдэнэ |
| pathsByAlgo | API үр дүн эсвэл clear | Маршрут шугам шинэчлэгдэнэ |
| pathMetadata | API үр дүн эсвэл clear | Popup тайлбар шинэчлэгдэнэ |
| activeTarget | Start end сонголт | Дараагийн map click-ийн зорилго |
| clearCounter | Бүгдийг цэвэрлэх | Map layer-уудыг reset хийнэ |
| sidebarCollapsed | Нээх хаах | Самбар ба map resize уялдана |

`handleMapPoints()` нь endpoint солигдоход өмнөх map path болон metadata-г цэвэрлэнэ. `handlePathsReceived()` нь API-ийн нэгтгэсэн үр дүнг path ба metadata гэсэн хоёр объект болгон салгана. `MAP_CENTER` тогтмолыг компонентын гадна зарласан нь render бүрт шинэ center array үүсэж map initialization dependency-г шаардлагагүй өөрчлөхөөс сэргийлдэг.

### 12 2 SideBar дотор юу байдаг вэ

SideBar нь алгоритмын сонголт, mode, advanced filter, preset, manual coordinate dialog, API loading ба error, үр дүнгийн карт, алгоритмын visibility-г удирдана. Өөрийн `results` төлөвтэй бөгөөд map руу харагдах үр дүнг callback-аар HomePage-д дамжуулна. Энэ файл 828 мөртэй, одоогийн frontend-ийн хамгийн том логик ба UI нэгтгэсэн компонент юм.

`runRouting()` эхлэл төгсгөл байгаа эсэхийг шалгаж, loading төлөв идэвхжүүлэн `FindPath()` дуудна. Амжилтад үр дүн болон visibility-г шинэчилж, HomePage руу өгнө. Алдаанд хэрэглэгчид error текст харуулж, finally хэсэгт loading-г буцаана. Цэг дээр дарах төдийд backend автоматаар дуудагдахгүй; тооцоолох товч дарна.

`toggleAlgoVisibility()` нь өмнө тооцсон үр дүнгээс тодорхой алгоритмыг газрын зураг дээр харуулах эсэхийг өөрчилдөг. Дахин API дуудахгүй. `handleSwapPoints()` хоёр endpoint-ийг солиод хуучин үр дүнг цэвэрлэнэ. Эхлэлийг устгахад үлдсэн төгсгөлийг ганц цэгийн төлөвт шилжүүлдэг; төгсгөлийг устгахад эхлэлийг хадгална.

| Preset | Эхлэл | Төгсгөл |
| --- | --- | --- |
| Хотын төвөөс Зайсан | 47.9188 106.9176 | 47.8864 106.9142 |
| Их дэлгүүрээс нисэх буудал | 47.9174 106.9063 | 47.8540 106.7645 |
| Офицеруудын ордноос Драгон | 47.9157 106.9665 | 47.9135 106.8282 |
| Дарханаас Улаанбаатар | 49.4867 105.9228 | 47.9188 106.9176 |

Нисэх буудлын preset-ийн координат Буянт Ухаа орчимд байна. Description доторх Чингис хаан олон улсын нисэх буудал гэсэн нэрийг шинэ Хөшигийн хөндийн координаттай адил гэж тайлбарлаж болохгүй. Энэ нь текст ба координатыг нийцүүлэх шаардлагатай жижиг өгөгдлийн асуудал юм.

Geolocation нь `getCurrentPosition()` ашиглаж нэг удаа байршил авна, өндөр нарийвчлал хүсэж timeout найман секунд тавина. Авсан координатыг зургаан орны нарийвчлалтай болгож эхлэлд хэрэглэнэ. Manual dialog нь parseFloat болон NaN шалгалттай; координатын бүх хүрээний баталгаажуулалт backend дээр байна.

### 12 3 Waypoints API adapter

`Waypoints.tsx` нь интерфэйс болон HTTP adapter агуулна. `RoadFilters`, `PathRequest`, `AlgorithmResult` төрөл нь компонент ба API хоорондын өгөгдлийн гэрээ юм. `API_BASE` нь `VITE_API_URL` эсвэл `http://localhost:5000` утгатай. Query string-д идэвхтэй filter-уудыг encode хийж нэмээд fetch ашиглан GET хүсэлт илгээнэ.

Хариу координатыг массив, `{lat,lng}`, `{lat,lon}`, `{latitude,longitude}` хэлбэрээс дотоод `[lat,lng]` болгож normalize хийдэг. Distance ба time-ийн хуучин шинэ нэрийг дэмжинэ. Time алга бол 40 km h таамаг, node count алга бол path цэгийн тоог fallback болгон ашигладаг. Одоогийн backend эдгээр талбарыг өгдөг тул fallback нь нийцлийн зориулалттай.

`PathRequest` төрөлд waypoints сонголт байгаа ч `FindPath()` түүнийг query-д оруулахгүй, backend ч завсрын цэгийн API-гүй. Мөн одоогийн fetch-д AbortController болон request version хамгаалалт байхгүй. Удаан хүсэлт явж байхад endpoint солигдох зэрэг нөхцөлийн хуучин хариуг үл хэрэглэх механизмыг цааш нэмэх боломжтой.

Эх код: [main.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/main.tsx), [Home.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/pages/Home/Home.tsx:9), [sidebar.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/SideBar/sidebar.tsx:78), [Waypoints.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/api/Waypoints.tsx:1).

## 13 Leaflet зураг ба responsive интерфэйс

### 13 1 Газрын зургийн lifecycle

`MapComponent` нь Leaflet instance, marker layer, path layer-ийг React ref дотор хадгална. Map initialization effect нь container дээр map үүсгэж, tile layer, click event, native control нэмнэ. Cleanup нь map болон listener, observer-уудыг салгана. Өгөгдөл шинэчлэгдэх бүрд шинэ map үүсгэхийн оронд layer-уудыг шинэчилдэг.

Callback болон active target-ийг ref-ээр шинэчилдэг тул Leaflet event handler нь хуучин render-ийн төлөвийг удаан хадгалахгүй. External points солигдоход preset, swap, manual coordinate-ийн өөрчлөлтийг маркерт тусгана. Маркерын drag end координатыг parent руу callback-аар өгнө.

Эхлэл A нь ногоон, төгсгөл B нь улаан SVG pin. Touch target 44 pixel, icon anchor нь 22 ба 42 бөгөөд pin-ийн үзүүрийг координаттай тааруулдаг. Суурь зургууд нь dark styling-тэй OSM, энгийн OSM, Esri Streets, Esri Satellite. Dark OSM нь растер tile дээр CSS filter хэрэглэсэн хувилбар юм.

| Алгоритм | Өнгө | Шугамын үндсэн хэв |
| --- | --- | --- |
| Dijkstra | Emerald 10B981 | Өргөн 6 pixel |
| A star | Indigo 6366F1 | Өргөн 3.5 pixel |
| BFS | Amber F59E0B | Өргөн 3 pixel тасархай |

Маршрут бүрт aura болон үндсэн polyline үүсгэнэ. Popup нь зай, зорчих хугацаа, compute milliseconds, expanded node count харуулна. `fitBounds` нь desktop хажуугийн самбар эсвэл mobile доод самбарын эзэлсэн хэмжээг padding-д тооцно. Ингэснээр маршрут overlay-ийн цаана бүрэн дарагдахаас сэргийлдэг.

Давтан fit хийхийг хязгаарлах key нь алгоритм, координатын тоо, эхлэл төгсгөлийн координатаар үүсдэг. Бүх дундын координатын hash биш тул ижил тоотой, ижил төгсгөлтэй өөр дотоод муруйг ялгах боломж хязгаарлагдана. Энэ нь cache signature-ийн одоогийн сонголт юм.

### 13 2 Дэлгэцийн хэмжээ ба хүртээмж

Map нь бүтэн viewport эзэлсэн fixed суурьтай, самбар overlay байдлаар дээр нь байрлана. 768 pixel болон түүнээс өргөн үед 360 pixel хажуугийн самбар, түүнээс нарийн үед дээд тал нь 75 dvh өндөртэй доод самбар болно. Дотоод scroll body ба доод үйлдлийн хэсэг тусдаа layout-тай. Mobile drag handle нь одоогоор дүрслэл бөгөөд жинхэнэ чирж өндрийг өөрчлөх gesture хэрэгжээгүй.

`ResizeObserver` нь map ба panel хэмжээ, window болон visual viewport resize, orientation өөрчлөлтийг дагаж `invalidateSize()` дуудна. Самбар нээх хаах үед requestAnimationFrame ашиглан Leaflet хэмжээг дахин зөв болгоно. Clear үйлдэл нь layer-уудыг цэвэрлэхээс map instance-г шинээр үүсгэхгүй.

Интерфэйсийн үндсэн фон 0F172A, карт 1E293B, border 334155, гол текст F8FAFC, хоёрдогч текст 94A3B8. Ногоон CTA дээр хар текст, destructive товч дээр улаан өнгийн хослол хэрэглэнэ. Mode сонголт таван тэнцүү баганатай; ихэнх интерактив control 44 pixel хүрэх хэмжээтэй. Focus outline, disabled төлөв, reduced motion дүрэм бий.

Самбар хаахад нээх товч руу, нээхэд хаах товч руу focus шилжүүлдэг. Escape нь самбар дотроос хаах боломжтой; aria label, aria controls, aria expanded, semantic main ба aside хэрэглэнэ. HTML нь `lang=mn`, viewport fit cover тохиргоотой. Browser accessibility scan-ийн тэг зөрчил нь шалгасан төлөвийн нотолгоо бөгөөд бүх боломжит screen reader хэрэглээг бүрэн баталгаажуулсан гэсэн үг биш.

Эх код: [map.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/MapComponent/map.tsx:91), [Map.css](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/MapComponent/Map.css), [Sidebar.css](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/SideBar/Sidebar.css), [Home.css](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/pages/Home/Home.css).

## 14 Ажиллуулах ба бүтээх тохиргоо

### 14 1 Backend тохиргоо

| Тохиргоо | Default | Зориулалт |
| --- | --- | --- |
| server.port | 5000 | HTTP сервер |
| DATASET_PATH | backend data доторх road graph | Ачаалах binary зам |
| DATASET_URL | Хоосон | Локал файл алга үед татах хаяг |
| ROUTING_WORKSPACES | 2 | Хайлтын төлөвийн тоо |
| Tomcat max threads | 8 | Request worker хязгаар |
| JMX ба banner | Унтраасан | Startup overhead багасгах |

`pom.xml` нь Java 21 орчин хэрэглэсэн ч `release 17` bytecode үүсгэнэ. Энэ нь одоогийн Spring Boot 2.7.5 дахь Spring scanner-тай нийцүүлэх сонголт. Preprocess profile-гүй package хийхэд GeoTools болон түүний JTS, HSQLDB dependency, raw dataset, BuildGraphTool runtime JAR дотор орохгүй.

Backend хавтаснаас dataset үүсгэх команд:

```sh
cd /home/enkush-3/Desktop/Git/mongolia_road_network/backend
MAVEN_OPTS='-Xmx1024m' mvn -Ppreprocess -DskipTests compile exec:java \
  -Dexec.args='shapefiles/gis_osm_roads_free_1.shp data/road_graph.bin.gz'
```

Бэлтгэсэн runtime үүсгээд ажиллуулах команд:

```sh
cd /home/enkush-3/Desktop/Git/mongolia_road_network/backend
./scripts/prepare_runtime.sh
./scripts/run_backend.sh
```

`prepare_runtime.sh` нь package, RuntimeTools compile, extract, CDS train дарааллаар ажиллана. `run_backend.sh` нь archive байгаа эсэхийг шалгаж extracted runtime ажиллуулна. Default Java flags нь Xms 64m, Xmx 256m, Serial GC, tiered level нэг, active processor хоёр, compact heap free ratio-тай. Эдгээр нь бага санах ойн startup ба runtime-ийн tradeoff сонголтууд.

### 14 2 Frontend тохиргоо

```sh
cd /home/enkush-3/Desktop/Git/mongolia_road_network/frontend
pnpm install --frozen-lockfile
pnpm dev --host 0.0.0.0
```

Хөгжүүлэлтийн frontend ердийн Vite порт 5173, API 5000 дээр ажиллана. `VITE_API_URL` нь build эсвэл dev орчны утга бөгөөд adapter-ийн API суурь хаягийг өөрчилнө. `vite.config.ts` дотор API proxy байхгүй; browser backend руу тусдаа origin-оор холбогдож CORS ашигладаг. Production bundle-д `localhost` үлдвэл тухайн browser ажиллаж буй компьютерийн localhost гэсэн утгатайг тохируулахдаа тооцох хэрэгтэй.

Build команд `pnpm build` нь эхлээд `tsc -b`, дараа нь Vite build ажиллуулна. `pnpm lint` нь ESLint. Backend-ийн `HomeController` GET root дээр `index` view нэр буцаадаг боловч одоогийн backend template файл байхгүй; React homepage-г энэ controller үйлчилж байна гэж үзэж болохгүй. Frontend тусдаа dev server эсвэл Nginx-ээр үйлчилнэ.

### 14 3 Docker тохиргооны бодит байдал

Backend Dockerfile нь Maven build stage болон Java 21 JRE Alpine runtime stage-тай. CDS-г final JVM дотор бэлтгэж, training helper-ийг дараа нь арилгана. Compose backend-д 512m memory limit, 5000 порт, `/app/data` volume, DATASET_PATH болон DATASET_URL өгсөн.

Frontend дээр бодит портын зөрүү байна. `frontend/Dockerfile` дотор Nginx 5137 дээр сонсож байхад `docker-compose.yaml` нь host 3000-ыг container 5173 руу холбосон. Эдгээрийг нэг портод нийцүүлэх шаардлагатай; одоогийн Nginx тохиргоог хадгалбал mapping нь `3000:5137` байх ёстой. Энэ тайлан зөрүүг тэмдэглэсэн бөгөөд кодыг өөрчлөөгүй.

Өмнөх хэмжилт хийх үед Docker daemon байхгүй байсан тул built Docker image-ийн end to end ажиллагаа батлагдаагүй. Санах ойн hard limit тестүүдийг Docker-оор бус systemd user service ба kernel cgroup v2 ашиглан хийсэн. Compose config уншигдсан эсэх нь image build, port, browser connectivity бүрэн ажилласантай адил шалгалт биш.

Эх код: [application.properties](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/resources/application.properties), [prepare_runtime.sh](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/scripts/prepare_runtime.sh), [run_backend.sh](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/scripts/run_backend.sh), [frontend Dockerfile](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/Dockerfile), [docker-compose.yaml](/home/enkush-3/Desktop/Git/mongolia_road_network/docker-compose.yaml).

## 15 Тест ба гүйцэтгэлийн нотолгоо

### 15 1 Юуг шалгасан байдаг вэ

Одоогийн `target/surefire-reports` XML үр дүнг нийлүүлэхэд 55 тест, failure тэг, error тэг, skipped тэг байна. Энэ тайланд өмнө хадгалагдсан үр дүнг уншиж баталгаажуулсан; тайлан бичихийн тулд бүх ачааллын тестийг шинээр ажиллуулаагүй. Тестийн эх код болон JSON нотолгоог хамтад нь ашиглав.

| Тестийн бүлэг | Гол шалгалт |
| --- | --- |
| CompactGraphTest | Contraction, cycle, direction, partial edge, reverse, E6 topology |
| DatasetInitializerTest | Redirect, atomic cache, эвдэрсэн таталт, missing dataset |
| WorkspaceAndRulesTest | Heap decrease key, queue wrap, stamp overflow, mode ба filter |
| Algorithm tests | Гурван алгоритмын нийтлэг хайлтын behavior |
| Controller tests | HTTP contract, validation, алгоритмын хариу |
| Model ба service tests | DTO, legacy model, facade, Spring context |
| Randomized graph checks | A star ба Dijkstra зай, heuristic consistency |

`verify_api.py` нь бодит HTTP серверт algorithm mode alias нийлсэн 32 хүсэлт, дөрвөн preset, алдаа ба alias, найман client-аар 40 Compare All зэрэгцээ хүсэлт шалгана. `verify_memory.py` нь systemd transient service, hard memory cap, swap тэг нөхцөлд startup, route, heap, RSS болон cgroup хэмжээг цуглуулна. Benchmark main классууд JUnit тестийн тоонд ордоггүй.

Frontend regression-ийн хадгалсан үр дүн зургаан viewport хамарсан: 320 x 568, 390 x 844, 767 x 1024, 768 x 1024, 1440 x 1000, 844 x 390. Самбарын гурван нээх хаах цикл, таван mode, алгоритм тус бүр, preset, manual coordinate, swap, visibility, drag, geolocation, clear, map tile coverage шалгасан гэж бүртгэгдсэн. Axe scan шалгасан төлөвүүдэд зөрчил тэг гэж гарсан.

### 15 2 Өгөгдөл ба санах ойн хэмжилт

| Хэмжигдэхүүн | Өмнөх | Одоогийн snapshot |
| --- | --- | --- |
| Disk dataset | Raw 62.77 MB | Binary 20.43 MB |
| Хайлтын орой | 1 934 136 | 182 129 |
| Чиглэлт ирмэг | 3 973 537 | 483 239 |
| Snap байрлал | 1 934 136 | 1 934 136 |
| Full GC дараах heap | 1267.4 MiB | Ойролцоогоор 91.8 MiB |
| Spring startup log | 23 792 ms | 1536 ээс 1765 ms |
| Executable JAR | 61.90 MB | 17.69 MB |

MB нь нэг сая байт, MiB нь 1 048 576 байт. Executable JAR-аас тусдаа CDS archive 31.25 MiB нэмэгдэнэ. Heap-ийн тоо нь primitive payload-тай адил биш, RSS мөн heap-ээс өөр. Хэмжилт нь тухайн Linux host ба Java 21.0.13.1 орчны ажиглалт; бүх төхөөрөмж дээр ижил тоо гарах баталгаа биш.

| Hard memory cap | Heap cap | TCP ready | Эхний Compare All |
| --- | --- | --- | --- |
| 512 MiB swap тэг | 256 MiB | 1838 ээс 2067 ms | 1922 ээс 2203 ms |
| 256 MiB swap тэг | 160 MiB | 1837 ээс 1921 ms | 1927 ээс 2011 ms |

512 MiB нөхцөлийн max cgroup 185.6 MiB, process RSS 210.0 MiB; 256 MiB нөхцөлийн max cgroup 182.5 MiB, RSS 207.1 MiB гэж нотолгоонд байна. Эдгээр нь өөр эх үүсвэр, sampling аргаар цуглуулсан peak үзүүлэлтүүд бөгөөд нэг агшны ижил хэмжүүр гэж тэнцүүлж болохгүй.

Spring-ийн log timer хоёр секундээс бага байсан ч процесс эхлээд TCP ready болох болон эхний хариу авах зарим sample хоёр секундээс давсан. Иймээс бүх cold startup ба эхний HTTP үргэлж хоёр секундээс бага гэсэн хатуу шаардлага батлагдаагүй. Dataset болон CDS файл OS cache-д байсан; анхны network таталтын хугацаа үүнд нэмэгдэнэ.

### 15 3 Алгоритм ба snapping хугацаа

Жишиг маршрут нь 47.921 106.918 координатаас 47.925 106.930 хүртэл, бүх замын горим. Шинэ benchmark нь warm хийсний дараах 100 standalone search sample ашигласан.

| Алгоритм | Search median | Search p95 | Замын урт | Expanded real node |
| --- | --- | --- | --- | --- |
| A star | 0.11 ms | 0.21 ms | 1243.1 m | 334 |
| Dijkstra | 0.55 ms | 0.68 ms | 1243.1 m | 1410 |
| BFS | 0.30 ms | 0.40 ms | 1247.1 m | 2144 |

Энэ sample дээр A star бага орой өргөжүүлж, Dijkstra-тай ижил урттай зам олсон. BFS-ийн hop зорилгоос шалтгаалан зай бага зэрэг урт байна. Өмнөх timer reconstruction хамарсан, шинэ timer зөвхөн search хэмжсэн тул хуучин шинэ тоог шууд end to end хурдны өсөлт гэж тайлбарлахгүй.

| Snapping mode | p50 миллисекунд | p95 миллисекунд | p99 миллисекунд |
| --- | --- | --- | --- |
| all | 0.010438 | 0.045250 | 0.172328 |
| walk | 0.008843 | 0.036911 | 0.129991 |
| bike | 0.007787 | 0.032889 | 0.122373 |
| transit | 0.008802 | 0.044541 | 0.136230 |
| car | 0.009174 | 0.041797 | 0.134244 |

Snapping benchmark нь seed 20261127, улс даяарх retained junction-ийн 1000 орчимд ойролцоогоор 33 метрийн perturbation, mode бүрт 500 warmup, 2000 хэмжилттэй. Бүх mode sample-ийн p99 нь 0.2 ms-ээс бага. Энэ нь алслагдсан дурын цэг эсвэл маш нарийн attribute filter-ийн worst case баталгаа биш.

Эх сурвалж: [PERFORMANCE.md](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/PERFORMANCE.md), [performance-summary.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/performance-summary.json), [memory-verification-final.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/memory-verification-final.json), [frontend-regression.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/frontend-regression.json), [verify_api.py](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/scripts/verify_api.py).

## 16 Одоогийн хязгаарлалт ба сайжруулах чиглэл

Энэ хэсэг нь тайлангийн шинжилгээнээс гарсан санал юм. Доорх өөрчлөлтүүдийг тайлан бэлтгэх ажлын хүрээнд хэрэгжүүлээгүй. Нэн түрүүнд хэрэглэгчид харагдах behavior болон API-ийн бодит чадварыг нийцүүлж, дараа нь бүтцийн цэгцлэлт хийх нь тохиромжтой.

| Асуудал | Бодит нөлөө | Сайжруулах чиглэл |
| --- | --- | --- |
| Docker frontend порт зөрсөн | Compose-оор интерфэйс хүрэхгүй байж болно | Nginx ба container mapping ижил болгох |
| Turn restriction хэрэгжээгүй | Checkbox бодит маршрут өөрчлөхгүй | UI дээр төлөвийг тодруулах эсвэл edge transition model нэмэх |
| Oneway checkbox filter биш | Хэрэглэгчийн хүлээлт зөрнө | Импортын чиглэл ба UI утгыг нийцүүлэх |
| Maxspeed нэр доод босго | Нэрээс өөр утгаар шүүнэ | Параметрийн тайлбар эсвэл нэрийг хувилбартай засах |
| Bridge tunnel literal yes | T зэрэг эх утга алдагдаж болно | Dataset schema-д тулгуурласан normalize |
| Surface substring fallback | Unpaved paved-д таарч болно | Тусдаа normalize vocabulary ашиглах |
| Vertex snapping | Сийрэг муруйн цэгт зайны зөрүү | Segment projection эсвэл илүү нягт geometry |
| Fetch cancellation байхгүй | Удаан хариу хуучин үр дүн харуулж болно | AbortController ба request ID |

HomePage endpoint өөрчлөгдөхөд map path цэвэрлэдэг боловч SideBar өөрийн `results` төлөвтэй. Map drag зэрэг гаднаас ирсэн өөрчлөлт дээр үр дүнгийн карт ба map үргэлж нэг хувилбарыг харж байгаа эсэхийг тусгайлан шалгаж, тооцоолсон endpoint signature-г үр дүнтэй хамт хадгалах боломжтой. Энэ нь статик кодоос ажигласан эрсдэл бөгөөд тайлангийн явцад дахин browser туршилтаар баталсан шинэ bug claim биш.

SideBar дотор control, preset, dialog, result card, fetch orchestration нэг файлд байна. Цааш EndpointFields, TravelModeSelector, FilterPanel, RouteResults, ManualCoordinateDialog зэрэг утга бүхий жижиг компонент болгон салгаж болно. Хайлтын зөв ажиллагааг өөрчлөхгүйгээр frontend-ийн унших, арчлахад хялбар байдлыг нэмэгдүүлэх ажил юм.

Legacy `Node`, `Edge`, `Response` болон unused map dependency-уудыг usage шалгасны дараа цэгцэлж болно. `pipeline.md`, frontend template README, root HomeController-ийн үүргийг одоогийн архитектуртай нийцүүлэх нь шинэ хөгжүүлэгчийг төөрөгдүүлэхийг багасгана. Одоогийн репозиторт хийсэн шалгалтаар ажилладаг CI workflow батлагдаагүй; Maven, frontend build ба lint-ийг CI-д оруулах нь дараагийн тусдаа ажил байж болно.

Замын бодит ETA гаргах бол edge тус бүрийн хурд, хөдөлгөөний нөхцөл болон objective-г өөрчилнө. Тэр үед A star heuristic ба хэмжилтийн гэрээг мөн шинэчлэх хэрэгтэй. Жинхэнэ нийтийн тээврийн маршрут бол буудал, чиглэл, timetable, transfer гэсэн өөр өгөгдлийн загвар шаардана. Зөвхөн mode нэр өөрчлөх нь эдгээр боломжийг хэрэгжүүлэхгүй.

Binary форматын class ordering, flags, dictionary semantics өөрчлөх бол version ба compatibility шийдэл шаардлагатай. Шинэ өгөгдөл бэлтгэсний дараа contraction, partial edge, one way, filter болон heuristic consistency тестүүдийг хамт ажиллуулж, өмнөх benchmark-тэй ижил аргачлалаар хэмжих нь зүйтэй.

## 17 Код унших дараалал ба нэр томьёо

### 17 1 Шинээр танилцах дараалал

1. Root README болон application properties уншиж порт, dataset, runtime нөхцөлийг ойлгоно.
2. HomePage, SideBar дахь runRouting, Waypoints дахь FindPath-ийг дагаж хэрэглэгчийн үйлдэл HTTP хүсэлт болохыг харна.
3. PathController-оос filter, snap, route, JSON дарааллыг уншина.
4. GraphService ба RoutingEngine-ээс backend-ийн үндсэн orchestration-ийг ойлгоно.
5. CompactRoadGraph ба SearchWorkspace-ээс массивын representation-ийг үзнэ.
6. Algorithm.findPath болон relax-ийг уншаад A star, Dijkstra, BFS-ийн хоёр flag-ийг харьцуулна.
7. SpatialGridIndex, Snap, SearchProblem-оос геометрийн дундах цэгийг хэрхэн холбодгийг үзнэ.
8. BuildGraphTool, CompactGraphBuilder, GraphIO-оос dataset хэрхэн бий болдгийг уншина.
9. GraphConfiguration болон RuntimeTools-оос startup ба санах ойн сонголтыг ойлгоно.
10. Graph болон controller тестүүдийг уншиж edge case-уудыг бодит жишээгээр бататгана.

Нэг маршрутыг эхнээс нь дагаж тайлбарлахад хэрэглэгч хоёр координат сонгоно, frontend query үүсгэнэ, controller координат шалгана, filter бэлдэнэ, grid ойр байрлал олно, SearchProblem virtual endpoint холбоно, pool workspace өгнө, Algorithm parent холбоос үүсгэнэ, RoutingEngine муруй сэргээнэ, controller JSON буцаана, adapter normalize хийнэ, Leaflet polyline зурна гэсэн дараалалтай.

### 17 2 Нэр томьёоны тайлбар

| Нэр | Энэ төсөл дэх утга |
| --- | --- |
| Node буюу орой | Хайлтын графын зангилаа |
| Directed edge | Зөвхөн нэг чиглэлээр зорчих холбоос |
| Geometry point | Замын муруйг хадгалсан завсрын координат |
| Topology | Аль орой аль ирмэгээр холбогдох бүтэц |
| CSR | Ирмэгүүдийг offset ба array-гаар хадгалах хэлбэр |
| Contraction | Салаалалтгүй тохирох завсрын оройг нэгтгэх |
| Snapping | Дарсан координатад ойр замын байрлал сонгох |
| Relaxation | Илүү бага өртөг олдвол distance ба parent шинэчлэх |
| Heuristic | Зорилгод хүрэх үлдсэн өртгийн доод үнэлгээ |
| Settled node | Дарааллаас гарч боловсруулагдсан орой |
| Workspace | Нэг хайлтын өөрчлөгдөх массивын багц |
| Pool | Хязгаартай workspace-уудыг дахин ашиглуулах зохицуулалт |
| E6 ба E7 | Координатыг аравтын зургаа эсвэл долоон орноор кодлох |
| CDS | JVM class metadata-г archive-аас дахин ашиглах механизм |
| RSS | Процессын resident physical memory хэмжүүр |
| p95 ба p99 | Sample-ийн 95 эсвэл 99 хувь нь багтсан хугацааны босго |

## 18 Файл бүрийн лавлах ба эх сурвалж

Доорх файлын нэрүүдийн холбоос нь шалгасан workspace дахь эх код руу заана. Нэг package-ийн урт нэрийг хүснэгт бүрт давтахгүйн тулд бүлгийн байрлалыг эхэнд заав. Мөрийн тоо нь шалгасан snapshot-ийн тоо бөгөөд шинэ өөрчлөлтөөр шилжиж болно.

### 18 1 Backend үндсэн оролт ба үйлчилгээ

Байрлал: `backend/src/main/java/algorithm/mongolia_road_network/`

| Файл | Мөр | Гол агуулга |
| --- | --- | --- |
| [MongoliaRoadNetworkApplication.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/MongoliaRoadNetworkApplication.java) | 15 | Spring үндсэн оролт. main нь bootstrapEarly дараа run дуудна. |
| [HomeController.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/controller/HomeController.java) | 13 | GET root дээр index view нэр буцаах хуучин MVC controller. |
| [PathController.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/controller/PathController.java) | 86 | GET path contract. Координат, filter, snap, алгоритмын жагсаалт, JSON. |
| [Edge.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/model/Edge.java) | 98 | Destination weight атрибуттай legacy model. Одоогийн hot path ашиглахгүй. |
| [Node.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/model/Node.java) | 25 | ID lat lon бүхий legacy model. Compact runtime оройг орлохгүй. |
| [PathResponse.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/model/PathResponse.java) | 27 | Одоогийн API координатын DTO. lat ба lng getter setter. |
| [Response.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/model/Response.java) | 26 | Integer path ба totalDistance бүхий хуучин DTO. Одоогийн RouteResult өөр. |
| [AStarAlgorithm.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/Algorithm/AStarAlgorithm.java) | 13 | Heap болон heuristic ашиглах flag сонгоно. |
| [Algorithm.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/Algorithm/Algorithm.java) | 50 | findPath ба relax доторх нийтлэг primitive хайлтын давталт. |
| [BreadthFirstSearchAlgorithm.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/Algorithm/BreadthFirstSearchAlgorithm.java) | 13 | FIFO сонгож нэг шилжилтийг нэг өртөг болгоно. |
| [DijkstraAlgorithm.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/Algorithm/DijkstraAlgorithm.java) | 13 | Heap ашиглаж heuristic унтраана. |
| [GraphService.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/service/GraphService.java) | 32 | snap ба route-г index болон engine рүү дамжуулах жижиг фасад. |

### 18 2 Graph package

Байрлал: `backend/src/main/java/algorithm/mongolia_road_network/graph/`

| Файл | Мөр | Гол агуулга |
| --- | --- | --- |
| [CompactGraphBuilder.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/CompactGraphBuilder.java) | 272 | Offline node ба segment буфер. build нь degree two contraction хийнэ. |
| [CompactRoadGraph.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/CompactRoadGraph.java) | 240 | CSR массивын эзэн. Scalar accessor, incoming индекс, heuristic, storageBytes. |
| [DatasetInitializer.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/DatasetInitializer.java) | 39 | Локал cache унших эсвэл HTTP татаж шалган нийтлэх load ажиллагаа. |
| [GraphConfiguration.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/GraphConfiguration.java) | 139 | Early loader future ба Spring bean wiring. graph index pool engine үүсгэнэ. |
| [GraphIO.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/GraphIO.java) | 254 | read write move. MRNG GZIP binary, delta stream, validation, atomic файл. |
| [IntVector.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/IntVector.java) | 26 | Offline growable int буфер. add get size array туслах ажиллагаа. |
| [RoadRules.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/RoadRules.java) | 121 | Class ID mode mask, speed parser, duration constant, Haversine зай. |
| [RouteFilter.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/RouteFilter.java) | 92 | Нэг хүсэлтийн нөхцөл. accepts нь тухайн ирмэгийг зөвшөөрөх эсэх. |
| [RouteResult.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/RouteResult.java) | 11 | Path distance duration computeMs visitedNodes бүхий үр дүнгийн record. |
| [RoutingEngine.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/RoutingEngine.java) | 101 | route нь algorithm сонгож, search хэмжээд, parent ба geometry сэргээнэ. |
| [SearchProblem.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/SearchProblem.java) | 111 | Virtual source goal, partial холбоос, same edge, target heuristic. |
| [SearchWorkspace.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/SearchWorkspace.java) | 125 | begin stamp, discover settle, indexed heap, circular queue массивууд. |
| [SearchWorkspacePool.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/SearchWorkspacePool.java) | 35 | acquire release. Нэгээс дөрвөн workspace-ийн bounded pool. |
| [Snap.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/Snap.java) | 26 | Node эсвэл geometry point match, edge offset метртэй record. |
| [SpatialGridIndex.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/main/java/algorithm/mongolia_road_network/graph/SpatialGridIndex.java) | 181 | Cell CSR ба mode cache. nearest нь ойр vertex олно. |

### 18 3 Frontend файлууд

Байрлал: `frontend/src/`

| Файл | Мөр | Гол агуулга |
| --- | --- | --- |
| [App.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/App.tsx) | 8 | Үндсэн HomePage компонентыг харуулна. |
| [Waypoints.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/api/Waypoints.tsx) | 125 | HTTP төрөл ба FindPath adapter. Query, fetch, response normalize. |
| [Map.css](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/MapComponent/Map.css) | 49 | Leaflet native control, attribution, popup ба custom map control хэв. |
| [map.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/MapComponent/map.tsx) | 529 | Imperative Leaflet lifecycle, маркер, tile, polyline, resize ба fitBounds. |
| [Sidebar.css](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/SideBar/Sidebar.css) | 320 | Самбарын control grid, card, footer, focus ба responsive styling. |
| [sidebar.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/SideBar/sidebar.tsx) | 828 | Mode algorithm filter preset manual input, runRouting ба result карт. |
| [Buttons.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/components/shared/Buttons.tsx) | 21 | Энгийн shared legacy button. Одоогийн Sidebar үндсэн control-д ашиглаагүй. |
| [main.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/main.tsx) | 9 | React createRoot ба StrictMode оролт. |
| [Home.css](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/pages/Home/Home.css) | 117 | Global theme, viewport map ба responsive overlay байрлал. |
| [Home.tsx](/home/enkush-3/Desktop/Git/mongolia_road_network/frontend/src/pages/Home/Home.tsx) | 121 | Endpoint, route, metadata, panel төлөв ба хүүхэд компонентын холбоос. |

### 18 4 Offline tool ба ажиллагааны скриптүүд

| Файл | Мөр | Гол агуулга |
| --- | --- | --- |
| [RuntimeTools.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/scripts/RuntimeTools.java) | 139 | Build helper. Boot JAR extract болон жижиг graph-аар CDS train. |
| [prepare_runtime.sh](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/scripts/prepare_runtime.sh) | 8 | Package, helper compile, extract, CDS training дараалал. |
| [run_backend.sh](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/scripts/run_backend.sh) | 11 | Бэлтгэсэн runtime ба archive-г бага санах ойн JVM flag-тай ажиллуулна. |
| [verify_api.py](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/scripts/verify_api.py) | 93 | Бодит HTTP matrix, aliases, errors, preset, concurrent Compare All. |
| [verify_memory.py](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/scripts/verify_memory.py) | 87 | Systemd cgroup hard cap дор startup, API, heap ба process хэмжинэ. |
| [BuildGraphTool.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/preprocess/java/algorithm/mongolia_road_network/tools/BuildGraphTool.java) | 98 | Preprocess profile-ийн CLI. Shapefile feature streaming ба binary output. |

### 18 5 Тест ба benchmark файлууд

Байрлал: `backend/src/test/java/algorithm/mongolia_road_network/`

| Файл | Мөр | Гол агуулга |
| --- | --- | --- |
| [HomeControllerTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/Controller/HomeControllerTest.java) | 42 | Legacy root controller-ийн MVC behavior. |
| [PathControllerTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/Controller/PathControllerTest.java) | 112 | Path endpoint contract, aliases, validation ба route output. |
| [MongoliaRoadNetworkApplicationTests.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/MongoliaRoadNetworkApplicationTests.java) | 16 | Spring context ба graph wiring smoke test. |
| [CompactGraphBenchmark.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/graph/CompactGraphBenchmark.java) | 77 | Бодит binary дээр warmed algorithm benchmark main. |
| [CompactGraphTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/graph/CompactGraphTest.java) | 190 | Contraction, geometry, reverse, IO, randomized heuristic, concurrency. |
| [DatasetInitializerTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/graph/DatasetInitializerTest.java) | 100 | HTTP redirect, corrupt payload, atomic cache, missing dataset. |
| [GraphFixtures.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/graph/GraphFixtures.java) | 63 | Тестийн жижиг graph үүсгэх helper. Өөрөө JUnit case биш. |
| [ModeSnapBenchmark.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/graph/ModeSnapBenchmark.java) | 40 | Таван mode-ийн nationwide snapping benchmark main. |
| [WorkspaceAndRulesTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/graph/WorkspaceAndRulesTest.java) | 85 | Heap, queue, stamp overflow, mode, filter, grid. |
| [EdgeTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/model/EdgeTest.java) | 53 | Legacy Edge атрибутын getter setter шалгалт. |
| [NodeTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/model/NodeTest.java) | 34 | Legacy Node утга ба getter шалгалт. |
| [PathResponseTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/model/PathResponseTest.java) | 37 | API coordinate DTO constructor getter setter шалгалт. |
| [AStarAlgorithmTests.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/service/Algorithm/AStarAlgorithmTests.java) | 8 | Нийтлэг кейсүүдийг A star дээр ажиллуулна. |
| [AlgorithmTests.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/service/Algorithm/AlgorithmTests.java) | 57 | Гурван concrete algorithm-д өвлөгдөх нийтлэг test case-ууд. |
| [BreadthFirstSearchAlgorithmTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/service/Algorithm/BreadthFirstSearchAlgorithmTest.java) | 8 | Нийтлэг кейсүүдийг BFS дээр ажиллуулна. |
| [DijkstraAlgorithmTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/service/Algorithm/DijkstraAlgorithmTest.java) | 8 | Нийтлэг кейсүүдийг Dijkstra дээр ажиллуулна. |
| [GraphServiceTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/service/GraphServiceTest.java) | 30 | Facade snapping ба routing ажиллагааны шалгалт. |

### 18 6 Нотолгооны файлууд

| Файл | Юуг бататгах эх сурвалж вэ |
| --- | --- |
| [COMPACT_GRAPH_FORMAT.md](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/COMPACT_GRAPH_FORMAT.md) | Binary формат, contraction, snapping, search дүрэм |
| [COMPACT_GRAPH_AUDIT.md](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/COMPACT_GRAPH_AUDIT.md) | Refactor-оос өмнөх API ба нийцлийн гэрээний аудит |
| [PERFORMANCE.md](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/PERFORMANCE.md) | Хэмжилтийн арга, үр дүн, хязгаар |
| [performance-summary.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/performance-summary.json) | Нэгтгэсэн тоон snapshot |
| [performance-baseline.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/performance-baseline.json) | Өмнөх хэрэгжилтийн baseline |
| [microbenchmark.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/microbenchmark.json) | Маршрут тооцооллын benchmark |
| [snapping-benchmark.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/snapping-benchmark.json) | Горим тус бүрийн snapping хэмжилт |
| [memory-verification-final.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/memory-verification-final.json) | Hard cap startup ба memory үр дүн |
| [api-verification-cds-256m.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/api-verification-cds-256m.json) | 256 MiB нөхцөл дэх HTTP ба concurrency |
| [api-verification-cds-512m.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/api-verification-cds-512m.json) | 512 MiB нөхцөл дэх HTTP ба concurrency |
| [frontend-regression.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/frontend-regression.json) | Browser regression-ийн хадгалсан үр дүн |
| [target/surefire-reports](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/target/surefire-reports) | Maven тестийн XML үр дүн |

Dataset snapshot-ийн SHA 256:

```text
cf69e8e86c0d86a799434ba1d5e69638ea418fc4b0ebed2ea5dd555a81c54c70
```
