export const CSP_PLACEHOLDER = '__STUDYMATCH_CSP__';

function originOf(value, protocols) {
  const url = new URL(value);
  if (!protocols.includes(url.protocol) || url.username || url.password
      || !/^[a-z0-9.:[\]-]+$/i.test(url.hostname)) {
    throw new Error('CSP requires an HTTP(S) API URL with a valid hostname and no credentials.');
  }
  return url.origin;
}

/** Production scripts must be same-origin. Dev grants only its request-specific nonce. */
export function contentSecurityPolicy({ apiUrl = 'http://localhost:8080/api', nonce, websocketUrl } = {}) {
  const apiOrigin = apiUrl.startsWith('/') && !apiUrl.startsWith('//')
    ? '' : originOf(apiUrl, ['http:', 'https:']);
  if (nonce && !/^[A-Za-z0-9+/=]+$/.test(nonce)) throw new Error('Invalid CSP nonce.');
  const nonceSource = nonce ? ` 'nonce-${nonce}'` : '';
  const websocket = nonce && websocketUrl ? ` ${originOf(websocketUrl, ['ws:', 'wss:'])}` : '';
  return [
    "default-src 'self'",
    `script-src 'self'${nonceSource}`,
    `style-src 'self' https://fonts.googleapis.com${nonceSource}`,
    // React uses style attributes for avatar sizes, grade bars and ECTS weights.
    "style-src-attr 'unsafe-inline'",
    "font-src 'self' data: https://fonts.gstatic.com",
    `img-src 'self' data:${apiOrigin ? ` ${apiOrigin}` : ''}`,
    `connect-src 'self'${apiOrigin ? ` ${apiOrigin}` : ''}${websocket}`,
    "object-src 'none'",
    "base-uri 'self'",
    "form-action 'self'",
    "frame-src 'none'"
  ].join('; ');
}
