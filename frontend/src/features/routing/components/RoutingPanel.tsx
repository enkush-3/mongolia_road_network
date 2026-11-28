import { useState } from 'react';
import { AlertTriangle, ChevronDown, Layers, PanelLeftClose, Route, Trash2, X, Zap } from 'lucide-react';
import { ALGORITHMS, PRESET_ROUTES } from '../constants';
import type { RoutingModel } from '../hooks/useRouting';
import EndpointFields from './EndpointFields';
import TravelModeSelector from './TravelModeSelector';
import FilterPanel from './FilterPanel';
import RouteResults from './RouteResults';
import './RoutingPanel.css';

export default function RoutingPanel({ routing, onClose }: { routing: RoutingModel; onClose: () => void }) {
    const [presetsOpen, setPresetsOpen] = useState(false);
    return (
        <div className="sidebar">
            <div className="sheet-handle" aria-hidden="true"><span /></div>
            <div className="sidebar-header">
                <div className="header-brand"><div className="brand-logo-glow"><Route size={20} strokeWidth={1.75} aria-hidden="true" /></div>
                    <div><h1 className="brand-title">Mongolia Road Network</h1><p className="brand-subtitle">Монгол улсын замын хамгийн дөт чиглэл</p></div></div>
                <button type="button" className="panel-close-btn" data-panel-close onClick={onClose} aria-label="Цэсийг хураах"
                    aria-controls="route-panel" aria-expanded="true" title="Цэсийг хураах">
                    <X className="mobile-close-icon" size={20} strokeWidth={1.75} aria-hidden="true" />
                    <PanelLeftClose className="desktop-close-icon" size={20} strokeWidth={1.75} aria-hidden="true" />
                </button>
            </div>
            <div className="sidebar-scrollable">
                {routing.errorMessage && <div className="error-banner animate-fade-in" role="alert">
                    <AlertTriangle size={20} strokeWidth={1.75} aria-hidden="true" /><div className="error-text">{routing.errorMessage}</div>
                    <button type="button" className="error-close" aria-label="Алдааны мэдэгдлийг хаах" onClick={routing.dismissError}><X size={16} strokeWidth={1.75} aria-hidden="true" /></button>
                </div>}
                <section className="sidebar-card">
                    <button type="button" className="card-header-clickable" onClick={() => setPresetsOpen(!presetsOpen)} aria-expanded={presetsOpen} aria-controls="route-presets">
                        <span className="card-title-group"><Zap className="card-icon" size={16} strokeWidth={1.75} aria-hidden="true" /><span className="card-title">Бэлэн маршрутууд</span></span>
                        <ChevronDown className={`chevron-indicator ${presetsOpen ? 'open' : ''}`} size={16} strokeWidth={1.75} aria-hidden="true" />
                    </button>
                    {presetsOpen && <div id="route-presets" className="presets-list animate-fade-in">{PRESET_ROUTES.map(preset =>
                        <button key={preset.title} type="button" className="preset-btn" onClick={() => { routing.selectPreset(preset); setPresetsOpen(false); }}>
                            <span className="preset-name">{preset.title}</span><span className="preset-desc">{preset.description}</span>
                        </button>)}</div>}
                </section>
                <EndpointFields routing={routing} />
                <TravelModeSelector value={routing.filters.mode} onChange={mode => routing.setFilters({ ...routing.filters, mode })} />
                {routing.filters.mode === 'transit' && <p className="route-note">Автобусны бодит чиглэл, буудал, хуваарь тооцохгүй.</p>}
                <section className="sidebar-card">
                    <div className="card-header"><Layers className="card-icon" size={16} strokeWidth={1.75} aria-hidden="true" /><h2 className="card-title" id="algorithm-heading">Алгоритмын сонголт</h2></div>
                    <div className="algo-grid" role="group" aria-labelledby="algorithm-heading">{ALGORITHMS.map(({ key, label, badge }) =>
                        <button key={key} type="button" className={`algo-grid-item ${routing.selectedAlgo === key ? 'active' : ''}`}
                            onClick={() => routing.selectAlgorithm(key)} aria-pressed={routing.selectedAlgo === key}>
                            <span className="algo-item-name">{label}</span><span className="algo-item-badge">{badge}</span>
                        </button>)}</div>
                    <button type="button" className="execute-route-btn" onClick={() => void routing.runRouting()}
                        disabled={routing.loading || !routing.points[0] || !routing.points[1]} aria-busy={routing.loading}>
                        {routing.loading ? <span className="loading-spinner-wrapper"><span className="spinner" /><span>Тооцоолж байна...</span></span>
                            : <><Route size={20} strokeWidth={1.75} aria-hidden="true" /><span>Зам тооцоолох</span></>}
                    </button>
                </section>
                <RouteResults results={routing.results} visible={routing.visibleAlgos} onToggle={routing.toggleVisibility} />
                <FilterPanel filters={routing.filters} onChange={routing.setFilters} />
            </div>
            <div className="sidebar-footer"><button type="button" className="reset-btn" onClick={routing.clear}>
                <Trash2 size={20} strokeWidth={1.75} aria-hidden="true" /><span>Газрын зургийг цэвэрлэх</span>
            </button></div>
        </div>
    );
}
