#!/usr/bin/env python3
"""Exercise the real REST contract, modes, presets and concurrent pooled searches."""
import argparse
import concurrent.futures
import json
import time
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--base-url', default='http://127.0.0.1:5000')
    parser.add_argument('--output', type=Path, default=Path('docs/api-verification.json'))
    args = parser.parse_args()
    base = args.base_url.rstrip('/')
    start = {'start_lat': 47.921, 'start_lon': 106.918, 'end_lat': 47.925, 'end_lon': 106.930}
    fields = {'path', 'total_distance', 'distance', 'execution_time_ms', 'total_time', 'time', 'node_count'}
    row_fields = fields | {'segments', 'start_gap_m', 'end_gap_m'}
    pedestrian = {'start_lat': 47.9188, 'start_lon': 106.9176, 'end_lat': 47.91807, 'end_lon': 106.92598}
    rows = []

    def request(params):
        url = base + '/path?' + urllib.parse.urlencode(params)
        before = time.perf_counter()
        req = urllib.request.Request(url, headers={'Origin': 'http://localhost:5173'})
        with urllib.request.urlopen(req, timeout=30) as response:
            assert response.status == 200
            assert response.headers.get('Access-Control-Allow-Origin') == 'http://localhost:5173'
            data = json.load(response)
        return data, round((time.perf_counter() - before) * 1000, 3)

    for mode in ['all', 'walk', 'bike', 'transit', 'car', 'walking', 'cycling', 'driving']:
        endpoints = pedestrian if mode in ['walk', 'walking'] else start
        for algorithm in ['astar', 'dijkstra', 'bfs', 'all']:
            data, wall = request({**endpoints, 'mode': mode, 'algo': algorithm})
            keys = ['dijkstra', 'astar', 'bfs'] if algorithm == 'all' else [algorithm]
            assert set(data) == set(keys) | (fields - {'node_count'})
            metrics = {}
            for key in keys:
                row = data[key]
                assert set(row) == row_fields
                assert row['path'] and all(set(p) == {'lat', 'lng'} for p in row['path'])
                if mode == 'all':
                    assert abs(row['path'][0]['lat'] - endpoints['start_lat']) <= 1e-6
                    assert abs(row['path'][-1]['lng'] - endpoints['end_lon']) <= 1e-6
                else:
                    assert row['start_gap_m'] >= 0 and row['end_gap_m'] >= 0
                    assert all(leg['mapped'] and leg['mode'] != 'connector' for leg in row['segments'])
                    if mode in ['walk', 'walking']:
                        assert all(leg['mode'] == 'walking' for leg in row['segments'])
                assert all(leg['distance'] >= 0 and leg['duration'] >= 0 and len(leg['path']) >= 2 for leg in row['segments'])
                assert row['total_distance'] == row['distance'] >= 0
                assert row['total_time'] == row['time'] >= 0
                assert row['execution_time_ms'] >= 0
                assert isinstance(row['node_count'], int) and row['node_count'] > 0
                metrics[key] = {k: row[k] for k in fields - {'path'}}
            assert data['path'] == data[keys[0]]['path']
            if algorithm == 'all':
                assert abs(data['astar']['distance'] - data['dijkstra']['distance']) <= .1
            rows.append({'mode': mode, 'algorithm': algorithm, 'http_ms': wall, 'metrics': metrics})

    presets = [
        (47.9188, 106.9176, 47.8864, 106.9142),
        (47.9174, 106.9063, 47.8540, 106.7645),
        (47.9157, 106.9665, 47.9135, 106.8282),
        (49.4867, 105.9228, 47.9188, 106.9176),
    ]
    for coordinates in presets:
        params = dict(zip(['start_lat', 'start_lon', 'end_lat', 'end_lon'], coordinates))
        data, wall = request({**params, 'algo': 'all'})
        assert abs(data['astar']['distance'] - data['dijkstra']['distance']) <= 1
        rows.append({'preset': list(coordinates), 'http_ms': wall, 'algorithms': {k: {'distance': data[k]['distance'], 'compute_ms': data[k]['execution_time_ms'], 'points': len(data[k]['path'])} for k in ['astar', 'dijkstra', 'bfs']}})

    for alias in ['a*']:
        data, _ = request({**start, 'algo': alias})
        assert alias in data
    for algorithm, expected in [('unknown', 400), ('dfs', 400), ('unknown,astar', 200)]:
        try:
            request({**start, 'algo': algorithm})
            assert expected == 200
        except urllib.error.HTTPError as error:
            assert error.code == expected
            assert 'error' in json.load(error)

    def concurrent_search(i):
        mode = ['walk', 'bike', 'transit', 'car'][i % 4]
        data, _ = request({**(pedestrian if mode == 'walk' else start), 'algo': 'all', 'mode': mode})
        assert abs(data['astar']['distance'] - data['dijkstra']['distance']) <= .1
        return mode

    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as executor:
        concurrent_modes = list(executor.map(concurrent_search, range(40)))
    report = {'base_url': base, 'matrix': rows, 'concurrent_requests': len(concurrent_modes), 'concurrency': 8, 'status': 'passed'}
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2))
    print(f'Passed: 32 algorithm/mode requests, 4 presets, aliases/errors, 40 concurrent requests; report: {args.output}')


if __name__ == '__main__':
    main()
