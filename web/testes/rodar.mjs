// Roda o Playwright com o navegador guardado dentro de node_modules (nada instalado fora desta pasta).
// Uso: npm run instalar-navegador (uma vez) · npm test
import { spawnSync } from "node:child_process";
import { fileURLToPath } from "node:url";

const cli = fileURLToPath(new URL("../node_modules/@playwright/test/cli.js", import.meta.url));
const r = spawnSync(process.execPath, [cli, ...process.argv.slice(2)], {
  stdio: "inherit",
  env: { ...process.env, PLAYWRIGHT_BROWSERS_PATH: "0" }
});
process.exit(r.status ?? 1);
