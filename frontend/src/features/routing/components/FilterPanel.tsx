import { useState } from 'react';
import { ChevronDown, SlidersHorizontal } from 'lucide-react';
import { FCLASS_OPTIONS } from '../constants';
import type { RoadFilters } from '../types';

export default function FilterPanel({ filters, onChange }: { filters: RoadFilters; onChange: (value: RoadFilters) => void }) {
    const [open, setOpen] = useState(false);
    const change = <K extends keyof RoadFilters>(key: K, value: RoadFilters[K]) => onChange({ ...filters, [key]: value });
    const toggleClass = (value: string) => change('fclass', filters.fclass.includes(value)
        ? filters.fclass.filter(c => c !== value) : [...filters.fclass, value]);
    return (
        <section className="sidebar-card">
            <button type="button" className="card-header-clickable" onClick={() => setOpen(!open)} aria-expanded={open} aria-controls="road-filters">
                <span className="card-title-group"><SlidersHorizontal className="card-icon" size={16} strokeWidth={1.75} aria-hidden="true" />
                    <span className="card-title">Замын нарийвчилсан шүүлтүүр</span></span>
                <ChevronDown className={`chevron-indicator ${open ? 'open' : ''}`} size={16} strokeWidth={1.75} aria-hidden="true" />
            </button>
            {open && <div id="road-filters" className="filters-body animate-fade-in">
                <div className="filter-row">
                    <label className="filter-field">Хурдны доод босго
                        <select aria-label="Хурдны доод босго" value={filters.minSpeed} onChange={e => change('minSpeed', e.target.value)}>
                            <option value="">Бүх хурд</option>
                            {['30', '40', '50', '60', '80', '100', '120'].map(speed => <option key={speed} value={speed}>{speed}+ км/ц</option>)}
                        </select>
                    </label>
                    <label className="filter-field">Зөвшөөрөл
                        <select aria-label="Замын зөвшөөрөл" value={filters.access} onChange={e => change('access', e.target.value)}>
                            <option value="">Бүх зам</option><option value="yes">Нийтийн</option><option value="permissive">Зөвшөөрөлтэй</option>
                        </select>
                    </label>
                </div>
                <p className="filter-help">Эх өгөгдөлд хурд нь энэ босгоос багагүй замыг сонгоно. Хурд тодорхойгүй зам хасагдана.</p>
                <div className="filter-field">
                    <span>Замын ангилал</span>
                    {[...new Set(FCLASS_OPTIONS.map(option => option.category))].map(category => <div key={category} className="fclass-category">
                        <div className="fclass-category-title">{category}</div>
                        <div className="fclass-chip-list">{FCLASS_OPTIONS.filter(option => option.category === category).map(option =>
                            <button key={option.value} type="button" className={`chip-btn ${filters.fclass.includes(option.value) ? 'active' : ''}`}
                                aria-pressed={filters.fclass.includes(option.value)} onClick={() => toggleClass(option.value)}>{option.label}</button>)}</div>
                    </div>)}
                </div>
                <label className="filter-field">Замын гадарга
                    <select aria-label="Замын гадарга" value={filters.surface} onChange={e => change('surface', e.target.value)}>
                        <option value="">Бүх гадарга</option><option value="asphalt">Асфальт</option><option value="concrete">Бетон</option>
                        <option value="paved">Хучилттай</option><option value="unpaved">Хучилтгүй / Шороон</option>
                    </select>
                </label>
                <div className="filter-inline-toggles">{(['bridge', 'tunnel'] as const).map(key =>
                    <label key={key} className="checkbox-custom"><input type="checkbox" checked={filters[key]} onChange={e => change(key, e.target.checked)} />
                        <span className="checkmark" /><span>{key === 'bridge' ? 'Гүүр' : 'Туннель'}</span></label>)}</div>
            </div>}
        </section>
    );
}
