import { describe, expect, it } from 'vitest';
import { edgeKey, offsetPath, sharedEdges } from './routeGeometry';
import type { Coordinate } from '../routing/types';
const project = ([x,y]: Coordinate) => ({x,y});
const unproject = ({x,y}: {x:number;y:number}): Coordinate => [x,y];

describe('parallel comparison routes', () => {
    const path: Coordinate[] = [[0,0],[100,0],[200,0]];
    it('separates shared lines without changing source coordinates', () => {
        const shared=sharedEdges([{key:'astar',path},{key:'dijkstra',path},{key:'bfs',path}]);
        expect(offsetPath(path,-6,shared,project,unproject)).toEqual([[0,-6],[100,-6],[200,-6]]);
        expect(offsetPath(path,6,shared,project,unproject)).toEqual([[0,6],[100,6],[200,6]]);
        expect(path).toEqual([[0,0],[100,0],[200,0]]);
    });
    it('uses the same side for reversed shared geometry', () => {
        const reverse=[...path].reverse();
        const shared=sharedEdges([{key:'astar',path},{key:'bfs',path:reverse}]);
        expect(offsetPath(reverse,6,shared,project,unproject)).toEqual([[200,6],[100,6],[0,6]]);
    });
    it('does not shift unique routes or count repeated legs as multiple algorithms', () => {
        expect(sharedEdges([{key:'astar',path},{key:'astar',path}]).size).toBe(0);
        expect(offsetPath(path,6,new Set(),project,unproject)).toEqual(path);
        expect(edgeKey(path[0],path[1])).toBe(edgeKey(path[1],path[0]));
    });
    it('bounds corner offsets to avoid spikes', () => {
        const corner: Coordinate[]=[[0,0],[100,0],[100,100]];
        const shared=sharedEdges([{key:'astar',path:corner},{key:'bfs',path:corner}]);
        const shifted=offsetPath(corner,6,shared,project,unproject);
        expect(Math.hypot(shifted[1][0]-100,shifted[1][1])).toBeLessThanOrEqual(12);
    });
});
