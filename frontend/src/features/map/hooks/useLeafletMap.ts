import { useCallback, useEffect, useRef, type RefObject } from 'react';
import L from 'leaflet';
import { createPinIcon, drawRoutes, initializeBaseLayers } from '../mapLayers';
import type { Coordinate, Endpoints, EndpointTarget, RoutingResults } from '../../routing/types';

export interface MapViewProps {
    center: Coordinate;
    points: Endpoints;
    onPointsChange: (points: Endpoints) => void;
    activeTarget: EndpointTarget;
    results: RoutingResults;
    onLocate: () => Promise<Coordinate | null>;
    panelCollapsed: boolean;
    panelRef: RefObject<HTMLElement | null>;
}

function rounded(lat: number, lng: number): Coordinate {
    return [Math.round(lat * 1e6) / 1e6, Math.round(lng * 1e6) / 1e6];
}

export function useLeafletMap({ center, points, onPointsChange, activeTarget, results, onLocate, panelCollapsed, panelRef }: MapViewProps,
    container: RefObject<HTMLDivElement | null>) {
    const map = useRef<L.Map | null>(null);
    const markers = useRef<L.LayerGroup | null>(null);
    const paths = useRef<L.LayerGroup | null>(null);
    const currentPoints = useRef(points);
    const currentTarget = useRef(activeTarget);
    const notifyPoints = useRef(onPointsChange);
    const lastFit = useRef('');
    useEffect(() => { currentPoints.current = points; currentTarget.current = activeTarget; notifyPoints.current = onPointsChange; }, [points, activeTarget, onPointsChange]);

    const fitPadding = useCallback((): L.FitBoundsOptions => {
        const panel = panelRef.current?.getBoundingClientRect();
        const open = panel && panel.width > 0 && panel.height > 0;
        const mobile = window.matchMedia('(max-width: 767px)').matches;
        return { paddingTopLeft: L.point(open && !mobile ? panel.width + 24 : 24, 88),
            paddingBottomRight: L.point(24, open && mobile ? panel.height + 24 : 64) };
    }, [panelRef]);

    const renderMarkers = useCallback((endpoints: Endpoints) => {
        markers.current?.clearLayers();
        endpoints.forEach((point, index) => {
            if (!point || !markers.current) return;
            const start = index === 0;
            const marker = L.marker(point, { icon: createPinIcon(start ? 'start' : 'end'), draggable: true, autoPan: true,
                title: start ? 'Эхлэл цэгийг чирж өөрчлөх' : 'Төгсгөл цэгийг чирж өөрчлөх',
                alt: start ? 'Эхлэл цэг (A)' : 'Төгсгөл цэг (B)' });
            marker.bindTooltip(`<b>${start ? 'Эхлэл цэг (A)' : 'Төгсгөл цэг (B)'}</b><br><small>Байршил солихдоо чирнэ үү</small>`, { direction: 'top', offset: [0, -42] });
            marker.on('dragend', () => {
                const position = marker.getLatLng();
                const next: Endpoints = [...currentPoints.current];
                next[index] = rounded(position.lat, position.lng);
                currentPoints.current = next;
                notifyPoints.current(next);
            });
            marker.addTo(markers.current);
        });
    }, []);

    useEffect(() => {
        if (!container.current) return;
        const instance = L.map(container.current, { zoomControl: false }).setView(center, 13);
        map.current = instance;
        initializeBaseLayers(instance);
        markers.current = L.layerGroup().addTo(instance);
        paths.current = L.layerGroup().addTo(instance);
        instance.on('click', (event: L.LeafletMouseEvent) => {
            const next: Endpoints = [...currentPoints.current];
            const index = currentTarget.current === 'start' ? 0 : currentTarget.current === 'end' ? 1 : next[0] ? 1 : 0;
            next[index] = rounded(event.latlng.lat, event.latlng.lng);
            currentPoints.current = next;
            notifyPoints.current(next);
        });
        return () => {
            instance.remove();
            map.current = null;
            markers.current = paths.current = null;
        };
    }, [center, container]);

    useEffect(() => {
        renderMarkers(points);
        const available = points.filter((p): p is Coordinate => p !== null);
        if (available.length === 1) map.current?.panTo(available[0]);
        else if (available.length > 1) map.current?.fitBounds(L.latLngBounds(available), { ...fitPadding(), maxZoom: 15 });
    }, [points, center, renderMarkers, fitPadding]);

    useEffect(() => {
        const instance = map.current, element = container.current;
        if (!instance || !element) return;
        let frame = 0;
        const invalidate = () => {
            cancelAnimationFrame(frame);
            frame = requestAnimationFrame(() => instance.invalidateSize({ animate: false, pan: false }));
        };
        const observer = new ResizeObserver(invalidate);
        observer.observe(element);
        if (panelRef.current) observer.observe(panelRef.current);
        window.addEventListener('resize', invalidate);
        window.visualViewport?.addEventListener('resize', invalidate);
        invalidate();
        return () => {
            cancelAnimationFrame(frame);
            observer.disconnect();
            window.removeEventListener('resize', invalidate);
            window.visualViewport?.removeEventListener('resize', invalidate);
        };
    }, [panelCollapsed, panelRef, center, container]);

    useEffect(() => {
        if (!paths.current || !map.current) return;
        const redraw = () => { if (paths.current && map.current) drawRoutes(paths.current, results, map.current); };
        redraw();
        const instance = map.current;
        instance.on('zoomend', redraw);
        const entries = Object.entries(results);
        const signature = JSON.stringify(entries.map(([key, result]) => [key, result.path]));
        const allPoints = entries.flatMap(([, result]) => result.path);
        if (allPoints.length && signature !== lastFit.current)
            map.current.fitBounds(L.latLngBounds(allPoints), { ...fitPadding(), maxZoom: 16 });
        lastFit.current = signature;
        return () => { instance.off('zoomend', redraw); };
    }, [results, center, fitPadding]);

    return {
        flyToUB: () => map.current?.flyTo([47.9188, 106.9176], 13, { duration: 1.2 }),
        flyToMongolia: () => map.current?.flyTo([46.8625, 103.8467], 5.5, { duration: 1.2 }),
        locate: async () => {
            const point = await onLocate();
            if (point) map.current?.flyTo(point, 15, { duration: 1.2 });
        },
    };
}
