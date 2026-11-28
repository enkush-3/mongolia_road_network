import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import RoutingPanel from './RoutingPanel';
import { useRouting } from '../hooks/useRouting';
import { routeResponse } from '../../../test/deferred';

function Harness() {
    const routing = useRouting();
    return <><button onClick={() => routing.setPoints([[48, 107], routing.points[1]])}>Маркер чирэх</button>
        <RoutingPanel routing={routing} onClose={() => {}} /></>;
}

describe('routing panel integration', () => {
    it('offers only functional filters with the correct minimum speed meaning', () => {
        render(<Harness />);
        fireEvent.click(screen.getByRole('button', { name: 'Замын нарийвчилсан шүүлтүүр' }));
        expect(screen.getByLabelText('Хурдны доод босго')).toBeDefined();
        expect(screen.queryByText('Зөвхөн нэг чиглэлтэй зам')).toBeNull();
        expect(screen.queryByText(/turn_restriction/)).toBeNull();
        expect(screen.getByLabelText('Гүүр')).toBeDefined();
        expect(screen.getByLabelText('Туннель')).toBeDefined();
    });
    it('airport preset text matches Buyant Ukhaa coordinates', () => {
        render(<Harness />);
        fireEvent.click(screen.getByRole('button', { name: 'Бэлэн маршрутууд' }));
        fireEvent.click(screen.getByRole('button', { name: /Улсын Их Дэлгүүр → Буянт-Ухаа нисэх буудал/ }));
        expect(screen.getByText('47.85400, 106.76450')).toBeDefined();
        expect(screen.queryByText(/Чингис хаан/)).toBeNull();
    });
    it('map endpoint callbacks invalidate visible result cards', async () => {
        vi.stubGlobal('fetch', vi.fn().mockResolvedValue(routeResponse()));
        render(<Harness />);
        fireEvent.click(screen.getByRole('button', { name: 'Бэлэн маршрутууд' }));
        fireEvent.click(screen.getByRole('button', { name: /Сүхбаатарын талбай → Зайсан/ }));
        fireEvent.click(screen.getByRole('button', { name: 'Зам тооцоолох' }));
        await screen.findByRole('heading', { name: 'Тооцооллын харьцуулалт' });
        fireEvent.click(screen.getByRole('button', { name: 'Маркер чирэх' }));
        expect(screen.queryByRole('heading', { name: 'Тооцооллын харьцуулалт' })).toBeNull();
    });
    it('manual coordinates reject invalid bounds then update both endpoints', async () => {
        render(<Harness />);
        fireEvent.click(screen.getByRole('button', { name: 'Гараар' }));
        const fields = ['Эхлэх цэгийн өргөрөг', 'Эхлэх цэгийн уртраг', 'Төгсгөл цэгийн өргөрөг', 'Төгсгөл цэгийн уртраг'];
        fields.forEach((name, i) => fireEvent.change(screen.getByLabelText(name), { target: { value: ['91', '106.9', '47.91', '106.91'][i] } }));
        fireEvent.click(screen.getByRole('button', { name: 'Байршуулах' }));
        expect(screen.getByRole('alert').textContent).toContain('−90…90');
        fireEvent.change(screen.getByLabelText(fields[0]), { target: { value: '47.9' } });
        fireEvent.click(screen.getByRole('button', { name: 'Байршуулах' }));
        await waitFor(() => expect(screen.queryByRole('dialog')).toBeNull());
        expect(screen.getByText('47.90000, 106.90000')).toBeDefined();
        expect(screen.getByText('47.91000, 106.91000')).toBeDefined();
    });
});
