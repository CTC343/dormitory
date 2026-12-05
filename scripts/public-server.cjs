const path = require('path'),
  fs = require('fs'),
  express = require('../vue/node_modules/express'),
  {
    createProxyMiddleware: createProxyMiddleware,
  } = require('../vue/node_modules/http-proxy-middleware'),
  app = express(),
  dist = path.resolve(__dirname, '../vue/dist'),
  backend = 'http://127.0.0.1:9091',
  port = Number(process.env.PUBLIC_PORT || 8088);
if (!fs.existsSync(path.join(dist, 'index.html')))
  throw new Error('Build the Vue frontend before starting the public server.');
app.disable('x-powered-by');
app.use((req, res, next) => {
  if (req.headers.origin)
    try {
      const originUrl = new URL(req.headers.origin);
      if (!['http:', 'https:'].includes(originUrl.protocol) || originUrl.host !== req.headers.host)
        return res.status(403).send('Origin not allowed');
    } catch {
      return res.status(403).send('Invalid origin');
    }
  next();
});
app.use(
  '/api',
  createProxyMiddleware({
    target: backend,
    changeOrigin: !0,
    pathRewrite: {
      '^/api': '',
    },
    logLevel: 'warn',
    onProxyReq(proxyReq, req) {
      req.headers.origin && proxyReq.setHeader('Origin', backend);
      proxyReq.removeHeader('Forwarded');
      proxyReq.removeHeader('X-Forwarded-Host');
      proxyReq.removeHeader('X-Forwarded-Proto');
      proxyReq.removeHeader('X-Forwarded-Port');
    },
    onError(error, req, res) {
      console.error('Backend proxy error:', error.code);
      res.headersSent ||
        res.status(502).json({
          code: '502',
          msg: 'Backend unavailable',
        });
    },
  })
);
app.use(
  express.static(dist, {
    dotfiles: 'deny',
  })
);
app.get('*', (req, res) => res.sendFile(path.join(dist, 'index.html')));
const server = app.listen(port, '127.0.0.1', () => {
  console.log(`Public entry point: http://127.0.0.1:${port}`);
});
server.on('error', (error) => {
  console.error(error.message);
  process.exit(1);
});
