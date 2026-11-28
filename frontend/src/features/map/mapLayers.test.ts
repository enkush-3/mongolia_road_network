import L from 'leaflet';
import { afterEach, expect, it, vi } from 'vitest';
import { drawRoutes } from './mapLayers';
import type { AlgorithmResult, RoutingResults } from '../routing/types';

afterEach(() => vi.restoreAllMocks());
it('draws equal-width colored lanes with dashes determined by travel leg, not algorithm', () => {
    const line = { bindPopup: vi.fn(), bindTooltip: vi.fn(), addTo: vi.fn() };
    line.bindPopup.mockReturnValue(line); line.bindTooltip.mockReturnValue(line);
    const polyline = vi.spyOn(L, 'polyline').mockReturnValue(line as unknown as L.Polyline);
    const map = { latLngToLayerPoint: ([lat,lng]: [number,number]) => ({x:lng,y:lat}),
        layerPointToLatLng: ({x,y}: {x:number;y:number}) => ({lat:y,lng:x}) } as unknown as L.Map;
    const result: AlgorithmResult = { path:[[0,0],[0,100],[0,200]],distance:200,time:100,
        segments:[{mode:'driving',path:[[0,0],[0,100]],distance:100,time:10,mapped:true},
            {mode:'walking',path:[[0,100],[0,200]],distance:100,time:90,mapped:true}] };
    const results: RoutingResults = { astar:result, dijkstra:result, bfs:result };
    drawRoutes({clearLayers:vi.fn()} as unknown as L.LayerGroup,results,map);
    expect(polyline).toHaveBeenCalledTimes(6);
    const calls=polyline.mock.calls;
    const driving=calls.filter(([,o])=>o?.className?.includes('driving'));
    const walking=calls.filter(([,o])=>o?.className?.includes('walking'));
    expect(driving).toHaveLength(3); expect(walking).toHaveLength(3);
    expect(driving.every(([,o])=>o?.dashArray===undefined)).toBe(true);
    expect(walking.every(([,o])=>o?.dashArray==='7 6')).toBe(true);
    expect(new Set(driving.map(([,o])=>o?.color)).size).toBe(3);
    expect(new Set(driving.map(([,o])=>o?.weight))).toEqual(new Set([3.5]));
    expect(result.path).toEqual([[0,0],[0,100],[0,200]]);
});
