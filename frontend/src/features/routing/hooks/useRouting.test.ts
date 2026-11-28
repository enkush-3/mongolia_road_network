import { act, renderHook } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { deferred, routeResponse } from '../../../test/deferred';
import { useRouting } from './useRouting';
import type { Endpoints } from '../types';

const endpoints: Endpoints = [[47.9, 106.9], [47.902, 106.902]];
let requests: ReturnType<typeof deferred<Response>>[];
let signals: AbortSignal[];
beforeEach(() => {
    requests = []; signals = [];
    // Intentionally ignore abort here: the monotonic ID must still reject late network callbacks.
    vi.stubGlobal('fetch', vi.fn((_url, options: RequestInit) => {
        const request = deferred<Response>(); requests.push(request); signals.push(options.signal as AbortSignal);
        return request.promise;
    }));
});

function setup() {
    const hook = renderHook(() => useRouting());
    act(() => hook.result.current.setPoints(endpoints));
    return hook;
}

describe('abortable routing state', () => {
    it.each(['drag', 'swap', 'clear', 'filter', 'algorithm'] as const)('%s invalidates pending paths and late responses', async action => {
        const { result } = setup();
        let running!: Promise<void>;
        act(() => { running = result.current.runRouting(); });
        act(() => {
            if (action === 'drag') result.current.setPoints([[47.91, 106.91], endpoints[1]]);
            if (action === 'swap') result.current.swap();
            if (action === 'clear') result.current.clear();
            if (action === 'filter') result.current.setFilters({ ...result.current.filters, surface: 'unpaved' });
            if (action === 'algorithm') result.current.selectAlgorithm('bfs');
        });
        expect(signals[0].aborted).toBe(true);
        await act(async () => { requests[0].resolve(routeResponse()); await running; });
        expect(result.current.results).toEqual({});
        expect(result.current.displayedResults).toEqual({});
        expect(result.current.loading).toBe(false);
        expect(result.current.errorMessage).toBeNull();
    });

    it('a newer calculation wins even when the older response arrives last', async () => {
        const { result } = setup();
        let older!: Promise<void>, newer!: Promise<void>;
        act(() => { older = result.current.runRouting(); });
        act(() => { newer = result.current.runRouting(); });
        expect(signals[0].aborted).toBe(true);
        await act(async () => { requests[1].resolve(routeResponse(300)); await newer; });
        await act(async () => { requests[0].resolve(routeResponse(100)); await older; });
        expect(result.current.results.astar?.distance).toBe(300);
        expect(result.current.loading).toBe(false);
    });

    it('a stale rejection cannot clear newer results or change loading', async () => {
        const { result } = setup();
        let older!: Promise<void>, newer!: Promise<void>;
        act(() => { older = result.current.runRouting(); });
        act(() => { newer = result.current.runRouting(); });
        await act(async () => { requests[0].reject(new Error('old failure')); await older; });
        expect(result.current.loading).toBe(true);
        expect(result.current.errorMessage).toBeNull();
        await act(async () => { requests[1].resolve(routeResponse()); await newer; });
        expect(result.current.results.astar).toBeDefined();
    });

    it('moving an endpoint clears completed result cards and map paths together', async () => {
        const { result } = setup();
        let running!: Promise<void>;
        act(() => { running = result.current.runRouting(); });
        await act(async () => { requests[0].resolve(routeResponse()); await running; });
        expect(result.current.results.astar).toBeDefined();
        act(() => result.current.setPoints([[48, 107], endpoints[1]]));
        expect(result.current.results).toEqual({});
        expect(result.current.displayedResults).toEqual({});
    });

    it('visibility changes reuse results without issuing another request', async () => {
        const { result } = setup(); let running!: Promise<void>;
        act(() => { running = result.current.runRouting(); });
        await act(async () => { requests[0].resolve(routeResponse()); await running; });
        act(() => result.current.toggleVisibility('astar'));
        expect(result.current.results.astar).toBeDefined();
        expect(result.current.displayedResults).toEqual({});
        act(() => result.current.toggleVisibility('astar'));
        expect(result.current.displayedResults.astar).toBeDefined();
        expect(requests).toHaveLength(1);
    });

    it('unmount aborts work and ignores late completions', async () => {
        const { result, unmount } = setup(); let running!: Promise<void>;
        act(() => { running = result.current.runRouting(); }); unmount();
        expect(signals[0].aborted).toBe(true);
        await act(async () => { requests[0].resolve(routeResponse()); await running; });
    });

    it('clearing A preserves B without relabeling it as A', () => {
        const { result } = setup();
        act(() => result.current.setPoints([null, endpoints[1]]));
        expect(result.current.points).toEqual([null, endpoints[1]]);
        expect(result.current.activeTarget).toBe('start');
    });

    it('late geolocation cannot repopulate endpoints after Clear', async () => {
        let success!: PositionCallback;
        vi.stubGlobal('navigator', { geolocation: { getCurrentPosition: vi.fn(callback => { success = callback; }) } });
        const { result } = setup(); let locating!: Promise<unknown>;
        act(() => { locating = result.current.locate(); });
        act(() => result.current.clear());
        await act(async () => {
            success({ coords: { latitude: 47.9, longitude: 106.9 } } as GeolocationPosition); await locating;
        });
        expect(result.current.points).toEqual([null, null]);
    });
});
