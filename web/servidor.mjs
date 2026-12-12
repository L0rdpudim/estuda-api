// Servidor estático do site para desenvolvimento e testes (sem dependências).
// Uso: node servidor.mjs   ·   PORTA=5500 e ESTUDA_API=http://localhost:8080/api/v1 (padrões)
// Só GET/HEAD, só arquivos desta pasta (sem node_modules, testes ou arquivos ocultos), com cabeçalhos
// de segurança. A CSP só libera chamadas para a API configurada. Em produção, use um servidor web
// com os mesmos cabeçalhos.
import { createServer } from "node:http";
import { readFile } from "node:fs/promises";
import { extname, join, normalize, sep } from "node:path";
import { fileURLToPath } from "node:url";

const raiz = fileURLToPath(new URL(".", import.meta.url));
const porta = Number(process.env.PORTA || 5500);
const apiUrl = new URL(process.env.ESTUDA_API || "http://localhost:8080/api/v1");
if (!/^https?:$/.test(apiUrl.protocol)) throw new Error("ESTUDA_API deve ser http(s).");

const tipos = {
  ".html": "text/html; charset=utf-8", ".js": "text/javascript; charset=utf-8", ".css": "text/css; charset=utf-8",
  ".mp3": "audio/mpeg", ".wav": "audio/wav", ".svg": "image/svg+xml", ".png": "image/png", ".ico": "image/x-icon"
};
const bloqueados = /(^|[\\/])(node_modules|testes|test-results|playwright-report|\.[^\\/]*)([\\/]|$)|\.(mjs|json|md)$/i;

const cabecalhos = {
  "Content-Security-Policy": [
    "default-src 'self'", "script-src 'self'", "style-src 'self' 'unsafe-inline'", "img-src 'self' data:",
    "media-src 'self'", `connect-src 'self' ${apiUrl.origin}`, "object-src 'none'", "base-uri 'none'",
    "form-action 'none'", "frame-ancestors 'none'"
  ].join("; "),
  "X-Content-Type-Options": "nosniff",
  "Referrer-Policy": "no-referrer",
  "X-Frame-Options": "DENY",
  "Permissions-Policy": "camera=(), microphone=(), geolocation=()",
  "Cache-Control": "no-cache"
};
const configJs = `window.ESTUDA_CONFIG = Object.freeze({ api: ${JSON.stringify(apiUrl.href.replace(/\/+$/, ""))} });\n`;

createServer(async (req, res) => {
  if (req.method !== "GET" && req.method !== "HEAD") {
    res.writeHead(405, { ...cabecalhos, Allow: "GET, HEAD" }).end();
    return;
  }
  let caminho;
  try {
    caminho = decodeURIComponent(new URL(req.url, "http://site").pathname);
  } catch {
    res.writeHead(400, cabecalhos).end();
    return;
  }
  if (caminho === "/") caminho = "/index.html";
  const arquivo = normalize(join(raiz, caminho));
  if (!arquivo.startsWith(raiz.endsWith(sep) ? raiz : raiz + sep) || bloqueados.test(caminho) || !tipos[extname(arquivo)]) {
    res.writeHead(404, cabecalhos).end();
    return;
  }
  try {
    const corpo = caminho === "/config.js" && process.env.ESTUDA_API ? configJs : await readFile(arquivo);
    res.writeHead(200, { ...cabecalhos, "Content-Type": tipos[extname(arquivo)] });
    res.end(req.method === "HEAD" ? undefined : corpo);
  } catch {
    res.writeHead(404, cabecalhos).end();
  }
}).listen(porta, "127.0.0.1", () => console.log(`Site em http://localhost:${porta} (API: ${apiUrl.href})`));
