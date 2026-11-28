#!/usr/bin/env python3
"""Linux verification of the prepared runtime under real cgroup-v2 memory limits."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import socket
import subprocess
import tempfile
import time
import urllib.request


def main():
    backend = Path(__file__).resolve().parents[1]
    parser = argparse.ArgumentParser()
    parser.add_argument('--startup-runs', type=int, default=3)
    parser.add_argument('--java-option', action='append', default=[])
    parser.add_argument('--skip-matrix', action='store_true')
    parser.add_argument('--output', type=Path, default=backend / 'docs/memory-verification-final.json')
    args = parser.parse_args()
    runtime = backend / 'target/runtime'
    dataset = backend / 'data/road_graph.bin.gz'
    if not (runtime / 'application.jsa').exists():
        parser.error('Run scripts/prepare_runtime.sh first.')
    rows = []
    with tempfile.TemporaryDirectory(prefix='mrng-memory-') as temp:
        for limit, heap in [(512, 256), (256, 160)]:
            for sample in range(args.startup_runs):
                unit = f'mrng-check-{os.getpid()}-{limit}-{sample}.service'
                log = Path(temp) / f'{limit}-{sample}.log'
                java = ['/usr/bin/java', '-Xms64m', f'-Xmx{heap}m', '-XX:+UseSerialGC', '-XX:+CompactStrings',
                        '-XX:TieredStopAtLevel=1', '-XX:MinHeapFreeRatio=10', '-XX:MaxHeapFreeRatio=20',
                        '-XX:ActiveProcessorCount=2', '-Dspring.backgroundpreinitializer.ignore=true',
                        *args.java_option, '-XX:SharedArchiveFile=application.jsa', '-jar', 'application.jar',
                        '--app.dataset.path=' + str(dataset), '--server.port=5002', '--server.address=127.0.0.1']
                command = ['systemd-run', '--user', '--quiet', '--unit=' + unit,
                           f'--property=MemoryMax={limit}M', '--property=MemorySwapMax=0',
                           '--property=StandardOutput=append:' + str(log), '--property=StandardError=append:' + str(log),
                           '--working-directory=' + str(runtime), *java]
                begin = time.perf_counter()
                subprocess.run(command, check=True)
                try:
                    deadline = time.monotonic() + 30
                    while True:
                        try:
                            with socket.create_connection(('127.0.0.1', 5002), timeout=.03):
                                break
                        except OSError:
                            if time.monotonic() >= deadline:
                                raise RuntimeError(log.read_text())
                            time.sleep(.01)
                    ready_ms = (time.perf_counter() - begin) * 1000
                    first = time.perf_counter()
                    with urllib.request.urlopen('http://127.0.0.1:5002/path?start_lat=47.921&start_lon=106.918&end_lat=47.925&end_lon=106.930&algo=all', timeout=20) as response:
                        body = json.load(response)
                        assert {'astar', 'dijkstra', 'bfs'}.issubset(body)
                    first_http_ms = (time.perf_counter() - first) * 1000
                    pid = subprocess.check_output(['systemctl', '--user', 'show', unit, '-p', 'MainPID', '--value'], text=True).strip()
                    subprocess.run(['jcmd', pid, 'GC.run'], capture_output=True, check=True)
                    startup_heap = subprocess.check_output(['jcmd', pid, 'GC.heap_info'], text=True)
                    if sample == 0 and not args.skip_matrix:
                        subprocess.run(['python3', 'scripts/verify_api.py', '--base-url', 'http://127.0.0.1:5002',
                                        '--output', str(args.output.parent / f'api-verification-cds-{limit}m.json')], cwd=backend, check=True)
                    text = subprocess.check_output(['systemctl', '--user', 'show', unit, '-p', 'MemoryCurrent', '-p', 'MemoryPeak',
                                                    '-p', 'MemoryMax', '-p', 'MemorySwapMax', '-p', 'ControlGroup'], text=True)
                    properties = dict(line.split('=', 1) for line in text.splitlines() if '=' in line)
                    status = '\n'.join(line for line in Path(f'/proc/{pid}/status').read_text().splitlines()
                                       if line.startswith(('VmRSS', 'VmHWM', 'Threads')))
                    row = {'limit_mib': limit, 'xmx_mib': heap, 'sample': sample, 'tcp_ready_ms': round(ready_ms, 3),
                           'first_http_ms': round(first_http_ms, 3), 'first_route_ready_ms': round(ready_ms + first_http_ms, 3),
                           'startup_heap_after_gc': startup_heap, 'process_memory': status, 'cgroup': properties,
                           'full_api_matrix': sample == 0 and not args.skip_matrix, 'startup_log': log.read_text(), 'java_command': java}
                    rows.append(row)
                    print(f'{limit} MiB limit: TCP {ready_ms:.1f} ms, first route {ready_ms + first_http_ms:.1f} ms; sample {sample}', flush=True)
                finally:
                    subprocess.run(['systemctl', '--user', 'stop', unit], capture_output=True, check=True)
    report = {'method': 'systemd user services with kernel cgroup-v2 MemoryMax, MemorySwapMax=0; not a Docker image test',
              'dataset_sha256': hashlib.sha256(dataset.read_bytes()).hexdigest(), 'runs': rows}
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, indent=2))
    print('Report:', args.output)


if __name__ == '__main__':
    main()
