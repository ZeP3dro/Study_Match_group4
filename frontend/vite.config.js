import { AsyncLocalStorage } from 'node:async_hooks'
import { randomBytes } from 'node:crypto'
import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'
import { defineConfig, loadEnv } from 'vite'
import react from '@vitejs/plugin-react'
import { CSP_PLACEHOLDER, contentSecurityPolicy } from './csp.js'

function cspPlugin(apiUrl) {
  const requests = new AsyncLocalStorage()
  const withFrameProtection = policy => `${policy}; frame-ancestors 'none'`
  return {
    name: 'studymatch-csp',
    configureServer(server) {
      server.middlewares.use((request, response, next) => {
        const nonce = randomBytes(18).toString('base64')
        const protocol = server.config.server.https ? 'wss' : 'ws'
        const websocketUrl = `${protocol}://${request.headers.host}`
        const policy = contentSecurityPolicy({ apiUrl, nonce, websocketUrl })
        response.setHeader('Content-Security-Policy', withFrameProtection(policy))
        // Never reuse cached HTML with a previous request's nonce.
        response.setHeader('Cache-Control', 'no-store')
        delete request.headers['if-none-match']
        requests.run({ nonce, policy }, next)
      })
    },
    transformIndexHtml: {
      order: 'post',
      handler(html, context) {
        const request = context.server ? requests.getStore() : undefined
        if (context.server && !request) throw new Error('Missing development CSP request context.')
        const policy = request?.policy || contentSecurityPolicy({ apiUrl })
        if (!html.includes(CSP_PLACEHOLDER)) throw new Error('Missing CSP meta placeholder.')
        let result = html.replace(CSP_PLACEHOLDER, policy)
        if (request) {
          // Nonce the trusted HTML produced by Vite/React, not arbitrary runtime scripts.
          result = result.replace(/<(script|style)\b/g, `<$1 nonce="${request.nonce}"`)
          result = result.replace('<head>', `<head><meta property="csp-nonce" nonce="${request.nonce}">`)
        }
        return result
      }
    },
    configurePreviewServer(server) {
      // Read the compiled policy, preserving the API origin selected at build time.
      const html = readFileSync(resolve(server.config.root, server.config.build.outDir, 'index.html'), 'utf8')
      const policy = html.match(/http-equiv="Content-Security-Policy" content="([^"]+)"/)?.[1]
      if (!policy || policy.includes(CSP_PLACEHOLDER)) throw new Error('Missing compiled CSP policy.')
      server.middlewares.use((_request, response, next) => {
        response.setHeader('Content-Security-Policy', withFrameProtection(policy))
        next()
      })
    }
  }
}

export default defineConfig(({ mode }) => ({
  plugins: [react(), cspPlugin(loadEnv(mode, process.cwd(), 'VITE_').VITE_API_URL || 'http://localhost:8080/api')],
  server: {
    port: 5173,
    strictPort: true,
    headers: { 'Cache-Control': 'no-store' }
  },
  preview: {
    port: 5173,
    strictPort: true
  }
}))
