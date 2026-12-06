import assert from 'node:assert/strict';
import test from 'node:test';
import { createServer, preview } from 'vite';
import { contentSecurityPolicy } from './csp.js';

const directives = policy => Object.fromEntries(policy.split('; ').map(value => {
  const [name, ...sources] = value.split(' ');
  return [name, sources];
}));

test('production blocks arbitrary/inline scripts and allows only the configured API origin', () => {
  const policy = directives(contentSecurityPolicy({ apiUrl: 'https://api.example.test/api' }));
  assert.deepEqual(policy['script-src'], ["'self'"]);
  assert.deepEqual(policy['connect-src'], ["'self'", 'https://api.example.test']);
  assert.deepEqual(policy['object-src'], ["'none'"]);
  assert.ok(policy['img-src'].includes('https://api.example.test'));
  assert.ok(policy['style-src'].includes('https://fonts.googleapis.com'));
  assert.ok(policy['font-src'].includes('https://fonts.gstatic.com'));
});

test('same-origin API deployments need no additional network origin', () => {
  assert.deepEqual(directives(contentSecurityPolicy({ apiUrl: '/api' }))['connect-src'], ["'self'"]);
});

test('development permits its nonce and exact HMR origin without unsafe-inline scripts', () => {
  const policy = directives(contentSecurityPolicy({ nonce: 'randomRequestNonce123', websocketUrl: 'ws://localhost:15184' }));
  assert.deepEqual(policy['script-src'], ["'self'", "'nonce-randomRequestNonce123'"]);
  assert.ok(policy['connect-src'].includes('ws://localhost:15184'));
  assert.ok(!policy['script-src'].includes("'unsafe-inline'"));
});

test('credentials, unsupported schemes and directive injection are rejected', () => {
  for (const apiUrl of ['javascript:alert(1)', 'https://user:secret@example.test', 'https://example.test;script-src']) {
    assert.throws(() => contentSecurityPolicy({ apiUrl }));
  }
  assert.throws(() => contentSecurityPolicy({ nonce: "x'; script-src *" }));
});

test('real dev responses isolate concurrent nonces and never reuse cached HTML', async () => {
  const server = await createServer({ logLevel: 'silent', server: { host: '127.0.0.1', port: 0 } });
  try {
    await server.listen();
    const url = `http://127.0.0.1:${server.httpServer.address().port}`;
    const responses = await Promise.all(Array.from({ length: 5 }, async () => {
      const response = await fetch(url);
      const html = await response.text();
      const policy = response.headers.get('Content-Security-Policy');
      const nonce = policy.match(/'nonce-([^']+)'/)[1];
      assert.equal(response.status, 200);
      assert.equal(response.headers.get('Cache-Control'), 'no-store');
      const scripts = html.match(/<script\b[^>]*>/g);
      assert.ok(scripts.length > 0);
      assert.ok(scripts.every(script => script.includes(`nonce="${nonce}"`)));
      assert.ok(!html.includes('__STUDYMATCH_CSP__'));
      assert.ok(policy.includes(`ws://127.0.0.1:${server.httpServer.address().port}`));
      return { nonce, etag: response.headers.get('ETag') };
    }));
    assert.equal(new Set(responses.map(response => response.nonce)).size, 5);
    const reload = await fetch(url, { headers: { 'If-None-Match': responses[0].etag } });
    assert.equal(reload.status, 200);
    assert.ok(!responses.some(response => reload.headers.get('Content-Security-Policy').includes(response.nonce)));
  } finally {
    await server.close();
  }
});

test('preview enforces the compiled policy without adding dev permissions', async () => {
  const server = await preview({ logLevel: 'silent', preview: { host: '127.0.0.1', port: 0 } });
  try {
    const response = await fetch(`http://127.0.0.1:${server.httpServer.address().port}/account`);
    const html = await response.text();
    const meta = html.match(/http-equiv="Content-Security-Policy" content="([^"]+)"/)[1];
    const header = response.headers.get('Content-Security-Policy');
    assert.equal(header, `${meta}; frame-ancestors 'none'`);
    assert.ok(header.includes("script-src 'self';"));
    assert.ok(!header.includes('nonce-') && !header.includes('ws://'));
    assert.ok(html.match(/<script\b[^>]*>/g).every(script => script.includes('src=')));
    assert.ok(html.indexOf('Content-Security-Policy') < html.indexOf('<script'));
  } finally {
    await new Promise((resolve, reject) => server.httpServer.close(error => error ? reject(error) : resolve()));
  }
});
