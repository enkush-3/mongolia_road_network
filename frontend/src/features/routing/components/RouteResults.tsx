import { ChartNoAxesCombined, Trophy } from 'lucide-react';
import { ALGO_STYLES, formatDuration } from '../constants';
import type { AlgorithmKey, RoutingResults } from '../types';

export default function RouteResults({ results, visible, onToggle }: {
    results: RoutingResults; visible: Partial<Record<AlgorithmKey, boolean>>; onToggle: (key: AlgorithmKey) => void;
}) {
    const entries = Object.entries(results) as [AlgorithmKey, NonNullable<RoutingResults[AlgorithmKey]>][];
    if (!entries.length) return null;
    const timed = entries.filter(([, result]) => result.executionTimeMs !== undefined);
    const fastest = timed.length > 1 ? timed.reduce((best, row) => row[1].executionTimeMs! < best[1].executionTimeMs! ? row : best)[0] : null;
    return (
        <section className="sidebar-card results-card animate-fade-in" aria-live="polite">
            <div className="card-header"><ChartNoAxesCombined className="card-icon" size={16} strokeWidth={1.75} aria-hidden="true" />
                <h2 className="card-title">Тооцооллын харьцуулалт</h2></div>
            <div className="results-list">{entries.map(([key, result]) => {
                const label = ALGO_STYLES[key].label;
                return <div key={key} className={`result-box ${key} ${fastest === key ? 'is-fastest' : ''}`}>
                    <div className="result-box-top">
                        <div className="result-name-group"><span className={`algo-color-dot dot-${key}`} />
                            <span className="result-algo-title">{label}</span>
                            {fastest === key && <span className="fastest-tag"><Trophy size={16} strokeWidth={1.75} aria-hidden="true" />Хамгийн хурдан</span>}
                        </div>
                        <label className="visibility-toggle" title="Газрын зураг дээр харуулах / нуух">
                            <input type="checkbox" checked={visible[key] !== false} aria-label={`${label} маршрутыг газрын зураг дээр харуулах`} onChange={() => onToggle(key)} />
                            <span className="slider round" />
                        </label>
                    </div>
                    <div className="metrics-grid">
                        <div className="metric-cell"><span className="metric-label">Нийт зай</span><span className="metric-num">{(result.distance / 1000).toFixed(2)} <small>км</small></span></div>
                        <div className="metric-cell"><span className="metric-label">Зорчих хугацаа</span><span className="metric-num">{formatDuration(result.time)}</span></div>
                        <div className="metric-cell highlight-cell"><span className="metric-label">Бодолт (ms)</span><span className="metric-num-highlight">{result.executionTimeMs === undefined ? '—' : `${result.executionTimeMs} ms`}</span></div>
                        <div className="metric-cell"><span className="metric-label">Оройн тоо</span><span className="metric-num">{result.nodeCount ?? result.path.length}</span></div>
                    </div>
                </div>;
            })}</div>
        </section>
    );
}
