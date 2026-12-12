/*
 * Cliente da API do Estuda. O endereço vem de config.js; o token fica só na sessão do navegador
 * (sessionStorage: some ao fechar a aba) e vai no cabeçalho Authorization, nunca em cookie ou URL.
 * Todo erro da API chega como {"mensagem"}, pronto para mostrar ao usuário.
 */
(function () {
  const CHAVE_SESSAO = "estuda-sessao";
  const base = String(window.ESTUDA_CONFIG?.api || "").replace(/\/+$/, "");
  const ouvintes = new Set();

  class ErroApi extends Error {
    constructor(status, mensagem) {
      super(mensagem);
      this.status = status;
    }
  }

  function lerSessao() {
    try {
      const sessao = JSON.parse(sessionStorage.getItem(CHAVE_SESSAO) || "null");
      if (sessao && sessao.token && sessao.expiraEm > Date.now()) return sessao;
    } catch (_) { /* Sessão corrompida: trata como visitante. */ }
    sessionStorage.removeItem(CHAVE_SESSAO);
    return null;
  }

  let sessao = lerSessao();

  function definirSessao(nova, motivo) {
    sessao = nova;
    if (nova) sessionStorage.setItem(CHAVE_SESSAO, JSON.stringify(nova));
    else sessionStorage.removeItem(CHAVE_SESSAO);
    ouvintes.forEach((ouvinte) => ouvinte(sessao, motivo));
  }

  async function requisitar(metodo, caminho, corpo, { autenticar = false } = {}) {
    const cabecalhos = { Accept: "application/json" };
    if (corpo !== undefined) cabecalhos["Content-Type"] = "application/json";
    if (autenticar) {
      if (!sessao || sessao.expiraEm <= Date.now()) {
        if (sessao) definirSessao(null, "expirada");
        throw new ErroApi(401, "Entre na sua conta para continuar.");
      }
      cabecalhos.Authorization = `Bearer ${sessao.token}`;
    }
    let resposta;
    try {
      resposta = await fetch(base + caminho, {
        method: metodo,
        headers: cabecalhos,
        body: corpo === undefined ? undefined : JSON.stringify(corpo),
        credentials: "omit",
        cache: "no-store"
      });
    } catch (_) {
      throw new ErroApi(0, "Não foi possível falar com o Estuda. Verifique sua conexão e tente de novo.");
    }
    const dados = resposta.status === 204 ? null : await resposta.json().catch(() => null);
    if (resposta.ok) return dados;
    // Token vencido ou revogado: encerra a sessão e avisa a interface (RN-034).
    if (resposta.status === 401 && autenticar) definirSessao(null, "expirada");
    throw new ErroApi(resposta.status, dados?.mensagem || "Algo deu errado. Tente novamente em instantes.");
  }

  const get = (caminho, opcoes) => requisitar("GET", caminho, undefined, opcoes);
  const post = (caminho, corpo, opcoes) => requisitar("POST", caminho, corpo ?? {}, opcoes);
  const put = (caminho, corpo, opcoes) => requisitar("PUT", caminho, corpo, opcoes);
  const comLogin = { autenticar: true };

  window.EstudaApi = {
    ErroApi,
    sessao: () => sessao,
    aoMudarSessao: (ouvinte) => ouvintes.add(ouvinte),

    async entrar(email, senha) {
      const r = await post("/auth/login", { email, senha });
      definirSessao({
        token: r.token,
        nome: r.nome,
        tipoPerfil: r.tipoPerfil,
        expiraEm: Date.now() + Math.max(0, r.expiraEmSegundos - 30) * 1000
      }, "entrou");
    },
    cadastrar: (nome, email, senha, tipoPerfil) => post("/auth/cadastro", { nome, email, senha, tipoPerfil }),
    sair: () => definirSessao(null, "saiu"),

    etapas: () => get("/catalogo/etapas"),
    anos: (etapaId) => get(`/catalogo/etapas/${etapaId}/anos`),
    disciplinas: (anoId) => get(`/catalogo/anos/${anoId}/disciplinas`),
    aulas: (disciplinaId) => get(`/catalogo/disciplinas/${disciplinaId}/aulas`),
    aula: (aulaId) => get(`/catalogo/aulas/${aulaId}`),

    questoesDaAula: (aulaId) => get(`/aulas/${aulaId}/questoes`, comLogin),
    pratica: (disciplinaId, quantidade) => get(`/disciplinas/${disciplinaId}/pratica?quantidade=${quantidade}`, comLogin),
    verificarAvulsa: (questaoId, resposta) => post(`/questoes/${questaoId}/verificacao`, resposta, comLogin),

    iniciarTentativa: (pedido) => post("/tentativas", pedido, comLogin),
    verificar: (tentativaId, questaoId, resposta) =>
      post(`/tentativas/${tentativaId}/questoes/${questaoId}/verificacao`, resposta, comLogin),
    finalizar: (tentativaId) => post(`/tentativas/${tentativaId}/finalizacao`, undefined, comLogin),

    preferencias: () => get("/preferencias", comLogin),
    salvarPreferencias: (respostas) => put("/preferencias", respostas, comLogin),
    ignorarQuestionario: () => post("/preferencias/ignorar", undefined, comLogin),

    progresso: () => get("/progresso", comLogin),
    progressoDaDisciplina: (disciplinaId) => get(`/progresso/disciplinas/${disciplinaId}`, comLogin)
  };
})();
