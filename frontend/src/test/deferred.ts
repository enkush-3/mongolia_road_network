export function deferred<T>() {
    let resolve!: (value: T) => void;
    let reject!: (reason: unknown) => void;
    const promise = new Promise<T>((yes, no) => { resolve = yes; reject = no; });
    return { promise, resolve, reject };
}

export function routeResponse(distance = 200) {
    return new Response(JSON.stringify({ astar: {
        path: [{ lat: 47.9, lng: 106.9 }, { lat: 47.902, lng: 106.902 }],
        total_distance: distance, total_time: 20, execution_time_ms: .1, node_count: 4,
    } }), { status: 200, headers: { 'Content-Type': 'application/json' } });
}
