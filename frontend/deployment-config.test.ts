// @vitest-environment node
import { readFileSync } from 'node:fs';
import { describe, expect, it } from 'vitest';
import { resolveConfig } from 'vite';

describe('deployment routing', () => {
    it('routes cloud API requests to the container before the SPA fallback', () => {
        const config = JSON.parse(readFileSync('../vercel.json', 'utf8'));
        expect(config.services.backend).toMatchObject({ root: 'backend', runtime: 'container', entrypoint: 'Dockerfile' });
        expect(config.services.frontend).toMatchObject({ root: 'frontend', framework: 'vite', outputDirectory: 'dist' });
        expect(config.rewrites[0]).toEqual({ source: '/path', destination: { service: 'backend' } });
        expect(config.rewrites[1]).toEqual({ source: '/(.*)', destination: { service: 'frontend' } });
        expect(config.services.frontend.rewrites).toContainEqual({ source: '/(.*)', destination: '/index.html' });
    });
    it('publishes the same frontend port that Nginx listens on', () => {
        const nginx = readFileSync('nginx.conf', 'utf8');
        const dockerfile = readFileSync('Dockerfile', 'utf8');
        const compose = readFileSync('../docker-compose.yaml', 'utf8');
        const port = nginx.match(/listen\s+(\d+)/)?.[1];
        expect(port).toBeDefined();
        expect(dockerfile).toContain(`EXPOSE ${port}`);
        expect(compose).toContain(`3000:${port}`);
        expect(nginx).toContain('proxy_pass http://backend:5000');
    });
    it('configures the development path proxy to the backend', async () => {
        const config = await resolveConfig({ configFile: 'vite.config.ts' }, 'serve');
        expect(config.server.proxy?.['/path']).toMatchObject({ target: 'http://localhost:5000', changeOrigin: true });
    });
});
