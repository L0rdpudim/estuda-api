// Fluxos principais do site com API e banco reais (ver ambiente.mjs).
import { expect, test } from "@playwright/test";
import { API, sql } from "./ambiente.mjs";

const SENHA = "senha-de-teste-123";
let sequencia = 0;
const novoEmail = (prefixo) => `${prefixo}-${Date.now()}-${++sequencia}@estuda.dev`;

// Erros de console (CSP, scripts) quebram o teste. Respostas 4xx esperadas da API (ex.: 401) o navegador
// também registra como erro de rede; essas não contam.
test.beforeEach(async ({ page }) => {
  page.errosDoConsole = [];
  page.on("console", (m) => m.type() === "error" && !/^Failed to load resource: .* status of 4\d\d/.test(m.text())
    && page.errosDoConsole.push(m.text()));
  page.on("pageerror", (e) => page.errosDoConsole.push(e.message));
});
test.afterEach(async ({ page }) => {
  expect(page.errosDoConsole).toEqual([]);
});

async function abrirFisica(page) {
  await page.goto("/");
  await page.getByRole("link", { name: "Explorar os anos" }).click();
  await page.locator('[data-stage-choice="medio"]').click();
  await page.locator('.year-card[data-year="3"]').click();
  await page.locator(".subject-item", { hasText: "Física" }).click();
}
async function abrirPasso(page, titulo) {
  await page.locator(".lesson-step-link", { hasText: titulo }).first().click();
}
async function cadastrar(page, perfil = "Estudante") {
  const email = novoEmail(perfil.toLowerCase());
  await page.getByRole("button", { name: "Entrar" }).first().click();
  const dialogo = page.locator("#accountDialog");
  await dialogo.getByRole("tab", { name: "Criar conta" }).click();
  await dialogo.getByLabel("Nome").fill(`Teste ${perfil}`);
  await dialogo.locator("#signupForm").getByLabel("E-mail").fill(email);
  await dialogo.locator("#signupForm").getByLabel(/Senha/).fill(SENHA);
  await dialogo.getByLabel(perfil).check();
  await dialogo.getByRole("button", { name: "Criar conta e entrar" }).click();
  await expect(page.locator(".account-name")).toContainText(`Teste ${perfil}`);
  // No primeiro login do estudante o questionário aparece (RN-017); aqui ele é ignorado.
  if (perfil === "Estudante") {
    await page.locator("#preferencesDialog").getByRole("button", { name: "Agora não" }).click();
    await expect(page.locator("#preferencesDialog")).toHaveCount(0);
  }
  return email;
}
const gabarito = (questaoId) => JSON.parse(sql(`SELECT gabarito::text FROM tb_questao WHERE id = ${Number(questaoId)};`));

test("visitante navega pelo catálogo da API e lê a teoria, sem progresso e sem questões", async ({ page }) => {
  await abrirFisica(page);
  await expect(page.locator(".topic-button")).toHaveText([/Refração da Luz/, /Lentes/]);
  await expect(page.locator(".topic-status")).toHaveCount(0);
  await page.locator(".topic-button", { hasText: "Refração da Luz" }).click();
  await expect(page.locator(".lesson-stage-content")).toContainText("refração da luz");
  await abrirPasso(page, "Prática");
  await expect(page.locator(".api-login-card").first()).toContainText("Entre para responder");
  await expect(page.locator(".quiz-question")).toHaveCount(0);
});

test("cadastro, login com erro da API e saída", async ({ page }) => {
  await page.goto("/");
  const email = await cadastrar(page);
  expect(await page.evaluate(() => Object.keys(localStorage).some((k) => /sessao|token/i.test(k)))).toBe(false);
  expect(await page.evaluate(() => sessionStorage.getItem("estuda-sessao"))).toContain("token");
  await page.getByRole("button", { name: "Sair" }).click();
  await page.getByRole("button", { name: "Entrar" }).first().click();
  const login = page.locator("#loginForm");
  await login.getByLabel("E-mail").fill(email);
  await login.getByLabel("Senha").fill("senha-errada-999");
  await login.getByRole("button", { name: "Entrar" }).click();
  await expect(login.locator(".account-feedback")).toContainText(/inválid|incorret/i);
  await login.getByLabel("Senha").fill(SENHA);
  await login.getByRole("button", { name: "Entrar" }).click();
  await expect(page.locator(".account-name")).toContainText("Teste Estudante");
});

