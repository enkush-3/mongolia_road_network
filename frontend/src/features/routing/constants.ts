import { Bike, BusFront, Car, Footprints, Globe2 } from 'lucide-react';
import type { AlgorithmKey, Coordinate, RoadFilters, RoutePreset } from './types';

export const MAP_CENTER: Coordinate = [47.9185, 106.9177];
export const ALGORITHM_KEYS: AlgorithmKey[] = ['astar', 'dijkstra', 'bfs'];
export const ALGORITHMS = [
    { key: 'all', label: 'Бүгд (Харьцуулах)', badge: 'Зөвлөмж' },
    { key: 'astar', label: 'A*', badge: 'Чиглүүлсэн' },
    { key: 'dijkstra', label: 'Dijkstra', badge: 'Оновчтой' },
    { key: 'bfs', label: 'BFS', badge: 'Энгийн' },
] as const;
export const ALGO_STYLES = {
    dijkstra: { color: '#10b981', label: 'Dijkstra', weight: 6, zIndexOffset: 10, dashArray: undefined },
    astar: { color: '#6366f1', label: 'A*', weight: 3.5, zIndexOffset: 20, dashArray: undefined },
    bfs: { color: '#f59e0b', label: 'BFS', weight: 3, dashArray: '6, 6', zIndexOffset: 15 },
} satisfies Record<AlgorithmKey, { color: string; label: string; weight: number; zIndexOffset: number; dashArray?: string }>;
export const TRAVEL_MODES = [
    { key: 'all', icon: Globe2, label: 'Бүгд', desc: 'Авто болон бүх төрлийн замууд' },
    { key: 'walking', icon: Footprints, label: 'Явган', desc: 'Зөвхөн явган зам, явган бүс, жим, шат; холболтгүй бол маршрут олдохгүй' },
    { key: 'cycling', icon: Bike, label: 'Дугуй', desc: 'Унадаг дугуйн болон холимог замууд' },
    { key: 'transit', icon: BusFront, label: 'Автобус', desc: 'Замын ангиллаар шүүнэ; автобусны хуваарь тооцохгүй' },
    { key: 'driving', icon: Car, label: 'Машин', desc: 'Авто зам, суурин, гэр хорооллын зам' },
] as const;
export const DEFAULT_FILTERS: RoadFilters = {
    mode: 'all', minSpeed: '', access: '', fclass: [], surface: '', bridge: false, tunnel: false,
};
export const PRESET_ROUTES: RoutePreset[] = [
    { title: 'Сүхбаатарын талбай → Зайсан толгой', description: 'Хотын төвөөс өмнөд хэсэг рүү (Хан-Уул)', start: [47.9188, 106.9176], end: [47.8864, 106.9142] },
    { title: 'Улсын Их Дэлгүүр → Буянт-Ухаа нисэх буудал', description: 'Хотын төвөөс Буянт-Ухаа нисэх буудал руу', start: [47.9174, 106.9063], end: [47.8540, 106.7645] },
    { title: 'Офицеруудын ордон → 1-р хороолол (Драгон)', description: 'Улаанбаатарын зүүнээс баруун зах', start: [47.9157, 106.9665], end: [47.9135, 106.8282] },
    { title: 'Дархан хот → Улаанбаатар хот', description: 'Хот хоорондын төв авто зам', start: [49.4867, 105.9228], end: [47.9188, 106.9176] },
];
export const FCLASS_OPTIONS = [
    { value: 'footway', label: 'Явган хүний зам', category: 'Явган & Дугуй' },
    { value: 'pedestrian', label: 'Явган зорчигчийн бүс', category: 'Явган & Дугуй' },
    { value: 'path', label: 'Салхилах жим / зам', category: 'Явган & Дугуй' },
    { value: 'steps', label: 'Явган шат', category: 'Явган & Дугуй' },
    { value: 'cycleway', label: 'Унадаг дугуйн зам', category: 'Явган & Дугуй' },
    { value: 'living_street', label: 'Тайван бүс / Хотхон', category: 'Явган & Дугуй' },
    { value: 'residential', label: 'Орон сууцны зам', category: 'Суурин & Шороон' },
    { value: 'service', label: 'Үйлчилгээний зам', category: 'Суурин & Шороон' },
    { value: 'track', label: 'Гэр хороолол / Шороон зам', category: 'Суурин & Шороон' },
    { value: 'unclassified', label: 'Орон нутгийн зам', category: 'Суурин & Шороон' },
    { value: 'primary', label: 'Гол гудамж', category: 'Төв & Нийтийн тээвэр' },
    { value: 'secondary', label: 'Туслах гудамж', category: 'Төв & Нийтийн тээвэр' },
    { value: 'tertiary', label: 'Дүүргийн холбоос зам', category: 'Төв & Нийтийн тээвэр' },
    { value: 'trunk', label: 'Улсын чанартай зам', category: 'Төв & Нийтийн тээвэр' },
    { value: 'motorway', label: 'Хурдны зам', category: 'Төв & Нийтийн тээвэр' },
];
export function formatDuration(sec: number): string {
    if (sec < 60) return `${Math.round(sec)} сек`;
    const minutes = Math.round(sec / 60);
    return minutes < 60 ? `${minutes} мин` : `${Math.floor(minutes / 60)} ц ${minutes % 60} мин`;
}
