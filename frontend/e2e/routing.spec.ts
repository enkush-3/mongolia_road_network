import { expect, test, type Page } from '@playwright/test';

async function preset(page: Page) {
    await page.getByRole('button', { name: 'Бэлэн маршрутууд', exact: true }).click();
    await page.getByRole('button', { name: /Сүхбаатарын талбай → Зайсан толгой/ }).click();
}

test('real routes, visibility, marker dragging, independent endpoints and Clear', async ({ page }) => {
    const errors: string[] = [];
    page.on('pageerror', error => errors.push(String(error)));
    await page.goto('/');
    await preset(page);
    const response = page.waitForResponse(r => r.url().includes('/path?') && r.status() === 200);
    await page.getByRole('button', { name: 'Зам тооцоолох', exact: true }).click();
    const data = await (await response).json();
    expect(Math.abs(data.astar.distance - data.dijkstra.distance)).toBeLessThanOrEqual(1);
    await expect(page.locator('.route-algo-astar')).not.toHaveCount(0);
    await expect(page.locator('.route-algo-dijkstra')).not.toHaveCount(0);
    await expect(page.locator('.route-algo-bfs')).not.toHaveCount(0);
    const toggle = page.getByRole('checkbox', { name: 'A* маршрутыг газрын зураг дээр харуулах', exact: true });
    await toggle.uncheck(); await expect(page.locator('.route-algo-astar')).toHaveCount(0);
    await expect(page.locator('.route-algo-dijkstra')).not.toHaveCount(0);
    await toggle.check();

    const marker = page.locator('.custom-pin-marker.pin-start');
    const box = await marker.boundingBox();
    expect(box).not.toBeNull();
    await page.mouse.move(box!.x + 22, box!.y + 24); await page.mouse.down();
    await page.mouse.move(box!.x + 65, box!.y + 44, { steps: 10 }); await page.mouse.up();
    await expect(page.locator('.results-card')).toHaveCount(0);
    await expect(page.locator('.leaflet-overlay-pane path')).toHaveCount(0);

    await page.getByRole('button', { name: 'Эхлэл цэгийг арилгах', exact: true }).click();
    await expect(marker).toHaveCount(0);
    await expect(page.locator('.custom-pin-marker.pin-end')).toHaveCount(1);
    await page.getByRole('button', { name: 'Миний одоогийн байршлыг эхлэл болгох', exact: true }).click();
    await expect(marker).toHaveCount(1);
    await page.getByRole('button', { name: 'Газрын зургийг цэвэрлэх', exact: true }).click();
    await expect(page.locator('.custom-pin-marker')).toHaveCount(0);
    expect(errors).toEqual([]);
});

test('Clear invalidates an HTTP response that is still in flight', async ({ page }) => {
    await page.goto('/'); await preset(page);
    let release!: () => void;
    const gate = new Promise<void>(resolve => { release = resolve; });
    await page.route('**/path?**', async request => {
        const response = await request.fetch();
        await gate;
        try { await request.fulfill({ response }); } catch { /* Browser aborts the old request. */ }
    });
    const pending = page.waitForRequest(request => request.url().includes('/path?'));
    await page.getByRole('button', { name: 'Зам тооцоолох', exact: true }).click(); await pending;
    await page.getByRole('button', { name: 'Газрын зургийг цэвэрлэх', exact: true }).click();
    release(); await page.unrouteAll({ behavior: 'wait' });
    await expect(page.locator('.results-card')).toHaveCount(0);
    await expect(page.locator('.custom-pin-marker')).toHaveCount(0);
    await expect(page.locator('.leaflet-overlay-pane path')).toHaveCount(0);
});

for (const [width, height] of [[320, 568], [390, 844], [767, 1024], [768, 1024], [1440, 1000], [844, 390]]) {
    test(`responsive map and mode buttons at ${width} by ${height}`, async ({ page }) => {
        await page.setViewportSize({ width, height }); await page.goto('/');
        for (let cycle = 0; cycle < 3; cycle++) {
            await page.getByRole('button', { name: 'Цэсийг хураах', exact: true }).click();
            await expect(page.locator('.leaflet-map')).toHaveJSProperty('clientHeight', height);
            await expect(page.locator('.leaflet-map')).toHaveJSProperty('clientWidth', width);
            await page.getByRole('button', { name: 'Цэс нээх', exact: true }).click();
        }
        for (const mode of ['Бүгд', 'Явган', 'Дугуй', 'Автобус', 'Машин']) {
            const button = page.getByRole('group', { name: 'Зорчих төрөл', exact: true }).getByRole('button', { name: mode, exact: true });
            await button.click(); await expect(button).toHaveAttribute('aria-pressed', 'true');
            const box = await button.boundingBox(), panel = await page.locator('#route-panel').boundingBox();
            expect(box!.x).toBeGreaterThanOrEqual(panel!.x - 1);
            expect(box!.x + box!.width).toBeLessThanOrEqual(panel!.x + panel!.width + 1);
        }
        expect(await page.evaluate(() => document.body.scrollWidth <= innerWidth)).toBe(true);
    });
}
