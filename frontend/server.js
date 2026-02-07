const http = require("http");
const fs = require("fs");
const path = require("path");
const { URL } = require("url");

const distDir = path.join(__dirname, "dist");
const backendHost = process.env.BACKEND_HOST || "backend";
const backendPort = Number(process.env.BACKEND_PORT || 8080);

const mimeTypes = {
  ".html": "text/html; charset=utf-8",
  ".js": "application/javascript; charset=utf-8",
  ".css": "text/css; charset=utf-8",
  ".json": "application/json; charset=utf-8",
  ".svg": "image/svg+xml",
  ".png": "image/png",
  ".jpg": "image/jpeg",
  ".jpeg": "image/jpeg",
  ".gif": "image/gif",
  ".woff": "font/woff",
  ".woff2": "font/woff2",
  ".ttf": "font/ttf"
};

const sendFile = (res, filePath) => {
  try {
    const stat = fs.statSync(filePath);
    if (!stat.isFile()) {
      res.writeHead(404);
      res.end();
      return;
    }
    const ext = path.extname(filePath).toLowerCase();
    const contentType = mimeTypes[ext] || "application/octet-stream";
    res.writeHead(200, { "Content-Type": contentType, "Content-Length": stat.size });
    fs.createReadStream(filePath).pipe(res);
  } catch {
    res.writeHead(404);
    res.end();
  }
};

const proxyToBackend = (req, res, pathname, search) => {
  const rest = pathname.replace(/^\/asset\/api\/?/, "");
  const targetPath = `/api/${rest}${search || ""}`;
  const proxyReq = http.request(
    {
      host: backendHost,
      port: backendPort,
      path: targetPath,
      method: req.method,
      headers: { ...req.headers, host: backendHost }
    },
    (proxyRes) => {
      res.writeHead(proxyRes.statusCode || 502, proxyRes.headers);
      proxyRes.pipe(res);
    }
  );
  proxyReq.on("error", () => {
    res.writeHead(502);
    res.end();
  });
  req.pipe(proxyReq);
};

http
  .createServer((req, res) => {
    const url = new URL(req.url || "/", `http://${req.headers.host || "localhost"}`);
    const pathname = url.pathname;

    if (pathname.startsWith("/asset/api/")) {
      proxyToBackend(req, res, pathname, url.search);
      return;
    }

    if (pathname === "/" || !pathname.startsWith("/asset")) {
      res.writeHead(302, { Location: "/asset/login" });
      res.end();
      return;
    }

    let relativePath = pathname.replace(/^\/asset\/?/, "");
    if (!relativePath) {
      relativePath = "index.html";
    }
    const filePath = path.join(distDir, relativePath);
    if (fs.existsSync(filePath) && fs.statSync(filePath).isFile()) {
      sendFile(res, filePath);
      return;
    }
    sendFile(res, path.join(distDir, "index.html"));
  })
  .listen(80, () => {
    console.log("Frontend server listening on :80");
  });
