import { Footprints } from 'lucide-react';
import { TRAVEL_MODES } from '../constants';
import type { TravelMode } from '../types';

export default function TravelModeSelector({ value, onChange }: { value: TravelMode; onChange: (mode: TravelMode) => void }) {
    return (
        <section className="sidebar-card">
            <div className="card-header">
                <Footprints className="card-icon" size={16} strokeWidth={1.75} aria-hidden="true" />
                <h2 className="card-title" id="travel-mode-heading">Зорчих төрөл</h2>
            </div>
            <div className="mode-grid" role="group" aria-labelledby="travel-mode-heading">
                {TRAVEL_MODES.map(({ key, icon: Icon, label, desc }) => (
                    <button key={key} type="button" className={`mode-grid-item ${value === key ? 'active' : ''}`}
                        onClick={() => onChange(key)} title={desc} aria-pressed={value === key}>
                        <Icon className="mode-icon" size={20} strokeWidth={1.75} aria-hidden="true" />
                        <span className="mode-name">{label}</span>
                    </button>
                ))}
            </div>
        </section>
    );
}