test("estudante faz a aula de Lentes: a API corrige, salva e o progresso aparece", async ({ page }) => {
  await page.goto("/");
  await cadastrar(page);
  await abrirFisica(page);
  await expect(page.locator(".topic-status")).toHaveText(["0%", "0%"]);
  await page.locator(".topic-button", { hasText: "Lentes" }).click();
  await abrirPasso(page, "Prática");

  const respostaDaTentativa = page.waitForResponse((r) => r.url() === `${API}/tentativas` && r.request().method() === "POST");
  await page.getByRole("button", { name: "Começar as questões" }).click();
  const tentativa = await (await respostaDaTentativa).text();
  expect(tentativa).not.toMatch(/"correta"|"esperados"|explicacao/);   // gabarito não chega antes da verificação

  const questoes = page.locator(".quiz-question");
  await expect(questoes).toHaveCount(10);
  for (let i = 0; i < 10; i++) {
    const cartao = questoes.nth(i);
    const letra = gabarito(await cartao.getAttribute("data-questao")).correta;
    // Erra a primeira de propósito.
    const escolhida = i === 0 ? (letra === "A" ? "B" : "A") : letra;
    await cartao.locator(`input[value="${escolhida}"]`).check();
    await cartao.getByRole("button", { name: "Verificar resposta" }).click();
    await expect(cartao.locator(".quiz-explanation")).toContainText(i === 0 ? `Resposta correta: ${letra}` : "Resposta correta!");
  }
  await page.getByRole("button", { name: "Finalizar e ver resultado" }).click();
  await expect(page.locator(".quiz-score")).toContainText("9/10");

  await page.locator(".lesson-back-subject").click();
  await expect(page.locator(".topic-button", { hasText: "Lentes" }).locator(".topic-status")).toHaveText("100%");
  await expect(page.locator(".topic-button", { hasText: "Refração" }).locator(".topic-status")).toHaveText("0%");
});

test("prática sorteada: tabela corrigida campo a campo, com vírgula e sem acento", async ({ page }) => {
  await page.goto("/");
  await cadastrar(page);
  await abrirFisica(page);
  await page.locator(".topic-button", { hasText: "Lentes" }).click();
  await abrirPasso(page, "Questões complementares");
  await page.getByRole("button", { name: "Sortear prática" }).click();
  const tabela = page.locator(".quiz-question", { hasText: "Refração do vidro para o ar" });
  await expect(tabela).toBeVisible();
  await tabela.locator('[data-campo="r0"]').fill("0");
  await tabela.locator('[data-campo="r20"]').fill("30,9");
  await tabela.locator('[data-campo="r40"]').fill("10");
  await tabela.locator('[data-campo="r60"]').fill("reflexao total interna");
  await tabela.getByRole("button", { name: "Verificar resposta" }).click();
  await expect(tabela.locator('[data-campo="r20"]')).toHaveClass(/api-field-correct/);
  await expect(tabela.locator('[data-campo="r60"]')).toHaveClass(/api-field-correct/);
  await expect(tabela.locator('[data-campo="r40"]')).toHaveClass(/api-field-wrong/);
  await expect(tabela.locator(".api-expected")).toContainText("Esperado: 74.62");
});

test("token vencido ou adulterado: a API recusa e o site encerra a sessão com aviso", async ({ page }) => {
  await page.goto("/");
  await cadastrar(page);
  await page.evaluate(() => {
    const s = JSON.parse(sessionStorage.getItem("estuda-sessao"));
    s.token = s.token.slice(0, -4) + "AAAA";
    sessionStorage.setItem("estuda-sessao", JSON.stringify(s));
  });
  await page.reload();
  // Ao abrir, o site pede o progresso; a API recusa o token e a sessão é encerrada com aviso.
  await expect(page.locator("#sessionNotice")).toContainText("Sua sessão terminou");
  await expect(page.getByRole("button", { name: "Entrar" }).first()).toBeVisible();
  expect(await page.evaluate(() => sessionStorage.getItem("estuda-sessao"))).toBeNull();
  await abrirFisica(page);
  await page.locator(".topic-button", { hasText: "Refração da Luz" }).click();
  await abrirPasso(page, "Prática");
  await expect(page.locator(".api-login-card").first()).toContainText("Entre para responder");
});

test("aula sem módulo no site: materiais da API como texto puro e links seguros", async ({ page }) => {
  sql(`INSERT INTO tb_aula (disciplina_id, titulo, descricao, ordem, situacao, publicada_em)
       SELECT d.id, 'Contagem', 'Números até 10.', 1, 'PUBLICADO', now() FROM tb_disciplina d
       JOIN tb_ano_escolar a ON a.id = d.ano_escolar_id JOIN tb_etapa_ensino e ON e.id = a.etapa_ensino_id
       WHERE e.nome = 'Ensino Fundamental' AND a.ordem = 1 AND d.nome = 'Matemática'
       ON CONFLICT DO NOTHING;
     INSERT INTO tb_material_didatico (aula_id, tipo, titulo, conteudo, url, ordem)
       SELECT id, 'REFERENCIA', '<img src=x onerror=alert(1)>Contar', 'Texto <b>sem</b> HTML', 'https://example.org/contagem', 1
       FROM tb_aula WHERE titulo = 'Contagem' ON CONFLICT DO NOTHING;`);
  await page.goto("/");
  await page.getByRole("link", { name: "Explorar os anos" }).click();
  await page.locator('[data-stage-choice="fundamental"]').click();
  await page.locator('.year-card[data-year="ef-1"]').click();
  await page.locator(".subject-item", { hasText: "Matemática" }).click();
  await page.locator(".topic-button", { hasText: "Contagem" }).click();
  const link = page.locator(".lesson-references a");
  await expect(link).toHaveText("<img src=x onerror=alert(1)>Contar");
  await expect(link).toHaveAttribute("rel", "noopener noreferrer");
  await expect(page.locator(".lesson-references img")).toHaveCount(0);
  await expect(page.locator(".api-material-text")).toHaveText("Texto <b>sem</b> HTML");
});

