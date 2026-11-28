import { useRef, useState } from 'react';
import { Menu } from 'lucide-react';
import MapView from './features/map/components/MapView';
import RoutingPanel from './features/routing/components/RoutingPanel';
import { useRouting } from './features/routing/hooks/useRouting';
import { MAP_CENTER } from './features/routing/constants';
import './index.css';

export default function App() {
    const routing = useRouting();
    const [collapsed, setCollapsed] = useState(false);
    const panelRef = useRef<HTMLElement>(null);
    const openButtonRef = useRef<HTMLButtonElement>(null);
    const closePanel = () => {
        setCollapsed(true);
        requestAnimationFrame(() => openButtonRef.current?.focus());
    };
    const openPanel = () => {
        setCollapsed(false);
        requestAnimationFrame(() => panelRef.current?.querySelector<HTMLButtonElement>('[data-panel-close]')?.focus());
    };
    return (
        <main className={`full-container ${collapsed ? 'sidebar-collapsed' : ''}`}>
            <div className="map-container" aria-label="Монгол улсын замын зураг">
                <MapView center={MAP_CENTER} points={routing.points} onPointsChange={routing.setPoints}
                    results={routing.displayedResults} activeTarget={routing.activeTarget}
                    onLocate={routing.locate} panelCollapsed={collapsed} panelRef={panelRef} />
            </div>
            <button ref={openButtonRef} type="button" className="sidebar-open-btn" hidden={!collapsed}
                onClick={openPanel} aria-controls="route-panel" aria-expanded={!collapsed}>
                <Menu size={20} strokeWidth={1.75} aria-hidden="true" /> Цэс нээх
            </button>
            <aside ref={panelRef} id="route-panel" className="sidebar-container" aria-label="Маршрут төлөвлөх"
                hidden={collapsed} onKeyDown={event => { if (event.key === 'Escape') closePanel(); }}>
                <RoutingPanel routing={routing} onClose={closePanel} />
            </aside>
        </main>
    );
}
