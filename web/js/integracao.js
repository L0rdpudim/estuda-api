/*
 * Liga a interface do modelo à API: catálogo, conta, questões com correção no servidor e progresso.
 * Tudo que vem da API entra na página por textContent (nunca innerHTML); o gabarito nunca chega
 * ao navegador antes da verificação (RN-026). A teoria e as simulações continuam nos módulos de cada aula.
 */
(function () {
  const api = window.EstudaApi;
  const LETRAS = "ABCDEFGHIJ";
  const QUANTIDADE_PRATICA = 10;

  let catalogo = { pronto: false, erro: null };
  const aulaDaLicao = {};          // lessonId → { aulaId, disciplinaId }
  const anosDoCatalogo = [];       // escolaridade do questionário: { id, nome, etapa, disciplinas }
  let progressoDasAulas = null;    // aulaId → situação na API (só estudante logado)
  let redesenhar = () => {};

  /* ---------- DOM seguro ---------- */
  function el(tag, props = {}, ...filhos) {
    const no = document.createElement(tag);
    for (const [chave, valor] of Object.entries(props)) {
      if (valor === undefined || valor === null || valor === false) continue;
      if (chave === "class") no.className = valor;
      else if (chave === "text") no.textContent = valor;
      else if (chave.startsWith("on")) no.addEventListener(chave.slice(2), valor);
      else no.setAttribute(chave, valor === true ? "" : valor);
    }
    filhos.flat().forEach((filho) => filho != null && no.append(filho));
    return no;
  }
  // Texto autoral pode usar [[frac:numerador|denominador]]; o resto é texto puro.
  function textoComFracoes(texto) {
    const fragmento = document.createDocumentFragment();
    String(texto ?? "").split(/(\[\[frac:[^|\]]+\|[^\]]+\]\])/g).forEach((parte) => {
      const fracao = parte.match(/^\[\[frac:([^|]+)\|([^\]]+)\]\]$/);
      if (!fracao) { fragmento.append(parte); return; }
      fragmento.append(el("span", { class: "fraction", role: "math", "aria-label": `${fracao[1]} dividido por ${fracao[2]}` },
        el("span", { class: "fraction-numerator", text: fracao[1] }),
        el("span", { class: "fraction-denominator", text: fracao[2] })));
    });
    return fragmento;
  }
  const mensagem = (classe, titulo, texto) =>
    el("div", { class: `answer-feedback visible ${classe}`, role: "status" }, el("strong", { text: titulo }), texto ? el("p", { text: texto }) : null);
  const erro = (e) => mensagem("feedback-incorrect", "Não deu certo.", e.message);
  const carregando = (texto = "Carregando…") => el("p", { class: "api-loading", role: "status", text: texto });

  /* ---------- Catálogo ---------- */
  async function carregarCatalogo(studyData, lessons) {
    const etapas = await api.etapas();
    const porEtapa = await Promise.all(etapas.map(async (etapa) => {
      const anos = await api.anos(etapa.id);
      return Promise.all(anos.map(async (ano) => {
        const disciplinas = await api.disciplinas(ano.id);
        const comAulas = await Promise.all(disciplinas.map(async (d) => ({ d, aulas: await api.aulas(d.id) })));
        return { etapa, ano, comAulas };
      }));
    }));
    for (const { etapa, ano, comAulas } of porEtapa.flat()) {
      const fundamental = /fundamental/i.test(etapa.nome);
      const chaveAno = fundamental ? `ef-${ano.ordem}` : String(ano.ordem);
      anosDoCatalogo.push({ id: ano.id, nome: ano.nome, etapa: etapa.nome, ordem: [etapa.ordem, ano.ordem],
        disciplinas: comAulas.map(({ d }) => ({ id: d.id, nome: d.nome })) });
      studyData[chaveAno] = comAulas.map(({ d, aulas }) => ({
        name: d.nome,
        disciplinaId: d.id,
        topics: aulas.map((aula) => {
          // Aula com módulo de teoria no site usa o módulo; as demais, a página genérica da API.
          const lessonId = aula.chave && lessons[aula.chave] ? aula.chave : `aula-${aula.id}`;
          if (!lessons[lessonId]) {
            lessons[lessonId] = {
              api: true,
              title: aula.titulo,
              subject: d.nome,
              year: `${ano.nome} · ${etapa.nome}`,
              description: aula.descricao || "",
              steps: [
                { id: "conteudo", title: "Conteúdo e materiais", short: "Leia e consulte" },
                { id: "questoes", title: "Questões", short: "Responda e confira" }
              ]
            };
          }
          aulaDaLicao[lessonId] = { aulaId: aula.id, disciplinaId: d.id };
          return { title: aula.titulo, description: aula.descricao, lessonId, aulaId: aula.id };
        })
      }));
    }
  }

  function estadoDoCatalogo() {
    if (!catalogo.erro) return carregando("Carregando o catálogo…");
    return el("div", { class: "empty-state" },
      el("h3", { text: "Não foi possível carregar o catálogo." }),
      el("p", { text: catalogo.erro }),
      el("button", { type: "button", class: "secondary-button", text: "Tentar de novo", onclick: () => location.reload() }));
  }

  /* ---------- Progresso (só estudante logado; RN-035) ---------- */
  async function carregarProgresso() {
    const sessao = api.sessao();
    if (sessao?.tipoPerfil !== "ESTUDANTE") { progressoDasAulas = null; return; }
    try {
      const geral = await api.progresso();
      const detalhes = await Promise.all(geral.disciplinas.map((d) => api.progressoDaDisciplina(d.id)));
      progressoDasAulas = {};
      detalhes.forEach((d) => d.aulas.forEach((aula) => { progressoDasAulas[aula.id] = aula; }));
    } catch (_) {
      progressoDasAulas = null; // Sem progresso, a navegação continua normal.
    }
  }

  function estatisticas(topics) {
    const ids = [...new Set((topics || []).map((t) => t?.aulaId).filter(Boolean))];
    if (!progressoDasAulas || ids.length === 0) return { hasLessons: false, percentage: 0 };
    const concluidas = ids.filter((id) => progressoDasAulas[id]?.situacao === "CONCLUIDA").length;
    return {
      hasLessons: true,
      percentage: Math.round((concluidas / ids.length) * 100),
      completedLessons: concluidas,
      totalLessons: ids.length
    };
  }

  /* ---------- Conta ---------- */
  const dialogo = () => document.getElementById("accountDialog");

  function abrirConta(aba = "entrar") {
    const d = dialogo();
    mostrarAba(aba);
    d.querySelectorAll(".account-feedback").forEach((f) => f.replaceChildren());
    if (!d.open) d.showModal();
    d.querySelector(`#${aba === "entrar" ? "loginEmail" : "signupName"}`).focus();
  }
  function mostrarAba(aba) {
    const d = dialogo();
    d.querySelectorAll("[data-account-tab]").forEach((b) => b.setAttribute("aria-selected", String(b.dataset.accountTab === aba)));
    d.querySelector("#loginForm").hidden = aba !== "entrar";
    d.querySelector("#signupForm").hidden = aba !== "cadastrar";
  }

  async function enviarFormulario(form, acao) {
    const retorno = form.querySelector(".account-feedback");
    const botao = form.querySelector("button[type=submit]");
    botao.disabled = true;
    retorno.replaceChildren(carregando("Enviando…"));
    try {
      await acao(new FormData(form));
      retorno.replaceChildren();
    } catch (e) {
      retorno.replaceChildren(erro(e));
    } finally {
      botao.disabled = false;
    }
  }

  function ligarConta() {
    const d = dialogo();
    d.querySelectorAll("[data-account-tab]").forEach((b) => b.addEventListener("click", () => mostrarAba(b.dataset.accountTab)));
    d.querySelector(".account-close").addEventListener("click", () => d.close());
    const login = d.querySelector("#loginForm");
    login.addEventListener("submit", (ev) => {
      ev.preventDefault();
      enviarFormulario(login, async (dados) => {
        await api.entrar(dados.get("email"), dados.get("senha"));
        login.reset();
        d.close();
      });
    });
    const cadastro = d.querySelector("#signupForm");
    cadastro.addEventListener("submit", (ev) => {
      ev.preventDefault();
      enviarFormulario(cadastro, async (dados) => {
        await api.cadastrar(dados.get("nome"), dados.get("email"), dados.get("senha"), dados.get("tipoPerfil"));
        await api.entrar(dados.get("email"), dados.get("senha"));
        cadastro.reset();
        d.close();
      });
    });
  }

  function desenharConta() {
    const area = document.getElementById("accountArea");
    const sessao = api.sessao();
    if (!sessao) {
      area.replaceChildren(el("button", { type: "button", class: "account-button", text: "Entrar", onclick: () => abrirConta("entrar") }));
      return;
    }
    const perfil = sessao.tipoPerfil === "PROFESSOR" ? "Professor" : "Estudante";
    area.replaceChildren(
      el("span", { class: "account-name" }, el("strong", { text: sessao.nome }), el("small", { text: perfil })),
      sessao.tipoPerfil === "ESTUDANTE"
        ? el("button", { type: "button", class: "account-button", text: "Preferências", onclick: () => abrirQuestionario() })
        : null,
      el("button", { type: "button", class: "account-button", text: "Sair", onclick: () => api.sair() }));
  }

  /* ---------- Questionário de personalização (#017, RN-017 a RN-019) ---------- */
  const METODOLOGIAS = [["TEXTO", "Textos"], ["VIDEO", "Vídeos"], ["ATIVIDADES_PRATICAS", "Atividades práticas"]];

  // primeiroAcesso: aberto logo após o login; "Agora não" registra que o estudante ignorou (RN-018).
  async function abrirQuestionario(primeiroAcesso = false) {
    // Sem o catálogo não há anos para escolher: salvar assim apagaria o ano já respondido.
    if (!catalogo.pronto) {
      if (!primeiroAcesso) avisar("O catálogo ainda não carregou. Tente abrir as preferências em instantes.");
      return;
    }
    let atual;
    try {
      atual = await api.preferencias();
    } catch (e) {
      if (!primeiroAcesso) avisar(e.message);
      return;
    }
    if (primeiroAcesso && atual.situacao !== "PENDENTE") return;
    document.getElementById("preferencesDialog")?.remove();

    const anos = [...anosDoCatalogo].sort((a, b) => a.ordem[0] - b.ordem[0] || a.ordem[1] - b.ordem[1]);
    // Ano salvo que não está no catálogo carregado continua escolhível (com as disciplinas salvas).
    if (atual.anoEscolar && !anos.some((a) => a.id === atual.anoEscolar.id)) {
      anos.push({ id: atual.anoEscolar.id, nome: atual.anoEscolar.nome, etapa: atual.anoEscolar.etapa, disciplinas: atual.disciplinas || [] });
    }
    const selecaoAno = el("select", { name: "ano" }, el("option", { value: "", text: "Prefiro não informar" }),
      anos.map((a) => el("option", { value: String(a.id), text: `${a.nome} · ${a.etapa}` })));
    selecaoAno.value = atual.anoEscolar ? String(atual.anoEscolar.id) : "";
    const marcadas = new Set((atual.disciplinas || []).map((d) => d.id));
    const disciplinas = el("div", { class: "preferences-options" });
    const desenharDisciplinas = () => {
      const ano = anos.find((a) => String(a.id) === selecaoAno.value);
      disciplinas.replaceChildren(...(ano?.disciplinas.length
        ? ano.disciplinas.map((d) => el("label", {}, el("input", { type: "checkbox", name: "disciplina", value: String(d.id), checked: marcadas.has(d.id) }), el("span", { text: d.nome })))
        : [el("small", { class: "muted-intro", text: ano ? "Este ano ainda não tem disciplinas." : "Escolha o ano para ver as disciplinas." })]));
    };
    selecaoAno.addEventListener("change", () => { marcadas.clear(); desenharDisciplinas(); });
    desenharDisciplinas();
    const metodologias = el("div", { class: "preferences-options" }, METODOLOGIAS.map(([valor, rotulo]) =>
      el("label", {}, el("input", { type: "checkbox", name: "metodologia", value: valor, checked: (atual.metodologias || []).includes(valor) }), el("span", { text: rotulo }))));
    const enem = el("div", { class: "preferences-options" }, [["true", "Sim"], ["false", "Não"]].map(([valor, rotulo]) =>
      el("label", {}, el("input", { type: "radio", name: "enem", value: valor, required: true, checked: atual.interesseEnem === (valor === "true") }), el("span", { text: rotulo }))));
    const retorno = el("div", { class: "account-feedback", "aria-live": "polite" });
    const salvar = el("button", { type: "submit", class: "primary-button", text: "Salvar preferências" });
    const depois = el("button", { type: "button", class: "secondary-button", text: primeiroAcesso ? "Agora não" : "Fechar" });

    const form = el("form", { class: "account-form", novalidate: true },
      el("p", { class: "muted-intro", text: "Opcional: ajuda o Estuda a sugerir conteúdos para você. Dá para mudar quando quiser em “Preferências”." }),
      el("label", {}, el("span", { text: "Ano escolar" }), selecaoAno),
      el("fieldset", { class: "account-profile preferences-group" }, el("legend", { text: "Disciplinas de interesse" }), disciplinas),
      el("fieldset", { class: "account-profile preferences-group" }, el("legend", { text: "Como você prefere estudar?" }), metodologias),
      el("fieldset", { class: "account-profile preferences-group" }, el("legend", { text: "Quer praticar com questões do ENEM?" }), enem),
      retorno, el("div", { class: "quiz-actions" }, salvar, depois));
    const dialogo = el("dialog", { class: "account-dialog", id: "preferencesDialog", "aria-labelledby": "preferencesTitle" },
      el("div", { class: "account-dialog-head" }, el("h2", { id: "preferencesTitle", text: "Suas preferências de estudo" })), form);
    document.body.append(dialogo);

    form.addEventListener("submit", async (ev) => {
      ev.preventDefault();
      const interesse = form.querySelector('input[name="enem"]:checked');
      if (!interesse) { retorno.replaceChildren(mensagem("feedback-incorrect", "Responda se quer praticar com o ENEM.")); return; }
      salvar.disabled = true;
      retorno.replaceChildren(carregando("Salvando…"));
      try {
        await api.salvarPreferencias({
          anoEscolarId: selecaoAno.value ? Number(selecaoAno.value) : null,
          disciplinaIds: [...form.querySelectorAll('input[name="disciplina"]:checked')].map((i) => Number(i.value)),
          metodologias: [...form.querySelectorAll('input[name="metodologia"]:checked')].map((i) => i.value),
          interesseEnem: interesse.value === "true"
        });
        dialogo.close();
        avisar("Preferências salvas.", true);
      } catch (e) {
        salvar.disabled = false;
        retorno.replaceChildren(erro(e));
      }
    });
    depois.addEventListener("click", async () => {
      if (primeiroAcesso) {
        try { await api.ignorarQuestionario(); } catch (_) { /* Ignorar nunca bloqueia o uso (RN-018). */ }
      }
      dialogo.close();
    });
    dialogo.addEventListener("close", () => dialogo.remove());
    dialogo.showModal();
  }

  function avisar(texto, sucesso = false) {
    const aviso = document.getElementById("sessionNotice");
    aviso.classList.toggle("session-notice-ok", sucesso);
    aviso.replaceChildren(el("span", { text: texto }),
      el("button", { type: "button", class: "session-notice-close", "aria-label": "Fechar aviso", text: "×", onclick: () => { aviso.hidden = true; } }));
    aviso.hidden = false;
  }

  /* ---------- Questões ---------- */
  // Campos de resposta de cada formato; ler() devolve o corpo da verificação.
  function campoDaQuestao(q, nome) {
    const estrutura = q.estrutura || {};
    const radio = (valor, rotulo) => el("label", { class: "quiz-option" },
      el("input", { type: "radio", name: nome, value: valor }), el("span", {}, textoComFracoes(rotulo)));

    if (q.formato === "MULTIPLA_ESCOLHA") {
      const caixa = el("div", { class: "quiz-options" }, (estrutura.alternativas || []).map((alt, i) => radio(LETRAS[i], `${LETRAS[i]}. ${alt}`)));
      return { caixa, ler: () => ({ alternativa: caixa.querySelector("input:checked")?.value }) };
    }
    if (q.formato === "VERDADEIRO_FALSO") {
      const caixa = el("div", { class: "quiz-options" }, radio("true", "Verdadeiro"), radio("false", "Falso"));
      return { caixa, ler: () => { const v = caixa.querySelector("input:checked")?.value; return { resposta: v === undefined ? undefined : v === "true" }; } };
    }
    if (q.formato === "TABELA") {
      const tabela = el("table", { class: "api-table" },
        el("thead", {}, el("tr", {}, (estrutura.cabecalho || []).map((c) => el("th", { scope: "col", text: c })))),
        el("tbody", {}, (estrutura.linhas || []).map((linha) => el("tr", {}, linha.map((celula) => el("td", {},
          celula.campo
            ? el("input", { type: "text", name: celula.campo, "data-campo": celula.campo, inputmode: celula.tipo === "NUMERO" ? "decimal" : "text", maxlength: "100", autocomplete: "off", "aria-label": celula.campo })
            : textoComFracoes(celula.texto)))))));
      const caixa = el("div", { class: "api-table-wrap" }, tabela);
      return {
        caixa,
        ler: () => ({ campos: Object.fromEntries([...caixa.querySelectorAll("[data-campo]")].map((i) => [i.dataset.campo, i.value])) })
      };
    }
    if (estrutura.componente === "DESLIZANTE") {
      const saida = el("output", { class: "api-slider-value" });
      const faixa = el("input", { type: "range", min: estrutura.minimo, max: estrutura.maximo, step: estrutura.passo, "data-campo": "valor", "aria-label": estrutura.rotulo });
      const mostrar = () => { saida.textContent = `${faixa.value}${estrutura.unidade || ""}`; };
      faixa.addEventListener("input", mostrar);
      mostrar();
      const caixa = el("label", { class: "control-label" }, el("span", { text: estrutura.rotulo }), faixa, saida);
      return { caixa, ler: () => ({ campos: { valor: faixa.value } }) };
    }
    if (estrutura.componente === "SELECAO_MULTIPLA") {
      const caixa = el("div", { class: "quiz-options" }, (estrutura.opcoes || []).map((op, i) => el("label", { class: "quiz-option" },
        el("input", { type: "checkbox", value: String(i + 1) }), el("span", {}, textoComFracoes(op)))));
      return { caixa, ler: () => ({ opcoesMarcadas: [...caixa.querySelectorAll("input:checked")].map((i) => Number(i.value)) }) };
    }
    return { caixa: el("p", { class: "muted-intro", text: "Este formato de questão ainda não está disponível no site." }), ler: () => ({}) };
  }

  function respostaCerta(q, gabarito) {
    if (!gabarito) return null;
    if ("alternativa" in gabarito) return `Resposta correta: ${gabarito.alternativa}`;
    if ("resposta" in gabarito) return `Resposta correta: ${gabarito.resposta ? "Verdadeiro" : "Falso"}`;
    if ("corretas" in gabarito) return `Opções corretas: ${gabarito.corretas.join(", ")}`;
    return null;
  }

  function cartaoDaQuestao(q, numero, verificar) {
    const nome = `api-q-${q.id}-${Math.random().toString(36).slice(2)}`;
    const { caixa, ler } = campoDaQuestao(q, nome);
    const retorno = el("div", { class: "api-question-feedback", "aria-live": "polite" });
    const botao = el("button", { type: "button", class: "secondary-button", text: "Verificar resposta" });
    const cartao = el("fieldset", { class: "quiz-question", "data-questao": q.id },
      el("legend", {}, el("span", { class: "question-number", text: String(numero) }), el("span", {}, textoComFracoes(q.enunciado))),
      q.provaEnemId ? el("p", { class: "muted-intro", text: `ENEM · questão ${q.numero}` }) : null,
      caixa, el("div", { class: "quiz-actions" }, botao), retorno);

    botao.addEventListener("click", async () => {
      botao.disabled = true;
      retorno.replaceChildren(carregando("Corrigindo…"));
      try {
        const r = await verificar(q, ler());
        cartao.dataset.verificada = "true";
        caixa.querySelectorAll("input").forEach((i) => { i.disabled = true; });
        // Campos de tabela/deslizante: marca cada um e mostra o valor esperado (D5).
        Object.entries(r.campos || {}).forEach(([campo, certo]) => {
          const entrada = caixa.querySelector(`[data-campo="${CSS.escape(campo)}"]`);
          if (!entrada) return;
          entrada.classList.add(certo ? "api-field-correct" : "api-field-wrong");
          if (!certo && r.gabarito?.[campo] !== undefined) {
            entrada.insertAdjacentElement("afterend", el("small", { class: "api-expected", text: `Esperado: ${r.gabarito[campo]}` }));
          }
        });
        if (r.correta) window.playCorrectSound?.();
        const box = el("div", { class: `quiz-explanation visible ${r.correta ? "feedback-correct" : "feedback-incorrect"}` },
          el("strong", { text: r.correta ? "Resposta correta!" : (respostaCerta(q, r.gabarito) || `Você acertou ${r.acertos} de ${r.total} itens.`) }),
          r.explicacao ? el("p", {}, textoComFracoes(r.explicacao)) : null);
        retorno.replaceChildren(box);
      } catch (e) {
        botao.disabled = false;
        retorno.replaceChildren(erro(e));
      }
    });
    return cartao;
  }

  function listaDeQuestoes(questoes, verificar) {
    if (!questoes.length) return el("p", { class: "muted-intro", text: "Ainda não há questões publicadas aqui." });
    return el("div", { class: "final-quiz" }, questoes.map((q, i) => cartaoDaQuestao(q, i + 1, verificar)));
  }

  function convite(modo) {
    return el("div", { class: "note-card api-login-card" },
      el("strong", { text: "Entre para responder" }),
      el("p", { text: modo === "pratica"
        ? "A prática sorteia exercícios e a correção é feita pelo Estuda. Toda a teoria continua aberta para leitura."
        : "Com a conta de estudante, suas respostas são corrigidas pelo Estuda e o seu progresso fica salvo. Toda a teoria continua aberta para leitura." }),
      el("div", { class: "quiz-actions" },
        el("button", { type: "button", class: "primary-button", text: "Entrar", onclick: () => abrirConta("entrar") }),
        el("button", { type: "button", class: "secondary-button", text: "Criar conta", onclick: () => abrirConta("cadastrar") })));
  }

  // Estudante: tentativa registrada (RN-027); a nota sai ao finalizar e alimenta o progresso.
  function areaDoEstudante(area, modo, aula) {
    const iniciar = el("button", { type: "button", class: "primary-button", text: modo === "aula" ? "Começar as questões" : "Sortear prática" });
    area.replaceChildren(el("div", { class: "quiz-actions" }, iniciar));
    iniciar.addEventListener("click", async () => {
      area.replaceChildren(carregando("Preparando as questões…"));
      try {
        const pedido = modo === "aula"
          ? { tipo: "AULA", aulaId: aula.aulaId }
          : { tipo: "PRATICA", disciplinaId: aula.disciplinaId, quantidade: QUANTIDADE_PRATICA };
        const tentativa = await api.iniciarTentativa(pedido);
        const resultado = el("div", { class: "api-attempt-result", "aria-live": "polite" });
        const finalizar = el("button", { type: "button", class: "primary-button", text: "Finalizar e ver resultado" });
        const lista = listaDeQuestoes(tentativa.questoes, (q, resposta) => api.verificar(tentativa.id, q.id, resposta));
        finalizar.addEventListener("click", async () => {
          const faltam = lista.querySelectorAll(".quiz-question:not([data-verificada])").length;
          if (faltam && !finalizar.dataset.confirmar) {
            finalizar.dataset.confirmar = "1";
            finalizar.textContent = "Finalizar mesmo assim";
            resultado.replaceChildren(mensagem("feedback-review", `Faltam ${faltam} questões.`, "Questões não verificadas contam como erradas."));
            return;
          }
          finalizar.disabled = true;
          resultado.replaceChildren(carregando("Calculando o resultado…"));
          try {
            const r = await api.finalizar(tentativa.id);
            lista.querySelectorAll("button").forEach((b) => { b.disabled = true; });
            const nota = Math.round(Number(r.nota) * 100);
            resultado.replaceChildren(
              el("div", { class: "quiz-result visible feedback-correct" },
                el("div", { class: "quiz-score" }, el("strong", { text: `${r.acertos}/${r.total}` }), el("span", { text: `${nota}% de acerto` })),
                el("p", { text: "Resultado salvo no seu histórico e no seu progresso." })),
              el("button", { type: "button", class: "secondary-button", text: modo === "aula" ? "Refazer as questões" : "Nova prática", onclick: () => areaDoEstudante(area, modo, aula) }));
            await carregarProgresso();
            window.refreshYearCardProgress?.();
          } catch (e) {
            finalizar.disabled = false;
            resultado.replaceChildren(erro(e));
          }
        });
        area.replaceChildren(lista, el("div", { class: "quiz-actions" }, finalizar), resultado);
      } catch (e) {
        area.replaceChildren(erro(e), el("div", { class: "quiz-actions" },
          el("button", { type: "button", class: "secondary-button", text: "Tentar de novo", onclick: () => areaDoEstudante(area, modo, aula) })));
      }
    });
  }

  // Professor: confere as questões sem registrar tentativa (RN-039).
  async function areaDoProfessor(area, modo, aula) {
    area.replaceChildren(carregando());
    try {
      const questoes = modo === "aula" ? await api.questoesDaAula(aula.aulaId) : await api.pratica(aula.disciplinaId, QUANTIDADE_PRATICA);
      area.replaceChildren(
        el("p", { class: "muted-intro", text: "Modo professor: as verificações não são registradas." }),
        listaDeQuestoes(questoes, (q, resposta) => api.verificarAvulsa(q.id, resposta)));
    } catch (e) {
      area.replaceChildren(erro(e));
    }
  }

  async function materiais(area, aula) {
    area.replaceChildren(carregando());
    try {
      const dados = await api.aula(aula.aulaId);
      const itens = (dados.materiais || []).map((m) => {
        const link = /^https?:\/\//i.test(m.url || "")
          ? el("a", { href: m.url, target: "_blank", rel: "noopener noreferrer", text: m.titulo })
          : el("strong", { text: m.titulo });
        return el("li", {}, link, m.conteudo ? el("span", { class: "api-material-text", text: m.conteudo }) : null);
      });
      area.replaceChildren(
        dados.descricao ? el("p", { class: "lead-text", text: dados.descricao }) : el("span"),
        itens.length ? el("section", { class: "lesson-references" }, el("h4", { text: "Materiais da aula" }), el("ul", {}, itens))
          : el("p", { class: "muted-intro", text: "Esta aula ainda não tem materiais." }));
    } catch (e) {
      area.replaceChildren(erro(e));
    }
  }

  function montar(container, lessonId) {
    const aula = aulaDaLicao[lessonId];
    container.querySelectorAll("[data-api-quiz]").forEach((area) => {
      if (!aula) { area.replaceChildren(mensagem("feedback-review", "Aula indisponível no momento.")); return; }
      const modo = area.dataset.apiQuiz;
      if (modo === "conteudo") { materiais(area, aula); return; }
      const sessao = api.sessao();
      if (!sessao) area.replaceChildren(convite(modo));
      else if (sessao.tipoPerfil === "ESTUDANTE") areaDoEstudante(area, modo, aula);
      else areaDoProfessor(area, modo, aula);
    });
  }

  function conteudoGenerico(passo) {
    return passo === 0
      ? '<div class="api-quiz" data-api-quiz="conteudo"></div>'
      : '<p class="lead-text">Responda e verifique cada questão. A correção e a explicação vêm do Estuda.</p><div class="api-quiz" data-api-quiz="aula"></div>';
  }

  /* ---------- Início ---------- */
  async function iniciar(studyData, lessons, aoAtualizar) {
    redesenhar = aoAtualizar;
    ligarConta();
    desenharConta();
    api.aoMudarSessao(async (_, motivo) => {
      desenharConta();
      if (motivo === "expirada") avisar("Sua sessão terminou. Entre novamente para continuar respondendo.");
      await carregarProgresso();
      redesenhar();
      if (motivo === "entrou" && api.sessao()?.tipoPerfil === "ESTUDANTE") abrirQuestionario(true);
    });
    try {
      await Promise.all([carregarCatalogo(studyData, lessons), carregarProgresso()]);
      catalogo = { pronto: true, erro: null };
    } catch (e) {
      catalogo = { pronto: false, erro: e.message };
    }
    redesenhar();
  }

  window.Estuda = {
    iniciar,
    montar,
    conteudoGenerico,
    estatisticas,
    estadoDoCatalogo,
    catalogoPronto: () => catalogo.pronto
  };
})();
