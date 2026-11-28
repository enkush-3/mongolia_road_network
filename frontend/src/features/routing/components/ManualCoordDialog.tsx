import { useEffect, useRef, useState, type FormEvent } from 'react';
import { validCoordinate } from '../hooks/useRouting';
import type { Coordinate, Endpoints } from '../types';

export default function ManualCoordDialog({ points, onApply, onClose }: {
    points: Endpoints; onApply: (points: Endpoints) => void; onClose: () => void;
}) {
    const [values, setValues] = useState(() => points.flatMap(p => p ? p.map(String) : ['', '']));
    const [error, setError] = useState('');
    const firstInput = useRef<HTMLInputElement>(null);
    useEffect(() => { firstInput.current?.focus(); }, []);
    const apply = (event: FormEvent) => {
        event.preventDefault();
        const numbers = values.map(v => v.trim() === '' ? NaN : Number(v));
        const start: Coordinate = [numbers[0], numbers[1]], end: Coordinate = [numbers[2], numbers[3]];
        if (!validCoordinate(start) || !validCoordinate(end)) {
            setError('Өргөрөг −90…90, уртраг −180…180 хүрээнд тоон утга оруулна уу.');
            return;
        }
        onApply([start, end]);
        onClose();
    };
    const labels = ['Эхлэх цэгийн өргөрөг', 'Эхлэх цэгийн уртраг', 'Төгсгөл цэгийн өргөрөг', 'Төгсгөл цэгийн уртраг'];
    return (
        <form id="manual-coordinates" className="manual-coords-box animate-fade-in" role="dialog"
            aria-label="Координат гараар оруулах" onSubmit={apply} noValidate>
            <div className="manual-inputs-grid">
                {[0, 1].map(endpoint => (
                    <div key={endpoint}>
                        <span>{endpoint === 0 ? 'Эхлэл' : 'Төгсгөл'} Lat / Lon</span>
                        <div className="input-pair">
                            {[0, 1].map(axis => {
                                const index = endpoint * 2 + axis;
                                return <input key={axis} ref={index === 0 ? firstInput : undefined} type="number" step="any"
                                    min={axis === 0 ? -90 : -180} max={axis === 0 ? 90 : 180} required
                                    aria-label={labels[index]} value={values[index]}
                                    onChange={event => setValues(previous => previous.map((v, i) => i === index ? event.target.value : v))} />;
                            })}
                        </div>
                    </div>
                ))}
            </div>
            {error && <p className="manual-error" role="alert">{error}</p>}
            <div className="manual-actions">
                <button type="submit" className="apply-coords-btn">Байршуулах</button>
                <button type="button" className="cancel-coords-btn" onClick={onClose}>Болих</button>
            </div>
        </form>
    );
}
