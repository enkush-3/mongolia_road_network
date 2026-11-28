import type { AlgorithmResult, Coordinate, PathRequest, RouteSegment, RoutingResults } from '../types';

const API_BASE = import.meta.env.DEV ? '' : (import.meta.env.VITE_API_URL || '').replace(/\/$/, '');
function record(value: unknown): Record<string, unknown> {
    return value !== null && typeof value === 'object' ? value as Record<string, unknown> : {};
}
function coordinate(value: unknown): Coordinate | null {
    const p = record(value);
    const lat = Array.isArray(value) ? value[0] : p.lat ?? p.latitude;
    const lng = Array.isArray(value) ? value[1] : p.lng ?? p.lon ?? p.longitude;
    return typeof lat === 'number' && typeof lng === 'number' && Number.isFinite(lat) && Number.isFinite(lng)
        ? [lat, lng] : null;
}
function nonnegative(value: unknown): number | undefined {
    return typeof value === 'number' && Number.isFinite(value) && value >= 0 ? value : undefined;
}
export function normalizeResults(value: unknown, algorithms: PathRequest['algorithms']): RoutingResults {
    const data = record(value);
    const results: RoutingResults = {};
    for (const key of algorithms) {
        // Missing Compare All members must not copy the top-level primary route.
        const raw = record(data[key] ?? (algorithms.length === 1 ? data : undefined));
        if (!Array.isArray(raw.path)) continue;
        const path = raw.path.map(coordinate).filter((p): p is Coordinate => p !== null);
        if (!path.length) continue;
        const distance = nonnegative(raw.total_distance ?? raw.distance) ?? 0;
        const result: AlgorithmResult = {
            path, distance, time: nonnegative(raw.total_time ?? raw.time) ?? distance / (40 / 3.6),
            executionTimeMs: nonnegative(raw.execution_time_ms), nodeCount: nonnegative(raw.node_count) ?? path.length,
        };
        if (Array.isArray(raw.segments)) {
            result.segments = raw.segments.flatMap(value => {
                const leg = record(value);
                const modes = ['all', 'walking', 'cycling', 'transit', 'driving', 'connector'];
                if (!modes.includes(String(leg.mode)) || !Array.isArray(leg.path)) return [];
                const points = leg.path.map(coordinate).filter((p): p is Coordinate => p !== null);
                return points.length < 2 ? [] : [{ mode: leg.mode as RouteSegment['mode'], path: points,
                    distance: nonnegative(leg.distance) ?? 0, time: nonnegative(leg.duration ?? leg.time) ?? 0, mapped: leg.mapped !== false }];
            });
        }
        result.startGap = nonnegative(raw.start_gap_m);
        result.endGap = nonnegative(raw.end_gap_m);
        results[key] = result;
    }
    return results;
}
export async function findPath(request: PathRequest, signal: AbortSignal): Promise<RoutingResults> {
    const { start, end, algorithms, filters } = request;
    const params = new URLSearchParams({
        start_lat: String(start[0]), start_lon: String(start[1]),
        end_lat: String(end[0]), end_lon: String(end[1]), algo: algorithms.join(','),
    });
    if (filters.mode !== 'all') params.set('mode', filters.mode);
    if (filters.fclass.length) params.set('fclass', filters.fclass.join(','));
    if (filters.minSpeed) params.set('min_speed', filters.minSpeed);
    if (filters.surface) params.set('surface', filters.surface);
    if (filters.access) params.set('access', filters.access);
    if (filters.bridge) params.set('bridge', 'true');
    if (filters.tunnel) params.set('tunnel', 'true');
    const response = await fetch(`${API_BASE}/path?${params}`, { signal });
    if (!response.ok) {
        if (response.status === 404) throw new Error('Сонгосон замын сүлжээнд холбогдсон маршрут олдсонгүй. Цэг эсвэл шүүлтүүрээ өөрчилнө үү.');
        const error = record(await response.json().catch(() => ({}))).error;
        throw new Error(typeof error === 'string' ? error : `HTTP ${response.status}`);
    }
    return normalizeResults(await response.json(), algorithms);
}
