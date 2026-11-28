import { describe, expect, it, vi } from 'vitest';
import { findPath, normalizeResults } from './routingApi';
import { DEFAULT_FILTERS } from '../constants';

describe('routing HTTP contract', () => {
    it('preserves walking legs and remaining endpoint gaps', () => {
        const result=normalizeResults({astar:{path:[[1,2],[3,4]],distance:200,start_gap_m:3,end_gap_m:10,
            segments:[{mode:'driving',path:[[1,2],[2,3]],distance:100,duration:9,mapped:true},
                {mode:'walking',path:[[2,3],[3,4]],distance:100,duration:72,mapped:true}]}},['astar']);
        expect(result.astar?.segments?.map(leg=>leg.mode)).toEqual(['driving','walking']);
        expect(result.astar?.segments?.[1].time).toBe(72);
        expect(result.astar?.endGap).toBe(10);
    });
    it('uses the dev proxy, canonical minimum speed and caller abort signal', async () => {
        const fetch = vi.fn().mockResolvedValue(new Response(JSON.stringify({ astar: { path: [[1, 2], [3, 4]], distance: 100 } })));
        vi.stubGlobal('fetch', fetch);
        const controller = new AbortController();
        await findPath({ start: [1, 2], end: [3, 4], algorithms: ['astar'], filters: { ...DEFAULT_FILTERS, minSpeed: '40', surface: 'unpaved', bridge: true } }, controller.signal);
        const [url, options] = fetch.mock.calls[0];
        expect(url.startsWith('/path?')).toBe(true);
        const query = new URL(url, 'http://localhost').searchParams;
        expect(query.get('min_speed')).toBe('40');
        expect(query.get('surface')).toBe('unpaved');
        expect(query.get('bridge')).toBe('true');
        expect(query.has('oneway')).toBe(false);
        expect(query.has('turn_restriction')).toBe(false);
        expect(query.has('waypoints')).toBe(false);
        expect(options.signal).toBe(controller.signal);
    });
    it('does not invent a failed Compare All member from the primary path', () => {
        const row = { path: [{ lat: 1, lng: 2 }], total_distance: 100, total_time: 10, node_count: 3 };
        const result = normalizeResults({ astar: row, ...row }, ['astar', 'dijkstra', 'bfs']);
        expect(Object.keys(result)).toEqual(['astar']);
        expect(result.astar?.path).toEqual([[1, 2]]);
    });
    it('supports legacy coordinate and metric aliases for a single result', () => {
        const result = normalizeResults({ path: [{ latitude: 1, longitude: 2 }, { lat: 3, lon: 4 }], distance: 100, time: 20 }, ['bfs']);
        expect(result.bfs).toMatchObject({ path: [[1, 2], [3, 4]], distance: 100, time: 20 });
    });
    it('preserves backend validation messages and HTTP failures', async () => {
        vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response(JSON.stringify({ error: 'Invalid speed' }), { status: 400 })));
        await expect(findPath({ start: [1, 2], end: [3, 4], algorithms: ['astar'], filters: DEFAULT_FILTERS }, new AbortController().signal)).rejects.toThrow('Invalid speed');
    });
    it('uses the configured production API and falls back to the same-origin Nginx proxy', async () => {
        vi.resetModules();
        vi.stubEnv('DEV', false);
        vi.stubEnv('VITE_API_URL', 'https://roads.example.test/');
        const fetch = vi.fn().mockImplementation(() => Promise.resolve(new Response('{}')));
        vi.stubGlobal('fetch', fetch);
        const request = { start: [1, 2] as [number, number], end: [3, 4] as [number, number], algorithms: ['astar' as const], filters: DEFAULT_FILTERS };
        await (await import('./routingApi')).findPath(request, new AbortController().signal);
        expect(fetch.mock.calls[0][0]).toMatch(/^https:\/\/roads.example.test\/path\?/);
        vi.resetModules();
        vi.stubEnv('VITE_API_URL', '');
        await (await import('./routingApi')).findPath(request, new AbortController().signal);
        expect(fetch.mock.calls[1][0]).toMatch(/^\/path\?/);
    });
});
