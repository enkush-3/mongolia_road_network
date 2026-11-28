import type { AlgorithmKey, Coordinate } from '../routing/types';

export interface ScreenPoint { x: number; y: number }
export const ROUTE_LANES: Record<AlgorithmKey, number> = { astar: -6, dijkstra: 0, bfs: 6 };
const pointKey = (p: Coordinate) => `${p[0].toFixed(6)},${p[1].toFixed(6)}`;
export function edgeKey(a: Coordinate, b: Coordinate): string {
    const x = pointKey(a), y = pointKey(b);
    return x < y ? `${x}|${y}` : `${y}|${x}`;
}
export function sharedEdges(routes: { key: AlgorithmKey; path: Coordinate[] }[]): Set<string> {
    const owners = new Map<string, Set<AlgorithmKey>>();
    for (const { key, path } of routes) for (let i = 1; i < path.length; i++) {
        const edge = edgeKey(path[i - 1], path[i]);
        if (!owners.has(edge)) owners.set(edge, new Set());
        owners.get(edge)!.add(key);
    }
    return new Set([...owners].filter(([, keys]) => keys.size > 1).map(([edge]) => edge));
}

/** Screen-space separation changes drawing only; API coordinates and distances stay intact. */
export function offsetPath(path: Coordinate[], pixels: number, shared: Set<string>,
    project: (p: Coordinate) => ScreenPoint, unproject: (p: ScreenPoint) => Coordinate): Coordinate[] {
    if (!pixels || path.length < 2) return path;
    const points = path.map(project);
    const normals = points.slice(1).map((b, i) => {
        if (!shared.has(edgeKey(path[i], path[i + 1]))) return null;
        const a = points[i], dx = b.x - a.x, dy = b.y - a.y, length = Math.hypot(dx, dy);
        if (length < .001) return null;
        const sign = pointKey(path[i]) < pointKey(path[i + 1]) ? 1 : -1;
        return { x: -dy / length * sign, y: dx / length * sign };
    });
    return points.map((p, i) => {
        const sides = [normals[i - 1], normals[i]].filter((n): n is ScreenPoint => n != null);
        if (!sides.length) return path[i];
        const n = { x: sides.reduce((s, v) => s + v.x, 0) / sides.length,
            y: sides.reduce((s, v) => s + v.y, 0) / sides.length };
        const dot = n.x * sides[0].x + n.y * sides[0].y;
        const scale = Math.abs(dot) < .1 ? 0 : Math.min(2, 1 / dot) * pixels;
        return unproject({ x: p.x + n.x * scale, y: p.y + n.y * scale });
    });
}
