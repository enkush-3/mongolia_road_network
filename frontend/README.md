# Mongolia Road Network frontend

React + TypeScript + Leaflet. Node.js 24+, pnpm 11.2.2.

```sh
pnpm install --frozen-lockfile
pnpm dev --host 127.0.0.1 --port 5173
pnpm test
pnpm lint
pnpm build
```

`src/features/routing/hooks/useRouting.ts` owns endpoints, filters, results and request cancellation. `src/features/map/hooks/useLeafletMap.ts` owns Leaflet lifecycle and layers; components contain presentation only.

Development uses the Vite `/path` proxy. Production uses `VITE_API_URL` when supplied at build time, otherwise the same-origin Nginx `/path` proxy. The frontend container listens on port 80.

For browser regression tests, prepare the backend runtime first, run `pnpm exec playwright install chromium`, then `pnpm test:browser`. Installed Chrome can be selected with `PLAYWRIGHT_CHANNEL=chrome`.

See the [project README](../README.md) for the dataset, backend, Docker, API and verification details.
