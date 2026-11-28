export type Coordinate = [number, number];
export type Endpoints = [Coordinate | null, Coordinate | null];
export type EndpointTarget = 'start' | 'end' | null;
export type AlgorithmKey = 'astar' | 'dijkstra' | 'bfs';
export type AlgorithmSelection = AlgorithmKey | 'all';
export type TravelMode = 'all' | 'walking' | 'cycling' | 'transit' | 'driving';
export interface RoadFilters {
    mode: TravelMode;
    minSpeed: string;
    access: string;
    fclass: string[];
    surface: string;
    bridge: boolean;
    tunnel: boolean;
}
export interface PathRequest {
    start: Coordinate;
    end: Coordinate;
    algorithms: AlgorithmKey[];
    filters: RoadFilters;
}
export interface AlgorithmResult {
    path: Coordinate[];
    distance: number;
    time: number;
    executionTimeMs?: number;
    nodeCount?: number;
    segments?: RouteSegment[];
    startGap?: number;
    endGap?: number;
}
export interface RouteSegment {
    mode: TravelMode | 'connector';
    path: Coordinate[];
    distance: number;
    time: number;
    mapped: boolean;
}
export type RoutingResults = Partial<Record<AlgorithmKey, AlgorithmResult>>;
export interface RoutePreset {
    title: string;
    description: string;
    start: Coordinate;
    end: Coordinate;
}