test("questionário: aparece no primeiro login, salva pela API e pode ser atualizado depois (RN-017 a RN-019)", async ({ page }) => {
  await page.goto("/");
  const email = novoEmail("questionario");
  await page.getByRole("button", { name: "Entrar" }).first().click();
  const conta = page.locator("#accountDialog");
  await conta.getByRole("tab", { name: "Criar conta" }).click();
  await conta.getByLabel("Nome").fill("Teste Questionário");
  await conta.locator("#signupForm").getByLabel("E-mail").fill(email);
  await conta.locator("#signupForm").getByLabel(/Senha/).fill(SENHA);
  await conta.getByRole("button", { name: "Criar conta e entrar" }).click();

  const questionario = page.locator("#preferencesDialog");
  await expect(questionario).toBeVisible();
  await questionario.getByRole("button", { name: "Salvar preferências" }).click();
  await expect(questionario.locator(".account-feedback")).toContainText("ENEM");   // obrigatório
  await questionario.getByLabel("Ano escolar").selectOption({ label: "3º ano · Ensino Médio" });
  await questionario.getByLabel("Física").check();
  await questionario.getByLabel("Vídeos").check();
  await questionario.getByLabel("Sim", { exact: true }).check();
  await questionario.getByRole("button", { name: "Salvar preferências" }).click();
  await expect(page.locator("#sessionNotice")).toContainText("Preferências salvas.");
  expect(sql(`SELECT p.situacao || ':' || p.interesse_enem || ':' || d.nome || ':' || m.metodologia
              FROM tb_preferencia_estudo p JOIN tb_usuario u ON u.id = p.usuario_id
              JOIN tb_preferencia_disciplina pd ON pd.usuario_id = p.usuario_id JOIN tb_disciplina d ON d.id = pd.disciplina_id
              JOIN tb_preferencia_metodologia m ON m.usuario_id = p.usuario_id WHERE u.email = '${email}';`))
    .toBe("RESPONDIDO:true:Física:VIDEO");

  // Ao entrar de novo, não pergunta outra vez; "Preferências" abre com as respostas e atualiza.
  await page.getByRole("button", { name: "Sair" }).click();
  await page.getByRole("button", { name: "Entrar" }).first().click();
  await page.locator("#loginForm").getByLabel("E-mail").fill(email);
  await page.locator("#loginForm").getByLabel("Senha").fill(SENHA);
  await page.locator("#loginForm").getByRole("button", { name: "Entrar" }).click();
  await expect(page.locator(".account-name")).toBeVisible();
  await expect(page.locator("#preferencesDialog")).toHaveCount(0);
  await page.getByRole("button", { name: "Preferências" }).click();
  await expect(questionario.getByLabel("Física")).toBeChecked();
  await questionario.getByLabel("Física").uncheck();
  await questionario.getByLabel("Matemática").check();
  await questionario.getByLabel("Não", { exact: true }).check();
  await questionario.getByRole("button", { name: "Salvar preferências" }).click();
  await expect(questionario).toHaveCount(0);
  expect(sql(`SELECT p.interesse_enem || ':' || string_agg(d.nome, ',') FROM tb_preferencia_estudo p
              JOIN tb_usuario u ON u.id = p.usuario_id JOIN tb_preferencia_disciplina pd ON pd.usuario_id = p.usuario_id
              JOIN tb_disciplina d ON d.id = pd.disciplina_id WHERE u.email = '${email}' GROUP BY p.interesse_enem;`))
    .toBe("false:Matemática");
});

test("questionário sem catálogo carregado: não abre, avisa e não apaga as respostas salvas", async ({ page }) => {
  await page.goto("/");
  const email = await cadastrar(page);   // ignora o questionário
  sql(`UPDATE tb_preferencia_estudo p SET situacao = 'RESPONDIDO', interesse_enem = true,
         ano_escolar_id = (SELECT id FROM tb_ano_escolar WHERE nome = '3º ano' LIMIT 1)
       FROM tb_usuario u WHERE u.id = p.usuario_id AND u.email = '${email}';`);
  await page.route("**/api/v1/catalogo/**", (rota) => rota.abort());
  await page.reload();
  await page.getByRole("button", { name: "Preferências" }).click();
  await expect(page.locator("#sessionNotice")).toContainText("O catálogo ainda não carregou");
  await expect(page.locator("#preferencesDialog")).toHaveCount(0);
  expect(sql(`SELECT p.ano_escolar_id IS NOT NULL FROM tb_preferencia_estudo p JOIN tb_usuario u ON u.id = p.usuario_id
              WHERE u.email = '${email}';`)).toBe("t");
  // As falhas de rede provocadas pelo bloqueio acima são esperadas; qualquer outro erro continua reprovando.
  page.errosDoConsole = page.errosDoConsole.filter((e) => !/^Failed to load resource: net::ERR_FAILED$/.test(e));
});
