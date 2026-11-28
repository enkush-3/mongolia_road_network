import L from "leaflet";
import { renderToStaticMarkup } from "react-dom/server";
import { Layers, Map, Minus, Moon, Plus, Satellite, X } from "lucide-react";
import { ALGO_STYLES, formatDuration } from "../routing/constants";
import type { AlgorithmKey, RoutingResults } from "../routing/types";
import { offsetPath, ROUTE_LANES, sharedEdges } from './routeGeometry';

export function createPinIcon(type: "start" | "end") {
    const isStart = type === "start";
    const bg = isStart ? "#10b981" : "#ef4444";
    const label = isStart ? "A" : "B";
    const shadowColor = isStart ? "rgba(16, 185, 129, 0.45)" : "rgba(239, 68, 68, 0.45)";

    // Precision SVG teardrop pin:
    // The 34px pin sits in a 44px touch target without shifting its ground contact.
    // Sharp bottom ground contact tip is precisely at (17, 42).
    // The centered pin tip is at [22, 42] within the touch target.
    // Zero internal CSS translation/rotation ensures sub-pixel accuracy with no offset.
    const html = `
        <div style="width: 44px; height: 44px; display: flex; justify-content: center; position: relative; cursor: grab; user-select: none;">
            <svg width="34" height="44" viewBox="0 0 34 44" fill="none" xmlns="http://www.w3.org/2000/svg" style="display: block; overflow: visible;">
                <defs>
                    <filter id="pin-shadow-${type}" x="-25%" y="-15%" width="150%" height="150%">
                        <feDropShadow dx="0" dy="2" stdDeviation="2" flood-color="${shadowColor}" />
                    </filter>
                </defs>
                <!-- Ground Contact Shadow -->
                <ellipse cx="17" cy="42" rx="7" ry="2.2" fill="rgba(0, 0, 0, 0.35)" />
                <!-- Teardrop Pin Shape -->
                <path d="M 17 42 C 14 36, 3 26, 3 16 A 14 14 0 1 1 31 16 C 31 26, 20 36, 17 42 Z"
                      fill="${bg}"
                      stroke="#ffffff"
                      stroke-width="2.5"
                      stroke-linejoin="round"
                      filter="url(#pin-shadow-${type})" />
                <!-- Letter Label -->
                <text x="17" y="16.5"
                      fill="#020617"
                      font-size="14"
                      font-weight="900"
                      font-family="system-ui, -apple-system, sans-serif"
                      text-anchor="middle"
                      dominant-baseline="central">${label}</text>
            </svg>
        </div>
    `;

    return L.divIcon({
        className: `custom-pin-marker pin-${type}`,
        html,
        iconSize: [44, 44],
        iconAnchor: [22, 42],
        popupAnchor: [0, -42],
    });
}

