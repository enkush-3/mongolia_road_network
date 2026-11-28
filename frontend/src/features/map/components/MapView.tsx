import { Crosshair, Globe2, LocateFixed } from 'lucide-react';
import { useRef } from 'react';
import { useLeafletMap, type MapViewProps } from '../hooks/useLeafletMap';
import 'leaflet/dist/leaflet.css';
import './MapView.css';

export default function MapView(props: MapViewProps) {
    const container = useRef<HTMLDivElement>(null);
    const map = useLeafletMap(props, container);
    return (
        <div className="map-wrapper">
            <div ref={container} className="leaflet-map" aria-label="Маршрутын интерактив газрын зураг" />
            <div className="map-quick-controls">
                <button type="button" className="map-ctrl-btn" onClick={() => map.flyToUB()} title="Улаанбаатар хот руу төвлөрөх">
                    <Crosshair size={16} strokeWidth={1.75} aria-hidden="true" /> УБ төв
                </button>
                <button type="button" className="map-ctrl-btn" onClick={() => map.flyToMongolia()} title="Монгол улсыг бүхэлд нь харах">
                    <Globe2 size={16} strokeWidth={1.75} aria-hidden="true" /> Бүхэлд нь
                </button>
                <button type="button" className="map-ctrl-btn highlight" onClick={() => void map.locate()} title="Миний одоогийн байршлыг авах">
                    <LocateFixed size={16} strokeWidth={1.75} aria-hidden="true" /> Байршил
                </button>
            </div>
        </div>
    );
}
