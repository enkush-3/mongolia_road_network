import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { findPath } from '../api/routingApi';
import { ALGORITHM_KEYS, DEFAULT_FILTERS } from '../constants';
import type { AlgorithmKey, AlgorithmSelection, Coordinate, Endpoints, EndpointTarget, RoadFilters, RoutePreset, RoutingResults } from '../types';

interface RoutingState {
    points: Endpoints;
    activeTarget: EndpointTarget;
    filters: RoadFilters;
    selectedAlgo: AlgorithmSelection;
    results: RoutingResults;
    visibleAlgos: Partial<Record<AlgorithmKey, boolean>>;
    loading: boolean;
    errorMessage: string | null;
}
export function validCoordinate(point: Coordinate): boolean {
    return point.every(Number.isFinite) && Math.abs(point[0]) <= 90 && Math.abs(point[1]) <= 180;
}
export function useRouting() {
    const [state, setState] = useState<RoutingState>({
        points: [null, null], activeTarget: 'start', filters: { ...DEFAULT_FILTERS, fclass: [] },
        selectedAlgo: 'all', results: {}, visibleAlgos: {}, loading: false, errorMessage: null,
    });
    const requestId = useRef(0);
    const controller = useRef<AbortController | null>(null);
    const invalidate = useCallback(() => {
        requestId.current += 1;
        controller.current?.abort();
        controller.current = null;
    }, []);
    useEffect(() => invalidate, [invalidate]);
    const setPoints = useCallback((points: Endpoints) => {
        invalidate();
        setState(previous => ({ ...previous, points, results: {}, loading: false, errorMessage: null,
            activeTarget: !points[0] ? 'start' : !points[1] ? 'end' : null }));
    }, [invalidate]);
    const setFilters = useCallback((filters: RoadFilters) => {
        invalidate();
        setState(previous => ({ ...previous, filters, results: {}, loading: false, errorMessage: null }));
    }, [invalidate]);
    const selectAlgorithm = useCallback((selectedAlgo: AlgorithmSelection) => {
        invalidate();
        setState(previous => ({ ...previous, selectedAlgo, results: {}, loading: false, errorMessage: null }));
    }, [invalidate]);
    const runRouting = async () => {
        invalidate();
        const [start, end] = state.points;
        if (!start || !end || !validCoordinate(start) || !validCoordinate(end)) {
            setState(previous => ({ ...previous, loading: false, results: {}, errorMessage: 'Эхлэл болон төгсгөлийн координатыг зөв сонгоно уу.' }));
            return;
        }
        const id = requestId.current;
        const activeController = new AbortController();
        controller.current = activeController;
        const algorithms = state.selectedAlgo === 'all' ? ALGORITHM_KEYS : [state.selectedAlgo];
        setState(previous => ({ ...previous, loading: true, results: {}, visibleAlgos: {}, errorMessage: null }));
        try {
            const results = await findPath({ start, end, algorithms, filters: state.filters }, activeController.signal);
            if (id !== requestId.current || activeController.signal.aborted) return;
            if (!Object.keys(results).length) throw new Error('Маршрут олдсонгүй (сонгосон шүүлтүүр эсвэл замын сүлжээг шалгана уу).');
            setState(previous => ({ ...previous, results }));
        } catch (error) {
            if (id !== requestId.current || activeController.signal.aborted) return;
            setState(previous => ({ ...previous, results: {}, errorMessage: error instanceof Error ? error.message : 'Зам тооцоолоход алдаа гарлаа.' }));
        } finally {
            if (id === requestId.current) {
                controller.current = null;
                setState(previous => ({ ...previous, loading: false }));
            }
        }
    };
    const locate = async (): Promise<Coordinate | null> => {
        invalidate();
        const id = requestId.current;
        setState(previous => ({ ...previous, results: {}, loading: false, errorMessage: null }));
        try {
            if (!navigator.geolocation) throw new Error('Geolocation unavailable');
            const position = await new Promise<GeolocationPosition>((resolve, reject) =>
                navigator.geolocation.getCurrentPosition(resolve, reject, { enableHighAccuracy: true, timeout: 8000 }));
            if (id !== requestId.current) return null;
            const point: Coordinate = [position.coords.latitude, position.coords.longitude].map(n => Math.round(n * 1e6) / 1e6) as Coordinate;
            if (!validCoordinate(point)) throw new Error('Invalid coordinates');
            setState(previous => ({ ...previous, points: [point, previous.points[1]], activeTarget: previous.points[1] ? null : 'end' }));
            return point;
        } catch {
            if (id === requestId.current)
                setState(previous => ({ ...previous, errorMessage: 'Байршлын зөвшөөрөл өгөгдөөгүй эсвэл олдсонгүй.' }));
            return null;
        }
    };
    const displayedResults = useMemo(() => Object.fromEntries(
        Object.entries(state.results).filter(([key]) => state.visibleAlgos[key as AlgorithmKey] !== false)
    ) as RoutingResults, [state.results, state.visibleAlgos]);
    return {
        ...state, displayedResults, setPoints, setFilters, selectAlgorithm, runRouting, locate,
        setActiveTarget: (activeTarget: EndpointTarget) => setState(previous => ({ ...previous, activeTarget })),
        dismissError: () => setState(previous => ({ ...previous, errorMessage: null })),
        clear: () => setPoints([null, null]),
        swap: () => setPoints([state.points[1], state.points[0]]),
        selectPreset: (preset: RoutePreset) => setPoints([preset.start, preset.end]),
        toggleVisibility: (key: AlgorithmKey) => setState(previous => ({ ...previous,
            visibleAlgos: { ...previous.visibleAlgos, [key]: previous.visibleAlgos[key] === false } })),
    };
}
export type RoutingModel = ReturnType<typeof useRouting>;
