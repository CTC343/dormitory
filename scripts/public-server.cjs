// Local public entry point: built Vue files and the same-origin backend API.
const path = require('path');
const fs = require('fs');
const express = require('../vue/node_modules/express');
const { createProxyMiddleware } = require('../vue/node_modules/http-proxy-middleware');

const app = express();
const dist = path.resolve(__dirname, '../vue/dist');
const backend = 'http://127.0.0.1:9091';
const port = Number(process.env.PUBLIC_PORT || 8088);
if (!fs.existsSync(path.join(dist, 'index.html'))) {
  throw new Error('Build the Vue frontend before starting the public server.');
}
app.disable('x-powered-by');
app.use((req, res, next) => {
  // Only the website itself may make browser requests to this entry point.
  if (req.headers.origin) {
    try {
      const origin = new URL(req.headers.origin);
      if (!['http:', 'https:'].includes(origin.protocol) || origin.host !== req.headers.host) {
        return res.status(403).send('Origin not allowed');
      }
    } catch {
      return res.status(403).send('Invalid origin');
    }
  }
  next();
});
app.use('/api', createProxyMiddleware({
  target: backend,
  changeOrigin: true,
  pathRewrite: { '^/api': '' },
  logLevel: 'warn',
  onProxyReq(proxyReq, req) {
    // The gateway validated the browser origin. The backend receives a local,
    // same-origin request, without requiring wildcard CORS permissions.
    if (req.headers.origin) proxyReq.setHeader('Origin', backend);
    proxyReq.removeHeader('Forwarded');
    proxyReq.removeHeader('X-Forwarded-Host');
    proxyReq.removeHeader('X-Forwarded-Proto');
    proxyReq.removeHeader('X-Forwarded-Port');
  },
  onError(error, req, res) {
    console.error('Backend proxy error:', error.code);
    if (!res.headersSent) res.status(502).json({ code: '502', msg: 'Backend unavailable' });
  }
}));
app.use(express.static(dist, { dotfiles: 'deny' }));
app.get('*', (req, res) => res.sendFile(path.join(dist, 'index.html')));
const server = app.listen(port, '127.0.0.1', () => {
  console.log(`Public entry point: http://127.0.0.1:${port}`);
});
server.on('error', error => { console.error(error.message); process.exit(1); });
