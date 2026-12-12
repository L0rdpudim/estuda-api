// Ambiente dos testes de navegador: banco temporário, migrations e conteúdo aplicados pelo dono,
// API no ar com o usuário restrito (estuda_publico) e CORS só para o site dos testes.
// Tudo é apagado no fim (banco e usuários de banco). Senhas temporárias nunca são impressas.
// Precisa de: PostgreSQL local, DB_PASSWORD (senha do postgres) e o jar da API (mvnw package).
import { spawn, spawnSync } from "node:child_process";
import { randomUUID } from "node:crypto";
import { existsSync } from "node:fs";
import { fileURLToPath } from "node:url";

export const PORTA_API = 18096;
export const PORTA_SITE = 5599;
export const SITE = `http://127.0.0.1:${PORTA_SITE}`;
export const API = `http://127.0.0.1:${PORTA_API}/api/v1`;

const PSQL = process.env.PSQL || "C:\\Program Files\\PostgreSQL\\17\\bin\\psql.exe";
const JAR = process.env.ESTUDA_API_JAR
  || fileURLToPath(new URL("../../target/apoio-estudos-api-0.0.1-SNAPSHOT.jar", import.meta.url));
const SCRIPT_USUARIOS = fileURLToPath(new URL("../../scripts/db/usuarios-banco.sql", import.meta.url));
const JAVA = process.env.JAVA_HOME ? `${process.env.JAVA_HOME}\\bin\\java` : "java";
export const BANCO = "estuda_web_testes";

/** Roda SQL como o dono (postgres), pela entrada padrão: nada sensível na linha de comando. */
export function sql(comando, banco = BANCO) {
  const r = spawnSync(PSQL, ["-U", "postgres", "-h", "localhost", "-d", banco, "-v", "ON_ERROR_STOP=1", "-qAt"], {
    input: comando, encoding: "utf8", env: { ...process.env, PGPASSWORD: process.env.DB_PASSWORD, PGCLIENTENCODING: "UTF8" }
  });
  if (r.status !== 0) throw new Error(`psql falhou: ${(r.stderr || "").trim()}`);
  return r.stdout.trim();
}

async function subirApi(env) {
  const processo = spawn(JAVA, ["-jar", JAR, `--server.port=${PORTA_API}`], {
    env: { ...process.env, DB_URL: `jdbc:postgresql://localhost:5432/${BANCO}`, ...env }, stdio: "ignore"
  });
  for (let i = 0; i < 90; i++) {
    if (processo.exitCode !== null) throw new Error("A API não subiu (veja se o catálogo do banco conflita com o conteúdo).");
    try {
      if ((await fetch(`${API}/status`)).ok) return processo;
    } catch { /* ainda subindo */ }
    await new Promise((r) => setTimeout(r, 1000));
  }
  processo.kill();
  throw new Error("A API não respondeu em 90 s.");
}

function limpar() {
  sql(`DROP DATABASE IF EXISTS ${BANCO} WITH (FORCE);`, "postgres");
  sql("DROP ROLE IF EXISTS estuda_publico; DROP ROLE IF EXISTS estuda_admin;", "postgres");
}

export default async function prepararAmbiente() {
  if (!process.env.DB_PASSWORD) throw new Error("Defina DB_PASSWORD (senha do postgres) para os testes.");
  if (!existsSync(JAR)) throw new Error(`Jar da API não encontrado: ${JAR}. Rode "mvnw package" na raiz do repositório.`);
  // Os usuários de banco são globais no servidor: não mexe se já existirem.
  if (sql("SELECT count(*) FROM pg_roles WHERE rolname IN ('estuda_publico','estuda_admin');", "postgres") !== "0") {
    throw new Error("Os usuários estuda_publico/estuda_admin já existem neste PostgreSQL; os testes não vão alterá-los.");
  }
  let api = null;
  try {
    sql(`DROP DATABASE IF EXISTS ${BANCO} WITH (FORCE); CREATE DATABASE ${BANCO};`, "postgres");
    // 1) Dono aplica as migrations e o conteúdo inicial.
    const dono = await subirApi({ DB_USERNAME: "postgres", DB_PASSWORD: process.env.DB_PASSWORD });
    dono.kill();
    await new Promise((r) => dono.once("exit", r));
    // 2) Usuários restritos; a API passa a rodar como estuda_publico, sem Flyway.
    sql(`\\i '${SCRIPT_USUARIOS.replaceAll("\\", "/")}'`);
    const senha = randomUUID().replaceAll("-", "");
    sql(`ALTER ROLE estuda_publico PASSWORD '${senha}';`);
    api = await subirApi({ DB_USERNAME: "estuda_publico", DB_PASSWORD: senha, FLYWAY_ENABLED: "false", CORS_ORIGENS: SITE });
  } catch (e) {
    api?.kill();
    limpar();
    throw e;
  }
  return async () => {
    api.kill();
    await new Promise((r) => (api.exitCode !== null ? r() : api.once("exit", r)));
    limpar();
  };
}
