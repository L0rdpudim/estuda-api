import { defineConfig } from "@playwright/test";
import { API, PORTA_SITE, SITE } from "./testes/ambiente.mjs";

// Testes de ponta a ponta: site real + API real + banco temporário (ver testes/ambiente.mjs).
export default defineConfig({
  testDir: "./testes",
  testMatch: "*.spec.mjs",
  globalSetup: "./testes/ambiente.mjs",
  workers: 1,
  timeout: 60_000,
  reporter: [["list"]],
  use: { baseURL: SITE, browserName: "chromium", locale: "pt-BR", trace: "retain-on-failure" },
  webServer: {
    command: "node servidor.mjs",
    url: SITE,
    reuseExistingServer: false,
    env: { PORTA: String(PORTA_SITE), ESTUDA_API: API }
  }
});
