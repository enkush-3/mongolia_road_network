import { useRef, useState } from 'react';
import { ArrowDownUp, LocateFixed, MapPin, Pencil, X } from 'lucide-react';
import type { RoutingModel } from '../hooks/useRouting';
import ManualCoordDialog from './ManualCoordDialog';

export default function EndpointFields({ routing }: { routing: RoutingModel }) {
    const [manualOpen, setManualOpen] = useState(false);
    const manualButton = useRef<HTMLButtonElement>(null);
    const closeManual = () => { setManualOpen(false); manualButton.current?.focus(); };
    return (
        <section className="sidebar-card">
            <div className="card-header flex-between">
                <div className="card-title-group">
                    <MapPin className="card-icon" size={16} strokeWidth={1.75} aria-hidden="true" />
                    <h2 className="card-title">Чиглэлийн цэгүүд</h2>
                </div>
                <button ref={manualButton} type="button" className="text-action-btn" onClick={() => setManualOpen(!manualOpen)}
                    title="Координат гараар оруулах" aria-expanded={manualOpen} aria-controls="manual-coordinates">
                    <Pencil size={16} strokeWidth={1.75} aria-hidden="true" /> Гараар
                </button>
            </div>
            {manualOpen && <ManualCoordDialog points={routing.points} onApply={routing.setPoints} onClose={closeManual} />}
            <div className="route-points-wrapper">
                {(['start', 'end'] as const).map((target, index) => {
                    const point = routing.points[index];
                    const label = index === 0 ? 'Эхлэл' : 'Төгсгөл';
                    return <div key={target}>
                        {index === 1 && <div className="swap-divider">
                            <button type="button" className="swap-btn" title="Цэгүүдийн байрыг солих"
                                aria-label="Цэгүүдийн байрыг солих" onClick={routing.swap} disabled={!routing.points[0] || !routing.points[1]}>
                                <ArrowDownUp size={20} strokeWidth={1.75} aria-hidden="true" />
                            </button>
                        </div>}
                        <div className={`point-row ${point ? 'is-set' : 'is-empty'} ${routing.activeTarget === target ? 'is-target' : ''}`}>
                            <button type="button" className="point-select-btn" onClick={() => routing.setActiveTarget(target)}
                                aria-label={`${label} цэгийг газрын зураг дээр сонгох`} aria-pressed={routing.activeTarget === target}>
                                <span className={`point-badge ${target}-badge`}>{index === 0 ? 'A' : 'B'}</span>
                                <span className="point-content">
                                    <span className="point-sublabel-row"><span className="point-sublabel">{label} цэг</span></span>
                                    <span className="point-text">{point ? `${point[0].toFixed(5)}, ${point[1].toFixed(5)}` : 'Газрын зураг дээр дарна уу'}</span>
                                </span>
                            </button>
                            <div className="point-row-actions">
                                {index === 0 && <button type="button" className="point-icon-btn locate-btn" onClick={() => void routing.locate()}
                                    title="Миний одоогийн байршлыг авах" aria-label="Миний одоогийн байршлыг эхлэл болгох">
                                    <LocateFixed size={16} strokeWidth={1.75} aria-hidden="true" />
                                </button>}
                                {point && <button type="button" className="point-icon-btn clear-pt-btn"
                                    onClick={() => routing.setPoints(index === 0 ? [null, routing.points[1]] : [routing.points[0], null])}
                                    title={`${label} цэгийг арилгах`} aria-label={`${label} цэгийг арилгах`}>
                                    <X size={16} strokeWidth={1.75} aria-hidden="true" />
                                </button>}
                            </div>
                        </div>
                    </div>;
                })}
            </div>
        </section>
    );
}
