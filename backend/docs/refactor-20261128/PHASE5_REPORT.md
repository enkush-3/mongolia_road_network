# Phase 5: CI ба бүрэн локал шалгалт

2026-11-28. Phase 1–5-ийн засварыг локал орчинд дахин шалгасан; шалгасан хүрээнд regression илрээгүй.

## CI

Шинэ [ci.yml](/home/enkush-3/Desktop/Git/mongolia_road_network/.github/workflows/ci.yml) нь push, pull request болон manual dispatch үед хоёр job ажиллуулна:

- Backend: Temurin Java 21, Maven cache, `backend/` дотор `mvn -B test`.
- Frontend: Node 24, pnpm 11.2.2, frozen lockfile install, lint, 23 unit test, production build.

Workflow нь read-only repository permission болон job тус бүрийн 15 минутын timeout-тай. Unit тестүүд хиймэл граф/түр файл ашигладаг тул CI-д ignored shapefile эсвэл бодит binary dataset шаардахгүй. `actionlint` workflow-г алдаагүй гэж шалгасан. Remote GitHub Actions run эхлүүлээгүй.

## Локал үр дүн

| Команд / шалгалт | Үр дүн |
| --- | --- |
| Java 21 дээр `mvn clean test` | **57 тэнцсэн; failure 0, error 0, skipped 0** |
| `pnpm install --frozen-lockfile` | Тэнцсэн, lockfile өөрчлөгдөөгүй |
| `pnpm lint` | **0 error, 0 warning**; `--max-warnings 0` мөрдүүлнэ |
| `pnpm build` | **0 error, 0 warning** |
| `pnpm test` | **23 тэнцсэн** |
| `PLAYWRIGHT_CHANNEL=chrome pnpm test:browser` | **8 тэнцсэн**, зургаан viewport |
| Production preview браузерын шалгалт | Бодит route, A*/Dijkstra ижил зай, 6 polyline, zoom/layer control; JS exception 0 |
| `actionlint .github/workflows/ci.yml` | Тэнцсэн |
| `docker compose config -q`, `git diff --check` | Тэнцсэн |

Шаардсан regression тестүүд: [RouteFilterTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/graph/RouteFilterTest.java) нь paved/unpaved, бүтэн token, `T`/`yes`/`true`/`1` parsing, NaN/Infinity/negative speed-ийг; [PathControllerTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/controller/PathControllerTest.java) нь invalid `maxspeed`/`min_speed` HTTP 400 болон alias precedence-ийг; [CorsConfigurationTest.java](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/src/test/java/algorithm/mongolia_road_network/controller/CorsConfigurationTest.java) нь configured origin зөвшөөрөх, unknown origin/HTTP method хориглохыг шалгана.

Vite-ийн 580.08 kB нэг chunk-ийн warning-ийг React болон Leaflet-ийг тусдаа bundle болгох замаар шийдсэн. Default warning threshold хэвээр: application **53.09 kB**, Leaflet **148.82 kB**, React **377.55 kB**. Алгоритмын код өөрчлөгдөөгүй; [core-preservation.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/core-preservation.json) болон [RAM/startup хэмжилт](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/memory-verification.json) нь Phase 1–4-ийн dataset, backend source-д хамаарна.

## Файлуудын яг жагсаалт

Phase 1 эхлэхийн өмнөх source snapshot-тай харьцуулбал **21 устгасан, 9 шилжүүлсэн, 44 үүсгэсэн, 19 өөрчилсөн** source/config/evidence файл. Шинэ backend graph engine-ийг өмнө нь хийсэн тул энэ ажлын шинэ файл гэж тооцоогүй. Таван raw resource-ийн устгалтыг Git HEAD-тай давхар тулгасан. Урьд untracked байсан `Map.css`-ийн устгалт багтсан. Runtime dataset дахин үүсгэсэн үйлдэл тусад нь бүртгэгдсэн.

Бүх файлын өмнөх/шинэ зам: [FILE_CHANGES.md](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/FILE_CHANGES.md). Machine-readable: [file-changes.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/file-changes.json).

## Dependency цэвэрлэгээ

Unused npm dependency **8** хассан: `@deck.gl/react`, `@react-google-maps/api`, `@types/mapbox-gl`, `deck.gl`, `mapbox-gl`, `maplibre-gl`, `react-leaflet`, `react-map-gl`. `@types/leaflet`-ийг devDependencies руу шилжүүлсэн. Runtime-д React, React DOM, Leaflet, Lucide үлдсэн.

Maven dependency-г төслөөс бүрэн устгаагүй. Compact refactor-ийн өмнөх алхамд `org.geotools:gt-shapefile`, `org.geotools:gt-main`, `org.geotools:gt-epsg-hsql`-ийг runtime classpath-аас гаргаж, зөвхөн offline `preprocess` profile-д хадгалсан; JTS/HSQLDB мөн runtime JAR-д орохгүй. Phase 5 шинэ dependency нэмээгүй, хасаагүй.

## Хязгаар

Docker daemon байхгүй тул container image build шалгагдаагүй. GitHub дээр CI ажиллах үр дүнг локал баталгаажуулалт гэж тооцоогүй. Локал командын нэгтгэсэн evidence: [phase5-verification.json](/home/enkush-3/Desktop/Git/mongolia_road_network/backend/docs/refactor-20261128/phase5-verification.json).

Тохиргооны эх баримт: [setup-java](https://github.com/actions/setup-java), [setup-node](https://github.com/actions/setup-node), [Rolldown code splitting](https://rolldown.rs/reference/OutputOptions.codeSplitting).