export function initializeBaseLayers(map: L.Map) {
    const zoom = L.control.zoom({ position: 'topright',
        zoomInText: renderToStaticMarkup(<Plus size={20} strokeWidth={1.75} aria-hidden="true" />),
        zoomOutText: renderToStaticMarkup(<Minus size={20} strokeWidth={1.75} aria-hidden="true" />),
        zoomInTitle: 'Томруулах', zoomOutTitle: 'Жижигрүүлэх',
    }).addTo(map);
    zoom.getContainer()?.querySelectorAll('a').forEach(button => button.setAttribute('aria-label', button.title));
    const osmAttribution = '&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noreferrer">OpenStreetMap</a> contributors';
    const dark = L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', { attribution: osmAttribution, maxZoom: 19, className: 'dark-tiles' });
    const osm = L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', { attribution: osmAttribution, maxZoom: 19 });
    const streets = L.tileLayer('https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/{z}/{y}/{x}', { attribution: 'Tiles &copy; Esri', maxZoom: 19, maxNativeZoom: 18 });
    const satellite = L.tileLayer('https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}', { attribution: 'Tiles &copy; Esri &mdash; Source: Esri, Maxar, Earthstar Geographics', maxZoom: 19, maxNativeZoom: 18 });
    dark.addTo(map);
    const layers = L.control.layers({
        [renderToStaticMarkup(<><Moon size={16} aria-hidden="true" /><span>Бараан зураг</span></>)]: dark,
        [renderToStaticMarkup(<><Map size={16} aria-hidden="true" /><span>OpenStreetMap</span></>)]: osm,
        [renderToStaticMarkup(<><Map size={16} aria-hidden="true" /><span>Гудамж</span></>)]: streets,
        [renderToStaticMarkup(<><Satellite size={16} aria-hidden="true" /><span>Хиймэл дагуул</span></>)]: satellite,
    }, undefined, { position: 'topright' }).addTo(map);
    const toggle = layers.getContainer()?.querySelector<HTMLAnchorElement>('.leaflet-control-layers-toggle');
    if (toggle) {
        toggle.innerHTML = renderToStaticMarkup(<Layers size={20} strokeWidth={1.75} aria-hidden="true" />);
        toggle.title = 'Газрын зургийн давхарга';
        toggle.setAttribute('aria-label', toggle.title);
    }
    map.on('popupopen', (event: L.PopupEvent) => {
        const close = event.popup.getElement()?.querySelector<HTMLAnchorElement>('.leaflet-popup-close-button');
        if (close) {
            close.innerHTML = renderToStaticMarkup(<X size={20} strokeWidth={1.75} aria-hidden="true" />);
            close.setAttribute('aria-label', 'Маршрутын мэдээллийг хаах');
        }
    });
}

export function drawRoutes(layer: L.LayerGroup, results: RoutingResults, map: L.Map) {
    layer.clearLayers();
    const entries = (Object.entries(results) as [AlgorithmKey, NonNullable<RoutingResults[AlgorithmKey]>][])
        .sort(([a], [b]) => ALGO_STYLES[a].zIndexOffset - ALGO_STYLES[b].zIndexOffset);
    const shared = sharedEdges(entries.map(([key, result]) => ({ key, path: result.path })));
    for (const [key, result] of entries) {
        if (result.path.length < 2) continue;
        const style = ALGO_STYLES[key];
        const legs = result.segments?.length ? result.segments : [{ mode: 'all', path: result.path, mapped: true }];
        for (const leg of legs) {
            const walking = leg.mode === 'walking' || leg.mode === 'connector';
            const path = offsetPath(leg.path, ROUTE_LANES[key], shared,
                p => map.latLngToLayerPoint(p), p => { const ll = map.layerPointToLatLng(L.point(p.x, p.y)); return [ll.lat, ll.lng]; });
            const line = L.polyline(path, { color: style.color, weight: style.weight, opacity: .95,
                dashArray: leg.mode === 'connector' ? '2 7' : walking ? '7 6' : undefined, lineCap: 'round', lineJoin: 'round',
                className: `route-line route-algo-${key} route-mode-${leg.mode}` });
            const distance = (result.distance / 1000).toFixed(2);
            line.bindPopup(`<div class="map-popup-card">
                <div class="popup-header" style="border-left:4px solid ${style.color}"><strong>${style.label}</strong> · ${walking ? (leg.mapped ? 'Явган хэсэг' : 'Цэгтэй ойролцоо холболт') : 'Үндсэн зам'}</div>
                <div class="popup-grid">
                    <div><span>Зай:</span> <b>${distance} км</b></div>
                    <div><span>Хугацаа:</span> <b>${formatDuration(result.time)}</b></div>
                    <div><span>Бодолт:</span> <b>${result.executionTimeMs ?? '—'} ms</b></div>
                    <div><span>Оройн тоо:</span> <b>${result.nodeCount ?? result.path.length}</b></div>
                </div></div>`, { className: 'custom-leaflet-popup' });
            line.bindTooltip(`<b>${style.label}</b> маршрут (${distance} км)`, { sticky: true, direction: 'top', className: 'custom-leaflet-tooltip' });
            line.addTo(layer);
        }
    }
}
