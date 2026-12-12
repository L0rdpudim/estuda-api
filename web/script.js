// Conteúdo e atividades do Estuda. A interface da aula é reutilizável para novos assuntos.
// Catálogo (etapas, anos, matérias e aulas) vem da API: integracao.js preenche ao abrir o site.
const studyData = {};

const lessons = {
  "refracao-da-luz": {
    title: "Refração da Luz",
    subject: "Física",
    year: "3º ano",
    description: "Entenda como a luz se comporta ao passar de um meio para outro, explore as leis da refração e pratique com atividades interativas.",
    steps: [
      { id: "definicao", title: "Definição e descoberta", short: "Observe o fenômeno" },
      { id: "conceitos", title: "Conceitos fundamentais e índice de refração", short: "Velocidade e índice" },
      { id: "leis", title: "As leis da refração", short: "Entenda e experimente" },
      { id: "angulo-limite", title: "Ângulo limite e Reflexão total", short: "Explore o limite" },
      { id: "exemplos", title: "Exemplos resolvidos", short: "Veja os cálculos" },
      { id: "pratica", title: "Prática", short: "Teste o que aprendeu" },
      { id: "questoes-enem", title: "Questões do ENEM", short: "Prática complementar", trackProgress: false },
      { id: "referencias", title: "Referências e fontes", short: "Provas oficiais e leituras", trackProgress: false }
    ]
  },
  "alfabeto-e-letras": {
    title: "Alfabeto e Letras",
    subject: "Língua Portuguesa",
    year: "1º ano do Ensino Fundamental",
    description: "Letras, sons, vogais, consoantes e ordem alfabética.",
    steps: [
      { id: "conhecer-letras", title: "Vamos conhecer as letras", short: "Toque e escute cada letra" },
      { id: "vogais", title: "As vogais", short: "A, E, I, O, U" },
      { id: "consoantes", title: "As consoantes", short: "Letras e sons iniciais" },
      { id: "ordem-alfabetica", title: "Ordem alfabética", short: "Organize as letras" },
      { id: "brincar-praticar", title: "Vamos brincar e praticar", short: "Ouça e escolha" }
    ]
  }
};

// A aula de Lentes é carregada a partir de um módulo de conteúdo separado.
if (window.LENSES_LESSON) Object.assign(lessons, window.LENSES_LESSON);


const enemQuestions = [
  {
    year: "2014",
    exam: "Aplicação regular · questão 68",
    topic: "Índice relativo e direção do raio",
    prompt: "Uma proposta para verificar a qualidade da gasolina usa a refração. Para a gasolina não adulterada, a razão sen(i)/sen(r) é 1,4. Mantendo o mesmo ângulo de incidência, um teste mede 1,9. O que acontece com o raio refratado?",
    options: [
      "O raio se afasta da normal, aumentando o ângulo de refração.",
      "O raio se aproxima da normal, diminuindo o ângulo de refração.",
      "A luz sofre necessariamente reflexão total interna.",
      "O raio passa a seguir exatamente pela superfície de separação.",
      "O raio mantém o mesmo ângulo de refração, pois a incidência não mudou."
    ],
    correct: 1,
    originalAnswer: "E",
    explanation: "Como o ângulo de incidência é fixo, o aumento da razão sen(i)/sen(r) significa que sen(r) diminuiu. Portanto, o ângulo de refração diminui e o raio se aproxima da normal.",
    source: "INEP — ENEM 2014, aplicação regular."
  },
  {
    year: "2014",
    exam: "PPL / segunda aplicação · questão 60",
    topic: "Índices próximos e transparência",
    prompt: "Uma folha de papel é formada por fibras transparentes, mas os espaços entre elas contêm ar. Quando se despeja glicerina sobre a folha, ela passa a deixar a luz atravessar de modo mais organizado e fica translúcida. Qual mudança explica melhor esse efeito?",
    options: [
      "A luz passa a ser mais absorvida pelas fibras.",
      "A luz passa a sofrer mais reflexões em cada fibra.",
      "A luz é menos refratada nas interfaces entre os materiais.",
      "A luz deixa de ser transmitida pelo papel.",
      "A luz sofre uma separação maior em todas as cores."
    ],
    correct: 2,
    originalAnswer: "D",
    explanation: "A glicerina ocupa os espaços que continham ar e tem índice de refração muito próximo ao da celulose. Como a diferença entre os índices fica menor, a luz sofre menos desvios repetidos e atravessa o papel com mais facilidade. O gabarito é a alternativa C desta versão adaptada; na prova original, corresponde à alternativa D.",
    source: "INEP — ENEM PPL 2014, questão 60."
  },
  {
    year: "2015",
    exam: "Aplicação regular · questão sobre miragem",
    topic: "Refração em camadas de ar",
    prompt: "Uma miragem atmosférica pode fazer o horizonte parecer uma superfície de água. A luz atravessa camadas de ar com temperaturas diferentes, que apresentam propriedades ópticas ligeiramente distintas. Qual fenômeno explica o desvio da luz?",
    options: [
      "Reflexão difusa em uma parede de água real.",
      "Refração ao atravessar camadas de ar diferentes.",
      "Difração ao contornar uma grande barreira sólida.",
      "Polarização produzida pela luz solar.",
      "Dispersão da luz branca em um prisma de vidro."
    ],
    correct: 1,
    originalAnswer: "B",
    explanation: "As camadas de ar em temperaturas diferentes podem ter índices de refração diferentes. A luz muda gradualmente de direção ao atravessá-las, produzindo a imagem aparente que caracteriza a miragem.",
    source: "INEP — ENEM 2015, questão sobre Fata Morgana/miragem."
  },
  {
    year: "2018",
    exam: "Aplicação regular · questão 128, caderno amarelo ampliado",
    topic: "Prisma e dispersão da luz",
    prompt: "Um prisma recebe um feixe composto por luz vermelha, verde e azul. O índice de refração do material aumenta com a frequência da luz. Depois de atravessar o prisma e refletir em um espelho, as cores chegam a diferentes alturas de uma tela. Qual ordem aparece de baixo para cima?",
    options: [
      "Vermelha, verde e azul.",
      "Verde, vermelha e azul.",
      "Azul, verde e vermelha.",
      "Verde, azul e vermelha.",
      "Azul, vermelha e verde."
    ],
    correct: 0,
    originalAnswer: "A",
    explanation: "A luz azul tem frequência maior que a verde e a vermelha. Como o índice aumenta com a frequência, a azul sofre maior desvio no prisma e a vermelha, menor. Considerando também o percurso até a tela e a reflexão no espelho, a ordem pedida no enunciado é vermelha, verde e azul.",
    source: "INEP — ENEM 2018, questão 128 no caderno 5 amarelo ampliado."
  },
  {
    year: "2022",
    exam: "Reaplicação/PPL · questão 121",
    topic: "Refração em uma lâmina de faces paralelas",
    prompt: "Um feixe de laser atravessa obliquamente uma janela de vidro, cujo índice de refração é maior que o do ar. As faces da janela são paralelas. Como deve ser descrito o trajeto do feixe?",
    options: [
      "Ao entrar, aproxima-se da normal; ao sair, afasta-se dela e emerge paralelo ao feixe incidente, mas deslocado lateralmente.",
      "Ao entrar no vidro, afasta-se da normal; ao sair, aproxima-se dela e muda permanentemente sua direção.",
      "Atravessa o vidro sem mudar de direção nem sofrer deslocamento lateral.",
      "Sofre reflexão total interna assim que atinge a primeira face.",
      "Ao sair do vidro, emerge sempre perpendicular à superfície."
    ],
    correct: 0,
    originalAnswer: "A",
    explanation: "Ao entrar do ar no vidro, a luz passa para um meio de maior índice e se aproxima da normal. Ao sair para o ar, afasta-se da normal. Como as faces são paralelas e o meio externo é o mesmo dos dois lados, o raio que emerge fica paralelo ao incidente, mas pode apresentar deslocamento lateral.",
    source: "INEP — ENEM 2022, reaplicação/PPL, questão 121."
  },
  {
    year: "2022",
    exam: "Reaplicação/PPL · questão 110",
    topic: "Reflexão total em fibras ópticas",
    prompt: "Uma fibra óptica tem um núcleo interno de índice n₁ e uma camada externa de índice n₂. Para manter a luz guiada no núcleo por reflexão total interna, qual condição deve ser garantida no limite da refração?",
    options: [
      "Ângulo refratado de 45° e n₂ menor que n₁.",
      "Ângulo refratado de 0° e n₂ maior que n₁.",
      "Ângulo refratado de 0° e n₂ menor que n₁.",
      "Ângulo refratado de 90° e n₂ maior que n₁.",
      "Ângulo refratado de 90° e n₂ menor que n₁."
    ],
    correct: 4,
    originalAnswer: "E",
    explanation: "No ângulo limite, o raio refratado faz 90° com a normal. Para haver reflexão total interna na interface, a luz deve estar no núcleo de maior índice e tentar passar para a camada externa de menor índice; portanto, n₁ > n₂.",
    source: "INEP — ENEM 2022, reaplicação/PPL, questão 110."
  }
];

const html = document.documentElement;
const themeToggle = document.getElementById("themeToggle");
const themeLabel = document.getElementById("themeLabel");
const themeIcon = document.getElementById("themeIcon");
const yearGrid = document.getElementById("yearGrid");
const stageChooser = document.getElementById("stageChooser");
const yearGroups = document.getElementById("yearGroups");
const fundamentalGroup = document.getElementById("fundamentalGroup");
const highSchoolGroup = document.getElementById("highSchoolGroup");
const yearsKicker = document.getElementById("yearsKicker");
const yearsTitle = document.getElementById("yearsTitle");
const backToStages = document.getElementById("backToStages");
const yearDetail = document.getElementById("yearDetail");
const detailTitle = document.getElementById("detailTitle");
const breadcrumbYear = document.getElementById("breadcrumbYear");
const subjectArea = document.getElementById("subjectArea");
const backToYears = document.getElementById("backToYears");
const homeNav = document.getElementById("homeNav");
const yearsNav = document.getElementById("yearsNav");
const brandHome = document.getElementById("brandHome");

let currentYear = "1";
let selectedStage = null;
let currentSubjectIndex = null;
let currentTopicId = null;
let currentLessonStep = 0;
let enemQuestionOrder = [];
function prepareLessonStep(index) {
  const step = lessons[currentTopicId]?.steps[index];
  if (step?.kind === "enem" || (currentTopicId === "refracao-da-luz" && index === 6)) randomizeEnemQuestionOrder();
}
function shuffleValues(values) {
  const result = [...values];
  for (let i = result.length - 1; i > 0; i -= 1) {
    const j = Math.floor(Math.random() * (i + 1));
    [result[i], result[j]] = [result[j], result[i]];
  }
  return result;
}
function randomizeEnemQuestionOrder() {
  enemQuestionOrder = shuffleValues(enemQuestions.map((_, index) => index));
}
let sidebarCollapsed = false;
let mobileSidebarOpen = false;
let subjectNotice = null;
let lessonProgress = loadProgress();
const LESSON_VERSION = 2;

function loadProgress() {
  try {
    const saved = JSON.parse(localStorage.getItem("estuda-lesson-progress") || "{}");
    return saved && typeof saved === "object" ? saved : {};
  } catch (_) {
    return {};
  }
}
function saveProgress() {
  try { localStorage.setItem("estuda-lesson-progress", JSON.stringify(lessonProgress)); } catch (_) { /* O site funciona mesmo sem armazenamento local. */ }
}
const yearWords = ["Primeiro", "Segundo", "Terceiro", "Quarto", "Quinto", "Sexto", "Sétimo", "Oitavo", "Nono"];
function getYearNumber(yearKey) {
  const key = String(yearKey);
  return key.startsWith("ef-") ? key.slice(3) : key;
}
function getYearLevel(yearKey) {
  return String(yearKey).startsWith("ef-") ? "Ensino Fundamental" : "Ensino Médio";
}
function getYearDisplayName(yearKey, includeLevel = false) {
  const number = getYearNumber(yearKey);
  const label = `${number}º ano`;
  return includeLevel ? `${label} · ${getYearLevel(yearKey)}` : label;
}
function makeYearCard(yearKey, number, level, featured = false) {
  const card = document.createElement("button");
  card.type = "button";
  card.className = `year-card${featured ? " featured" : ""}`;
  card.dataset.year = String(yearKey);
  card.dataset.level = level;
  card.setAttribute("aria-label", `Abrir ${yearWords[number - 1]} ano do ${level}`);
  const numberElement = document.createElement("span");
  numberElement.className = "year-number";
  numberElement.innerHTML = `${number}<span>º</span>`;
  const name = document.createElement("span");
  name.className = "year-name";
  name.textContent = `${yearWords[number - 1]} ano`;
  const levelName = document.createElement("span");
  levelName.className = "year-level";
  levelName.textContent = level;
  card.append(numberElement, name, levelName);
  return card;
}
function renderYearCards() {
  const fundamentalGrid = document.getElementById("fundamentalGrid");
  const highSchoolGrid = document.getElementById("highSchoolGrid");
  if (!fundamentalGrid || !highSchoolGrid) return;
  const fundamentalCards = document.createDocumentFragment();
  for (let number = 1; number <= 9; number += 1) {
    fundamentalCards.appendChild(makeYearCard(`ef-${number}`, number, "Ensino Fundamental", number === 1));
  }
  const highSchoolCards = document.createDocumentFragment();
  for (let number = 1; number <= 3; number += 1) {
    highSchoolCards.appendChild(makeYearCard(String(number), number, "Ensino Médio", number === 3));
  }
  fundamentalGrid.replaceChildren(fundamentalCards);
  highSchoolGrid.replaceChildren(highSchoolCards);
  showStageChooser();
}

function showStageChooser() {
  selectedStage = null;
  if (stageChooser) stageChooser.hidden = false;
  if (yearGroups) yearGroups.hidden = true;
  if (fundamentalGroup) fundamentalGroup.hidden = true;
  if (highSchoolGroup) highSchoolGroup.hidden = true;
  if (yearsKicker) yearsKicker.textContent = "BIBLIOTECA";
  if (yearsTitle) yearsTitle.textContent = "Escolha sua etapa de ensino.";
}

function showStageYears(stage, shouldScroll = false) {
  if (!stageChooser || !yearGroups || !fundamentalGroup || !highSchoolGroup) return;
  selectedStage = stage === "fundamental" ? "fundamental" : "medio";
  stageChooser.hidden = true;
  yearGroups.hidden = false;
  fundamentalGroup.hidden = selectedStage !== "fundamental";
  highSchoolGroup.hidden = selectedStage !== "medio";
  if (yearsKicker) yearsKicker.textContent = selectedStage === "fundamental" ? "ENSINO FUNDAMENTAL" : "ENSINO MÉDIO";
  if (yearsTitle) yearsTitle.textContent = "Escolha seu ano.";
  if (shouldScroll) {
    document.getElementById("anos").scrollIntoView({ behavior: "smooth", block: "start" });
  }
}

function getTrackedStepIndices(lessonId) {
  return (lessons[lessonId]?.steps || [])
    .map((step, index) => step.trackProgress === false ? null : index)
    .filter((index) => index !== null);
}
function getProgress(lessonId) {
  let progress = lessonProgress[lessonId];
  // Atualizações de conteúdo preservam as etapas já concluídas. Só normalizamos o formato dos dados.
  if (!progress || typeof progress !== "object" || Array.isArray(progress)) {
    progress = { version: LESSON_VERSION, completedSteps: [], quizScore: null };
  }
  const validIndices = new Set(getTrackedStepIndices(lessonId));
  if (!Array.isArray(progress.completedSteps)) progress.completedSteps = [];
  progress.completedSteps = [...new Set(progress.completedSteps.filter((index) => Number.isInteger(index) && validIndices.has(index)))].sort((a, b) => a - b);
  if (!Object.prototype.hasOwnProperty.call(progress, "quizScore")) progress.quizScore = null;
  progress.version = LESSON_VERSION;
  lessonProgress[lessonId] = progress;
  return progress;
}

// Progresso oficial: aulas concluídas segundo a API (RN-035). Visitante não tem progresso.
function getProgressStatsForTopics(topics) {
  return window.Estuda.estatisticas(topics);
}
function getYearProgressStats(year) {
  const topics = (studyData[String(year)] || []).flatMap((subject) => subject.topics || []);
  return getProgressStatsForTopics(topics);
}
function refreshYearCardProgress() {
  document.querySelectorAll(".year-card").forEach((card) => {
    card.querySelector(".year-card-progress")?.remove();
    const stats = getYearProgressStats(card.dataset.year);
    if (!stats.hasLessons) return;
    const progress = document.createElement("span");
    progress.className = "year-card-progress";
    const label = document.createElement("span");
    label.className = "year-card-progress-label";
    label.textContent = `${stats.percentage}% concluído`;
    const track = document.createElement("span");
    track.className = "mini-progress-track";
    track.setAttribute("role", "progressbar");
    track.setAttribute("aria-label", `Progresso do ${card.querySelector(".year-name")?.textContent || "ano"}`);
    track.setAttribute("aria-valuemin", "0");
    track.setAttribute("aria-valuemax", "100");
    track.setAttribute("aria-valuenow", String(stats.percentage));
    const fill = document.createElement("span");
    fill.style.width = `${stats.percentage}%`;
    track.appendChild(fill);
    progress.append(label, track);
    card.appendChild(progress);
    const yearLabel = card.querySelector(".year-name")?.textContent || "Ano";
    const levelLabel = card.dataset.level || "";
    card.setAttribute("aria-label", `Abrir ${yearLabel.toLowerCase()} do ${levelLabel}; ${stats.percentage}% do conteúdo concluído`);
  });
}

function setTheme(theme) {
  const dark = theme === "dark";
  html.dataset.theme = dark ? "dark" : "light";
  themeToggle.setAttribute("aria-pressed", String(dark));
  themeLabel.textContent = dark ? "Tema claro" : "Tema escuro";
  themeIcon.textContent = dark ? "☀" : "☾";
  document.querySelector('meta[name="theme-color"]').setAttribute("content", dark ? "#101713" : "#f7f9f6");
  try { localStorage.setItem("estuda-theme", dark ? "dark" : "light"); } catch (_) { /* Mantém o tema só na sessão atual. */ }
}
let preferredTheme = "light";
try {
  const savedTheme = localStorage.getItem("estuda-theme");
  if (savedTheme === "dark" || savedTheme === "light") preferredTheme = savedTheme;
} catch (_) { /* Tema claro como padrão. */ }
setTheme(preferredTheme);
renderYearCards();
window.Estuda.iniciar(studyData, lessons, () => {
  refreshYearCardProgress();
  if (document.body.classList.contains("lesson-mode") && currentTopicId) renderLesson();
  else if (!yearDetail.hidden && currentSubjectIndex !== null) openSubject(currentYear, currentSubjectIndex);
  else if (!yearDetail.hidden) openYear(currentYear);
});
themeToggle.addEventListener("click", () => setTheme(html.dataset.theme === "dark" ? "light" : "dark"));

function setActiveNav(which) {
  homeNav.classList.toggle("active", which === "home");
  yearsNav.classList.toggle("active", which === "years");
}
function showEmptyState(title) {
  const wrapper = document.createElement("div");
  wrapper.className = "empty-state";
  const icon = document.createElement("span");
  icon.className = "empty-icon";
  icon.setAttribute("aria-hidden", "true");
  icon.textContent = "＋";
  const heading = document.createElement("h3");
  heading.textContent = title;
  wrapper.append(icon, heading);
  return wrapper;
}
function openYear(year) {
  document.body.classList.remove("lesson-mode");
  currentYear = String(year);
  currentSubjectIndex = null;
  currentTopicId = null;
  mobileSidebarOpen = false;
  backToYears.textContent = "Biblioteca";
  const yearName = getYearDisplayName(year, true);
  detailTitle.textContent = yearName;
  breadcrumbYear.textContent = yearName;
  subjectArea.replaceChildren();
  const subjects = studyData[year] || [];
  if (!window.Estuda.catalogoPronto()) {
    subjectArea.appendChild(window.Estuda.estadoDoCatalogo());
  } else if (subjects.length === 0) {
    subjectArea.appendChild(showEmptyState("Nenhuma matéria cadastrada"));
  } else {
    const list = document.createElement("div");
    list.className = "subject-list";
    subjects.forEach((subject, index) => {
      const item = document.createElement("button");
      item.type = "button";
      item.className = "subject-item";
      const name = document.createElement("strong");
      name.className = "subject-item-name";
      name.textContent = subject.name;
      item.append(name);
      const stats = getProgressStatsForTopics(subject.topics || []);
      if (stats.hasLessons) {
        const progress = document.createElement("span");
        progress.className = "subject-item-progress";
        const label = document.createElement("span");
        label.textContent = `${stats.percentage}% concluído`;
        const track = document.createElement("span");
        track.className = "mini-progress-track";
        const fill = document.createElement("span");
        fill.style.width = `${stats.percentage}%`;
        track.appendChild(fill);
        progress.append(label, track);
        item.appendChild(progress);
      }
      item.addEventListener("click", () => openSubject(year, index));
      list.appendChild(item);
    });
    subjectArea.appendChild(list);
  }
  yearGrid.hidden = true;
  yearDetail.hidden = false;
  setActiveNav("years");
  yearDetail.scrollIntoView({ behavior: "smooth", block: "start" });
}
function openSubject(year, subjectIndex, scrollToSubject = false) {
  document.body.classList.remove("lesson-mode");
  currentYear = String(year);
  currentSubjectIndex = subjectIndex;
  currentTopicId = null;
  mobileSidebarOpen = false;
  backToYears.textContent = "Voltar às matérias";
  const subject = studyData[year][subjectIndex];
  subjectArea.replaceChildren();
  if (subjectNotice) {
    const notice = document.createElement("div");
    notice.className = "subject-notice";
    const title = document.createElement("strong");
    title.textContent = subjectNotice.title;
    const message = document.createElement("p");
    message.textContent = subjectNotice.message;
    notice.append(title, message);
    subjectArea.appendChild(notice);
    subjectNotice = null;
  }
  const topics = subject.topics || [];
  if (topics.length === 0) {
    subjectArea.appendChild(showEmptyState("Nenhum assunto cadastrado"));
  } else {
    const list = document.createElement("div");
    list.className = "topic-list topic-list-cards";
    topics.forEach((topic) => {
      const topicTitle = typeof topic === "string" ? topic : topic.title;
      const topicId = typeof topic === "string" ? null : topic.lessonId;
      const row = document.createElement("button");
      row.type = "button";
      row.className = "topic-item topic-button";
      const dot = document.createElement("span");
      dot.className = "topic-dot";
      const text = document.createElement("span");
      text.className = "topic-title";
      const title = document.createElement("strong");
      title.textContent = topicTitle;
      text.appendChild(title);
      if (typeof topic !== "string" && topic.description) {
        const description = document.createElement("small");
        description.className = "topic-description";
        description.textContent = topic.description;
        text.appendChild(description);
      }
      row.append(dot, text);
      const stats = getProgressStatsForTopics([topic]);
      if (topicId && lessons[topicId] && stats.hasLessons) {
        const track = document.createElement("span");
        track.className = "topic-progress-track mini-progress-track";
        track.setAttribute("aria-hidden", "true");
        const fill = document.createElement("span");
        fill.style.width = `${stats.percentage}%`;
        track.appendChild(fill);
        text.appendChild(track);
        const status = document.createElement("span");
        status.className = "topic-status";
        status.textContent = `${stats.percentage}%`;
        status.setAttribute("aria-label", `${stats.percentage}% concluído`);
        row.appendChild(status);
      }
      if (topicId && lessons[topicId]) {
        row.addEventListener("click", () => openLesson(topicId));
      } else {
        row.disabled = true;
        row.title = "Conteúdo ainda não cadastrado";
      }
      list.appendChild(row);
    });
    subjectArea.appendChild(list);
  }
  detailTitle.textContent = subject.name;
  breadcrumbYear.textContent = `${getYearDisplayName(year, true)} / ${subject.name}`;
  yearGrid.hidden = true;
  yearDetail.hidden = false;
  setActiveNav("years");
  if (scrollToSubject) yearDetail.scrollIntoView({ behavior: "smooth", block: "start" });
}
function goHome() {
  refreshYearCardProgress();
  document.body.classList.remove("lesson-mode");
  currentSubjectIndex = null;
  currentTopicId = null;
  mobileSidebarOpen = false;
  subjectNotice = null;
  yearDetail.hidden = true;
  yearGrid.hidden = false;
  showStageChooser();
  setActiveNav("home");
  window.scrollTo({ top: 0, behavior: "smooth" });
}
function returnToYears() {
  refreshYearCardProgress();
  document.body.classList.remove("lesson-mode");
  currentTopicId = null;
  currentSubjectIndex = null;
  yearDetail.hidden = true;
  yearGrid.hidden = false;
  setActiveNav("years");
  document.getElementById("anos").scrollIntoView({ behavior: "smooth", block: "start" });
}
backToYears.addEventListener("click", () => {
  if (currentTopicId && currentSubjectIndex !== null) openSubject(currentYear, currentSubjectIndex, true);
  else if (currentSubjectIndex !== null) openYear(currentYear);
  else returnToYears();
});
stageChooser.addEventListener("click", (event) => {
  const stageCard = event.target.closest("[data-stage-choice]");
  if (!stageCard) return;
  showStageYears(stageCard.dataset.stageChoice, true);
});
backToStages.addEventListener("click", () => {
  showStageChooser();
  document.getElementById("anos").scrollIntoView({ behavior: "smooth", block: "start" });
});
yearGrid.addEventListener("click", (event) => {
  const card = event.target.closest(".year-card");
  if (card) openYear(card.dataset.year);
});
homeNav.addEventListener("click", (event) => { event.preventDefault(); goHome(); });
yearsNav.addEventListener("click", (event) => {
  event.preventDefault();
  if (currentTopicId && currentSubjectIndex !== null) openSubject(currentYear, currentSubjectIndex, true);
  else if (currentSubjectIndex !== null) openYear(currentYear);
  else returnToYears();
});
brandHome.addEventListener("click", (event) => { event.preventDefault(); goHome(); });

function esc(text) {
  return String(text).replace(/[&<>"']/g, (char) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[char]));
}
// Fraction markup keeps numerator and denominator on separate lines, with a horizontal bar.
function fractionMarkup(numerator, denominator) {
  const top = esc(numerator);
  const bottom = esc(denominator);
  return `<span class="fraction" role="math" aria-label="${top} dividido por ${bottom}"><span class="fraction-numerator">${top}</span><span class="fraction-denominator">${bottom}</span></span>`;
}
// Authored lesson and quiz text may use [[frac:numerator|denominator]] for a stacked fraction.
function renderTextWithFractions(text) {
  return String(text).split(/(\[\[frac:[^|\]]+\|[^\]]+\]\])/g).map((part) => {
    const match = part.match(/^\[\[frac:([^|]+)\|([^\]]+)\]\]$/);
    return match ? fractionMarkup(match[1], match[2]) : esc(part);
  }).join("");
}
function formatAngle(value) { return `${Number(value).toFixed(1).replace(".", ",")}°`; }
function openLesson(lessonId) {
  if (!lessons[lessonId]) return;
  currentTopicId = lessonId;
  currentLessonStep = 0;
  sidebarCollapsed = false;
  mobileSidebarOpen = false;
  document.body.classList.add("lesson-mode");
  backToYears.textContent = "Voltar à matéria";
  detailTitle.textContent = lessons[lessonId].title;
  breadcrumbYear.textContent = `${getYearDisplayName(currentYear, true)} / ${lessons[lessonId].subject} / ${lessons[lessonId].title}`;
  renderLesson();
  yearGrid.hidden = true;
  yearDetail.hidden = false;
  setActiveNav("years");
  window.scrollTo({ top: 0, behavior: "auto" });
}
function findNextLessonId() {
  if (currentSubjectIndex === null) return null;
  const topics = studyData[currentYear]?.[currentSubjectIndex]?.topics || [];
  const currentIndex = topics.findIndex((topic) => typeof topic !== "string" && topic.lessonId === currentTopicId);
  if (currentIndex < 0) return null;
  for (let index = currentIndex + 1; index < topics.length; index += 1) {
    const topic = topics[index];
    const topicId = typeof topic === "string" ? null : topic.lessonId;
    if (topicId && lessons[topicId]) return topicId;
  }
  return null;
}
function advanceToNextLesson() {
  const nextLessonId = findNextLessonId();
  if (nextLessonId) {
    openLesson(nextLessonId);
    return;
  }
  subjectNotice = {
    title: "Conteúdo concluído",
    message: `Esta é a última aula cadastrada em ${lessons[currentTopicId]?.subject || "esta matéria"} por enquanto. Quando houver uma próxima aula, o botão de avanço abrirá o novo conteúdo automaticamente.`
  };
  if (currentSubjectIndex !== null) openSubject(currentYear, currentSubjectIndex, true);
  else returnToYears();
}

function renderLesson() {
  const lesson = lessons[currentTopicId];
  if (!lesson) return;
  const progress = getProgress(currentTopicId);
  const completed = new Set(progress.completedSteps);
  const trackedIndices = new Set(getTrackedStepIndices(currentTopicId));
  const count = [...trackedIndices].filter((index) => completed.has(index)).length;
  const trackedCount = trackedIndices.size;
  const percentage = trackedCount ? Math.round((count / trackedCount) * 100) : 0;
  const isMobileViewport = window.matchMedia ? window.matchMedia("(max-width: 760px)").matches : window.innerWidth <= 760;
  const menuExpanded = isMobileViewport ? mobileSidebarOpen : !sidebarCollapsed;
  const menuLabel = isMobileViewport ? (mobileSidebarOpen ? "Fechar trilha" : "Menu da aula") : (sidebarCollapsed ? "Mostrar trilha" : "Recolher trilha");
  const view = document.createElement("div");
  view.className = "lesson-view";
  if (sidebarCollapsed) view.classList.add("sidebar-collapsed");
  if (mobileSidebarOpen) view.classList.add("sidebar-open");
  view.innerHTML = `
    <section class="lesson-intro">
      <div class="lesson-intro-main">
        <div class="lesson-eyebrow"><span class="lesson-eyebrow-dot"></span>${esc(lesson.year)} · ${esc(lesson.subject)}</div>
        <h2>${esc(lesson.title)}</h2>
        <p>${esc(lesson.description)}</p>
      </div>
      <div class="lesson-intro-tools">
        <button type="button" class="lesson-menu-toggle" aria-expanded="${menuExpanded}" aria-controls="lessonSidebar"><span class="menu-toggle-glyph" aria-hidden="true">☰</span><span class="menu-toggle-label">${menuLabel}</span></button>
        <div class="lesson-progress-box">
          <div class="progress-heading"><strong>Etapas lidas</strong><span class="progress-count">${count} de ${trackedCount}</span></div>
          <div class="progress-track" role="progressbar" aria-label="Etapas lidas, lembrete neste navegador" aria-valuemin="0" aria-valuemax="${trackedCount}" aria-valuenow="${count}"><span style="width:${percentage}%"></span></div>
        </div>
      </div>
    </section>
    <div class="lesson-layout">
      <aside class="lesson-sidebar" id="lessonSidebar" aria-label="Menu da aula">
        <div class="sidebar-title"><span class="sidebar-copy"><small>ROTEIRO DE ESTUDO</small><strong>Trilha da aula</strong></span><span class="sidebar-short-mark" aria-hidden="true">✳</span></div>
        <nav class="lesson-step-nav" aria-label="Seções do conteúdo"></nav>
        <div class="lesson-sidebar-footer">
          <p class="review-note"><strong>Revisão livre</strong><span>Abra qualquer parte para consultar novamente. As etapas marcadas ficam só neste navegador; o progresso oficial vem das questões.</span></p>
          <div class="lesson-nav-actions">
            <button type="button" class="lesson-back-subject">Voltar à matéria</button>
            <button type="button" class="lesson-home-button">Início</button>
          </div>
        </div>
      </aside>
      <button type="button" class="lesson-sidebar-backdrop" aria-label="Fechar menu da aula" tabindex="-1"></button>
      <main class="lesson-main" aria-live="polite"><article class="lesson-stage-content"></article></main>
    </div>`;
  subjectArea.replaceChildren(view);

  const nav = view.querySelector(".lesson-step-nav");
  lesson.steps.forEach((step, index) => {
    const isDone = step.trackProgress !== false && completed.has(index);
    const button = document.createElement("button");
    button.type = "button";
    button.className = `lesson-step-link${index === currentLessonStep ? " active" : ""}${isDone ? " completed" : ""}`;
    button.setAttribute("aria-current", index === currentLessonStep ? "step" : "false");
    button.setAttribute("aria-label", `${step.trackProgress === false ? "" : `${index + 1}. `}${step.title}${isDone ? ", concluída" : ""}`);
    button.title = step.title;
    const supplementarySymbol = step.icon || (currentTopicId === "refracao-da-luz" && index === 6 ? "📝" : currentTopicId === "refracao-da-luz" && index === 7 ? "📚" : null);
    const stepSymbol = supplementarySymbol || (isDone ? "✓" : String(index + 1).padStart(2, "0"));
    button.innerHTML = `<span class="step-index${supplementarySymbol ? " supplementary-step-symbol" : ""}"${supplementarySymbol ? ' aria-hidden="true"' : ""}>${stepSymbol}</span><span class="step-link-copy"><strong>${esc(step.title)}</strong><small>${esc(step.short)}</small></span>`;
    button.addEventListener("click", () => {
      currentLessonStep = index;
      prepareLessonStep(index);
      mobileSidebarOpen = false;
      renderLesson();
    });
    nav.appendChild(button);
  });

  const menuToggle = view.querySelector(".lesson-menu-toggle");
  menuToggle.addEventListener("click", () => {
    const isMobile = window.matchMedia ? window.matchMedia("(max-width: 760px)").matches : window.innerWidth <= 760;
    if (isMobile) {
      mobileSidebarOpen = !mobileSidebarOpen;
      view.classList.toggle("sidebar-open", mobileSidebarOpen);
      menuToggle.setAttribute("aria-expanded", String(mobileSidebarOpen));
      menuToggle.querySelector(".menu-toggle-label").textContent = mobileSidebarOpen ? "Fechar trilha" : "Menu da aula";
    } else {
      sidebarCollapsed = !sidebarCollapsed;
      view.classList.toggle("sidebar-collapsed", sidebarCollapsed);
      menuToggle.setAttribute("aria-expanded", String(!sidebarCollapsed));
      menuToggle.querySelector(".menu-toggle-label").textContent = sidebarCollapsed ? "Mostrar trilha" : "Recolher trilha";
    }
  });
  view.querySelector(".lesson-sidebar-backdrop").addEventListener("click", () => {
    mobileSidebarOpen = false;
    view.classList.remove("sidebar-open");
    menuToggle.setAttribute("aria-expanded", "false");
    menuToggle.querySelector(".menu-toggle-label").textContent = "Menu da aula";
  });
  view.querySelector(".lesson-back-subject").addEventListener("click", () => {
    if (currentSubjectIndex !== null) openSubject(currentYear, currentSubjectIndex, true);
    else returnToYears();
  });
  view.querySelector(".lesson-home-button").addEventListener("click", goHome);

  renderLessonStep(view.querySelector(".lesson-stage-content"));
}

// Som de acerto sintetizado diretamente pelo navegador. O AudioContext é criado e
// retomado durante a ação do aluno, evitando depender de autoplay em segundo plano.
let feedbackAudioContext = null;
function playCorrectSound() {
  const AudioContextClass = window.AudioContext || window.webkitAudioContext;
  if (AudioContextClass) {
    try {
      if (!feedbackAudioContext || feedbackAudioContext.state === "closed") {
        feedbackAudioContext = new AudioContextClass({ latencyHint: "interactive" });
      }
      const context = feedbackAudioContext;
      // Chamar resume no próprio clique do aluno desbloqueia o áudio nos navegadores compatíveis.
      if (context.state === "suspended") context.resume().catch(() => playCorrectSoundFile());
      const start = context.currentTime + 0.035;
      const master = context.createGain();
      master.gain.setValueAtTime(0.82, start);
      master.connect(context.destination);
      const notes = [
        { frequency: 784, delay: 0.00 },
        { frequency: 988, delay: 0.145 },
        { frequency: 1318.5, delay: 0.29 }
      ];
      notes.forEach(({ frequency, delay }) => {
        const noteStart = start + delay;
        const fundamental = context.createOscillator();
        const fundamentalGain = context.createGain();
        fundamental.type = "sine";
        fundamental.frequency.setValueAtTime(frequency, noteStart);
        fundamentalGain.gain.setValueAtTime(0.0001, noteStart);
        fundamentalGain.gain.linearRampToValueAtTime(0.36, noteStart + 0.014);
        fundamentalGain.gain.exponentialRampToValueAtTime(0.0001, noteStart + 0.22);
        fundamental.connect(fundamentalGain);
        fundamentalGain.connect(master);
        fundamental.start(noteStart);
        fundamental.stop(noteStart + 0.235);

        // Um harmônico suave dá mais presença ao som em alto-falantes pequenos.
        const overtone = context.createOscillator();
        const overtoneGain = context.createGain();
        overtone.type = "sine";
        overtone.frequency.setValueAtTime(frequency * 2, noteStart);
        overtoneGain.gain.setValueAtTime(0.0001, noteStart);
        overtoneGain.gain.linearRampToValueAtTime(0.075, noteStart + 0.014);
        overtoneGain.gain.exponentialRampToValueAtTime(0.0001, noteStart + 0.16);
        overtone.connect(overtoneGain);
        overtoneGain.connect(master);
        overtone.start(noteStart);
        overtone.stop(noteStart + 0.175);
      });
      return;
    } catch (_) {
      // Navegadores sem suporte confiável usam o arquivo local como alternativa.
    }
  }
  playCorrectSoundFile();
}
function playCorrectSoundFile() {
  const audio = document.getElementById("correctAnswerSound");
  if (!audio) return;
  try {
    audio.pause();
    audio.currentTime = 0;
    audio.volume = 1;
    const playback = audio.play();
    if (playback && typeof playback.catch === "function") playback.catch(() => {});
  } catch (_) {
    // A atividade continua funcionando mesmo quando o dispositivo não permite áudio.
  }
}

function inlineQuestionMarkup(id, question, options, correct, explanation) {
  return `<div class="inline-question" data-check-id="${esc(id)}" data-correct="${correct}" data-explanation="${esc(explanation)}">
    <div class="question-kicker">PARE E VERIFIQUE</div><h4>${esc(question)}</h4>
    <div class="inline-options">${options.map((option, index) => `<button type="button" class="inline-option" data-value="${index}" aria-pressed="false">${String.fromCharCode(65 + index)}. ${renderTextWithFractions(option)}</button>`).join("")}</div>
    <button type="button" class="secondary-button check-inline" disabled>Conferir resposta</button>
    <div class="answer-feedback" hidden></div>
  </div>`;
}
function renderLessonStep(container) {
  const lesson = lessons[currentTopicId];
  const step = lesson.steps[currentLessonStep];
  const tracksProgress = step.trackProgress !== false;
  const completed = tracksProgress && getProgress(currentTopicId).completedSteps.includes(currentLessonStep);
  const stepContent = currentTopicId === "lentes"
    ? window.getLensesStepContent(currentLessonStep)
    : currentTopicId === "alfabeto-e-letras"
      ? window.LITERACY_CONTENT.renderStep(currentLessonStep)
      : lesson.api
        ? window.Estuda.conteudoGenerico(currentLessonStep)
        : getStepContent(currentLessonStep);
  const trackedIndices = getTrackedStepIndices(currentTopicId);
  const lastTrackedIndex = trackedIndices[trackedIndices.length - 1];
  const showNextLesson = currentLessonStep === lesson.steps.length - 1;
  const kicker = tracksProgress ? `PARTE ${String(currentLessonStep + 1).padStart(2, "0")}` : (step.extraLabel || (currentTopicId === "refracao-da-luz" && currentLessonStep === 6 ? "QUESTÕES DO ENEM · EXTRA" : "FONTES DE CONSULTA"));
  const statusMarkup = tracksProgress
    ? `<span class="stage-status ${completed ? "is-complete" : ""}">${completed ? "Concluída" : "Em andamento"}</span>`
    : `<span class="stage-status reference-status">Consulta livre</span>`;
  const completionMarkup = tracksProgress
    ? `<button type="button" class="secondary-button complete-step" aria-pressed="${completed}">${completed ? "Etapa concluída ✓" : "Marcar etapa como concluída"}</button>`
    : "";
  container.innerHTML = `
    <div class="stage-heading"><div><div class="stage-kicker">${kicker}</div><h3>${esc(step.title)}</h3></div>${statusMarkup}</div>
    <div class="stage-content">${stepContent}</div>
    <div class="stage-actions">${completionMarkup}
      <div class="stage-pagination"><button type="button" class="secondary-button prev-step" ${currentLessonStep === 0 ? "disabled" : ""}>Anterior</button>${showNextLesson ? `<button type="button" class="primary-button next-lesson">Próxima aula</button>` : `<button type="button" class="primary-button next-step">Próxima etapa</button>`}</div>
    </div>`;
  bindStepEvents(container);
}

let currentLiteracyAudio = null;
let currentLiteracyAudioButton = null;

function clearLiteracyAudioHighlight() {
  if (currentLiteracyAudioButton) {
    currentLiteracyAudioButton.classList.remove('is-playing');
    currentLiteracyAudioButton.setAttribute('aria-pressed', 'false');
  }
  currentLiteracyAudioButton = null;
}

// Reproduz um MP3 configurado em literacy-audio.js.
// O cartão da letra fica verde somente durante a reprodução do próprio áudio.
function playLiteracyAudio(button) {
  const audioConfig = window.LITERACY_AUDIO || {};
  const letter = button.dataset.audioLetter;
  const clip = button.dataset.audioClip;
  const path = letter
    ? audioConfig.letters?.[letter]
    : audioConfig.clips?.[clip];

  if (!path) {
    showLiteracyAudioNotice('Este áudio ainda não está disponível.');
    return;
  }

  if (currentLiteracyAudio) {
    currentLiteracyAudio.pause();
    currentLiteracyAudio.currentTime = 0;
  }
  clearLiteracyAudioHighlight();

  const audio = new Audio(path);
  audio.preload = 'none';
  currentLiteracyAudio = audio;
  currentLiteracyAudioButton = button.matches('.alphabet-letter-button, .alphabet-sequence-letter') ? button : null;

  const clearThisPlayback = () => {
    // Um áudio antigo não pode remover o destaque de um áudio novo.
    if (currentLiteracyAudio === audio) clearLiteracyAudioHighlight();
  };

  audio.addEventListener('ended', clearThisPlayback, { once: true });
  audio.addEventListener('pause', clearThisPlayback);
  audio.addEventListener('error', () => {
    if (currentLiteracyAudio === audio) {
      clearLiteracyAudioHighlight();
      showLiteracyAudioNotice('Este áudio ainda não está disponível.');
    }
  }, { once: true });

  audio.play().then(() => {
    if (currentLiteracyAudio !== audio) return;
    if (currentLiteracyAudioButton) {
      currentLiteracyAudioButton.classList.add('is-playing');
      currentLiteracyAudioButton.setAttribute('aria-pressed', 'true');
    }
    showLiteracyAudioNotice('');
  }).catch(() => {
    if (currentLiteracyAudio === audio) {
      clearLiteracyAudioHighlight();
      showLiteracyAudioNotice('Não foi possível reproduzir este áudio.');
    }
  });
}
function showLiteracyAudioNotice(message) {
  let notice = document.querySelector('.literacy-audio-notice');
  if (!notice) {
    const activeLesson = document.querySelector('.stage-content, .lesson-content, .lesson-main, .lesson-body, .lesson-stage-content');
    if (activeLesson) {
      notice = document.createElement('p');
      notice.className = 'literacy-audio-notice';
      notice.setAttribute('aria-live', 'polite');
      activeLesson.appendChild(notice);
    }
  }
  if (notice) {
    notice.textContent = message;
    notice.hidden = !message;
  }
}
function getStepContent(index) {
  if (index === 0) return `
    <p class="lead-text">A <strong>refração da luz</strong> acontece quando a luz atravessa a fronteira entre dois meios e sua velocidade muda. Um <em>meio</em> é o material ou espaço por onde a luz se propaga, como o ar, a água ou o vidro.</p>
    <div class="discovery-card"><div class="discovery-visual" aria-label="Ilustração de um lápis parcialmente submerso em um copo de água" role="img"><svg viewBox="0 0 340 190" width="100%" xmlns="http://www.w3.org/2000/svg"><rect x="82" y="28" width="150" height="132" rx="12" fill="none" stroke="currentColor" stroke-opacity=".55" stroke-width="3"/><path d="M85 81 Q105 76 125 81 T165 81 T205 81 T229 81 L229 147 Q229 157 218 157 L96 157 Q85 157 85 147Z" fill="#91CBEA" fill-opacity=".5"/><path d="M85 81 Q105 76 125 81 T165 81 T205 81 T229 81" fill="none" stroke="#4F9FCB" stroke-width="2"/><path d="M132 16 L177 78" stroke="#C98D49" stroke-width="10" stroke-linecap="round"/><path d="M177 78 L208 130" stroke="#C98D49" stroke-width="10" stroke-linecap="round"/><path d="M128 12 L136 22" stroke="#E5C9A1" stroke-width="4" stroke-linecap="round"/><circle cx="177" cy="78" r="4" fill="#D84A40"/><text x="19" y="178" fill="currentColor" font-size="11" opacity=".7">Ilustração esquemática</text></svg></div><div class="discovery-copy"><span class="content-tag">Observe</span><h4>O lápis realmente está dobrado?</h4><p>Não. A luz que sai da parte submersa muda de direção ao passar da água para o ar, antes de chegar aos olhos. Nosso cérebro interpreta essa luz como se ela tivesse seguido em linha reta; por isso, a parte submersa parece deslocada.</p></div></div>
    <div class="source-example-card"><div class="prism-icon" aria-hidden="true"><svg viewBox="0 0 110 74" width="110" height="74" xmlns="http://www.w3.org/2000/svg"><path d="M10 35 L47 35" stroke="#D5DCE0" stroke-width="4"/><path d="M47 12 L77 62 L18 62 Z" fill="#B7CFE2" fill-opacity=".5" stroke="#7795AA" stroke-width="2"/><path d="M52 35 L102 15" stroke="#E64A42" stroke-width="3"/><path d="M52 35 L102 25" stroke="#F0A340" stroke-width="3"/><path d="M52 35 L102 35" stroke="#E5D84D" stroke-width="3"/><path d="M52 35 L102 45" stroke="#3EAF74" stroke-width="3"/><path d="M52 35 L102 55" stroke="#4385D4" stroke-width="3"/></svg></div><div><strong>Outro exemplo: prisma e luz branca</strong><p>O prisma faz a luz branca se separar em cores. Isso acontece porque cada cor sofre uma mudança de direção um pouco diferente ao atravessar o material. A separação das cores é chamada <em>dispersão da luz</em>.</p></div></div>
    <div class="note-card"><strong>Refração não é a mesma coisa que reflexão</strong><p>Na reflexão, a luz bate numa superfície e retorna ao meio de onde veio, como num espelho. Na refração, a luz atravessa a fronteira e entra em outro meio. Na refração, a mudança de velocidade é a característica essencial; o desvio de direção pode ou não ocorrer.</p></div>
    ${inlineQuestionMarkup("discovery", "Por que a parte submersa do lápis parece estar deslocada?", ["Porque a água sempre reflete toda a luz.", "Porque a luz muda de direção ao passar entre água e ar.", "Porque o lápis muda fisicamente de forma dentro da água."], 1, "A luz muda de direção ao sair da água e entrar no ar. O lápis continua reto: o que muda é o caminho que a luz faz até os nossos olhos.")}
    <div class="note-card"><strong>Guarde esta ideia</strong><p>A luz pode mudar de velocidade mesmo quando não muda de direção. Isso acontece se ela atinge a superfície perpendicularmente, ou seja, seguindo a normal.</p></div>
    <div class="extra-learning-card"><span class="content-tag">PARA ENTENDER MELHOR</span><h4>Por que o fundo da piscina parece mais perto?</h4><p>Quando olhamos de fora para o fundo de uma piscina, a luz que vem do fundo passa da água para o ar e muda de direção. Nosso cérebro interpreta os raios como se tivessem seguido em linha reta, fazendo o fundo parecer mais alto e a piscina parecer mais rasa.</p><p>É o mesmo princípio que faz um lápis parcialmente mergulhado parecer torto. O objeto não mudou de posição: o caminho da luz até nossos olhos mudou.</p></div>
    <div class="extra-learning-card"><span class="content-tag">UM DETALHE IMPORTANTE</span><h4>Velocidade, frequência e comprimento de onda</h4><p>Quando a luz entra em outro meio, sua velocidade muda. A frequência permanece a mesma, mas o comprimento de onda muda junto com a velocidade. Por isso, refração não significa que a luz necessariamente trocou de cor.</p><div class="formula-card formula-card-large"><div class="formula-display">v = λ · f</div><p><strong>v</strong> é a velocidade, <strong>λ</strong> (lambda) é o comprimento de onda e <strong>f</strong> é a frequência. Como a frequência se mantém, uma mudança na velocidade implica uma mudança no comprimento de onda.</p></div></div>
    `;

  if (index === 1) return `
    <p class="lead-text">Agora que você sabe o que é refração, vamos medir como a luz se comporta em cada meio. O <strong>índice de refração absoluto (n)</strong> é um número que compara a velocidade da luz no vácuo com a velocidade da luz no material.</p>
    <div class="concept-grid">
      <article class="concept-card"><span class="concept-number">01</span><h4>Velocidade da luz</h4><p>No vácuo, usamos <strong>c ≈ 300.000 km/s</strong> (ou 3 × 10⁸ m/s). Na água e no vidro, a luz viaja mais devagar.</p></article>
      <article class="concept-card"><span class="concept-number">02</span><h4>Índice de refração</h4><p>O índice nos diz quantas vezes a velocidade no vácuo é maior que a velocidade no material. Um índice maior significa velocidade menor.</p></article>
      <article class="concept-card"><span class="concept-number">03</span><h4>A normal</h4><p>É uma linha imaginária que forma 90° com a superfície. Os ângulos de incidência e refração são medidos a partir dela, não a partir da própria superfície.</p></article>
      <article class="concept-card"><span class="concept-number">04</span><h4>O que muda?</h4><p>Ao entrar em outro meio, a frequência permanece a mesma, mas a velocidade e o comprimento de onda mudam.</p></article>
    </div>
    <div class="formula-card"><span class="content-tag">FÓRMULA FUNDAMENTAL</span><div class="formula-display">n = ${fractionMarkup("c", "v")}</div><p><strong>n</strong> = índice de refração · <strong>c</strong> = velocidade da luz no vácuo · <strong>v</strong> = velocidade da luz no material.</p></div>
    <div class="beginner-steps"><strong>Como usar esta fórmula</strong><ol><li>Descubra a velocidade da luz no vácuo e no meio.</li><li>Coloque as duas velocidades na mesma unidade.</li><li>Divida <strong>c por v</strong>. O resultado é o índice de refração.</li></ol></div>
    <div class="worked-example"><h4>Exemplo curto — luz a 250.000 km/s</h4><p>Se a luz viaja a 250.000 km/s no material, e a velocidade no vácuo é 300.000 km/s, então:</p><div class="formula-card"><div class="formula-display">n = ${fractionMarkup("300.000", "250.000")} = 1,2</div><p>O índice não tem unidade porque dividimos uma velocidade por outra velocidade na mesma unidade.</p></div></div>
    <div class="note-card"><strong>Valores de referência para os exemplos</strong><p>No vácuo, n = 1,0. Para os cálculos desta aula, o ar será considerado aproximadamente n = 1,0. Água e vidro podem ser representados por n = 1,33 e n = 1,50 quando o enunciado não informar outro valor.</p></div>
    <div class="formula-card formula-card-large relative-index-card"><span class="content-tag">ÍNDICE DE REFRAÇÃO RELATIVO</span><h4>Compare o meio 1 com o meio 2</h4><p class="relative-intro">Nem sempre precisamos usar o vácuo para comparar a luz. Podemos escolher dois materiais transparentes e chamar um de <strong>meio 1</strong> e o outro de <strong>meio 2</strong>. O índice relativo do meio 1 em relação ao meio 2 mostra como os índices e as velocidades desses materiais se comparam.</p><div class="formula-display">n₁,₂ = ${fractionMarkup("n₁", "n₂")} = ${fractionMarkup("v₂", "v₁")}</div><div class="formula-meaning-grid"><div><strong>Comparando os índices</strong><p>Divida o índice absoluto do meio 1 pelo índice absoluto do meio 2.</p></div><div><strong>Comparando as velocidades</strong><p>A fração fica invertida: divida a velocidade no meio 2 pela velocidade no meio 1.</p></div></div><p class="relative-explanation">Esse número ajuda a entender como a velocidade muda quando a luz passa de um meio para o outro. Em incidência oblíqua, a Lei de Snell também permite prever o desvio do raio; se a luz entra em um meio mais refringente, aproxima-se da normal, e se entra em um menos refringente, afasta-se dela, desde que exista raio refratado.</p><div class="relative-example-grid"><article class="relative-example-card"><span class="content-tag">EXEMPLO A</span><h4>Água → vidro</h4><div class="formula-inline">n₁,₂ = ${fractionMarkup("1,33", "1,50")} ≈ 0,89</div><p>O índice relativo é menor que 1 porque o meio 1 (água) tem índice menor que o meio 2 (vidro). Ao entrar no vidro, a luz fica mais lenta e, se incidir obliquamente, desvia-se em direção à normal.</p></article><article class="relative-example-card"><span class="content-tag">EXEMPLO B</span><h4>Vidro → água</h4><div class="formula-inline">n₁,₂ = ${fractionMarkup("1,50", "1,33")} ≈ 1,13</div><p>Agora a comparação está invertida, por isso o índice relativo é maior que 1. Ao entrar na água, a luz fica mais rápida e, quando há refração, o raio se afasta da normal.</p></article></div><div class="note-card relative-less-than-one"><strong>Por que um índice relativo pode ser menor que 1?</strong><p>Porque ele é uma divisão entre dois índices absolutos. Por exemplo, 1,33 ÷ 1,50 ≈ 0,89. Isso <strong>não</strong> significa que o índice absoluto da água é menor que 1; significa apenas que o índice da água é menor que o do vidro.</p></div></div>
    <div class="note-card"><strong>O que significa refringência?</strong><p><strong>Mais refringente</strong> significa que o meio possui um maior índice de refração e, portanto, a luz se propaga por ele com menor velocidade — é um meio mais “lento” para a luz. Um meio menos refringente tem menor índice e a luz se propaga nele mais rapidamente.</p><p>Se a luz atravessa obliquamente a fronteira e entra em um meio mais refringente, o raio se aproxima da normal. Ao passar para um meio menos refringente, ele se afasta da normal, desde que a refração aconteça. Se chegar exatamente pela normal, sua velocidade muda, mas não há desvio de direção.</p></div>
    <div class="extra-learning-card"><span class="content-tag">UM PASSO ALÉM</span><h4>Refringência não é densidade de massa</h4><p>Um material ser mais refringente não significa simplesmente que ele é mais pesado ou mais denso no sentido comum. Refringência descreve como a luz se propaga naquele material. Para comparar o comportamento da luz, usamos o índice de refração.</p></div>
    ${inlineQuestionMarkup("concept-speed", "A luz passa do ar para o vidro. O que acontece com sua velocidade?", ["Aumenta.", "Diminui.", "Permanece sempre igual."], 1, "O vidro tem índice maior que o ar. Pela fórmula, o índice é a velocidade do vácuo dividida pela velocidade no material; portanto, um índice maior corresponde a uma velocidade menor.")}
    ${inlineQuestionMarkup("concept-frequency", "Qual grandeza permanece constante na passagem de um meio para outro?", ["A frequência", "A velocidade", "O comprimento de onda"], 0, "A frequência permanece constante. A velocidade muda; como v = λ · f, o comprimento de onda também muda para manter a frequência igual.")}
    `;

  if (index === 2) return `
    <p class="lead-text">As leis da refração ajudam a prever para onde a luz vai ao atravessar uma superfície. Primeiro identificamos os dois meios e a normal; depois relacionamos os ângulos usando a fórmula.</p>
    <div class="law-card"><span class="law-number">1ª LEI</span><h4>Os raios ficam no mesmo plano</h4><p>O raio incidente (o raio que chega), o raio refratado (o raio que entra no segundo meio) e a normal pertencem ao mesmo plano. Imagine que o desenho inteiro pudesse ficar numa única folha: os três elementos estariam nessa folha.</p></div>
    <div class="law-card"><span class="law-number">2ª LEI · LEI DE SNELL-DESCARTES</span><h4>A relação entre índices e ângulos</h4><p>A fórmula liga os índices dos meios ao seno dos ângulos. <strong>i</strong> é o ângulo de incidência e <strong>r</strong> é o ângulo de refração; ambos são medidos em relação à normal.</p><div class="formula-card formula-card-large"><div class="formula-display">n₁ · sen(i) = n₂ · sen(r)</div><p>Para encontrar o ângulo de refração, primeiro isolamos sen(r):</p><div class="formula-display">sen(r) = ${fractionMarkup("n₁", "n₂")} · sen(i)</div><p>Depois usamos o arco-seno (sen⁻¹ ou arcsen) na calculadora para encontrar o ângulo r.</p></div><div class="formula-inline">${fractionMarkup("sen(i)", "sen(r)" )} = ${fractionMarkup("n₂", "n₁")} = ${fractionMarkup("v₁", "v₂")} = n₂,₁</div></div>
    <div class="note-card"><strong>Como prever a direção do raio</strong><p>Se a luz entra num meio de <strong>maior índice</strong>, sua velocidade diminui e o raio se aproxima da normal: geralmente r é menor que i. Ao entrar num meio de menor índice, a velocidade aumenta e o raio se afasta da normal, desde que ainda exista raio refratado.</p></div>
    <div class="extra-learning-card"><span class="content-tag">ANTES DE CALCULAR</span><h4>Não meça o ângulo a partir da superfície</h4><p>Os ângulos da Lei de Snell são medidos entre o raio e a <strong>normal</strong>, a linha perpendicular à superfície. Se um desenho mostrar o ângulo entre o raio e a superfície, será necessário convertê-lo: esses dois ângulos somam 90°.</p><p>Também confira se a calculadora está em graus (DEG), pois os exemplos desta aula usam graus. Se a incidência for perpendicular à superfície, i = 0° e r = 0°: a luz muda de velocidade, mas segue sem desvio angular.</p></div>
    <h4>Experimente com os raios</h4><p>Escolha o meio de origem, o segundo meio e mova o ângulo. Observe como o desenho muda. A linha tracejada é a normal; compare cada raio com essa linha.</p>
    <div class="simulator-controls"><label>Meio de origem<select id="mediumFrom"><option value="air">Ar (n = 1,00)</option><option value="water">Água (n = 1,33)</option><option value="glass">Vidro (n = 1,50)</option></select></label><label>Segundo meio<select id="mediumTo"><option value="water" selected>Água (n = 1,33)</option><option value="glass">Vidro (n = 1,50)</option><option value="air">Ar (n = 1,00)</option></select></label><label class="angle-control">Ângulo de incidência <strong id="angleValue">40°</strong><input id="incidentAngle" type="range" min="0" max="80" step="1" value="40" /><span class="range-ends"><span>0°</span><span>80°</span></span></label></div>
    <div class="ray-diagram-wrap"><svg id="rayDiagram" class="ray-diagram" viewBox="0 0 360 260" role="img" aria-label="Diagrama interativo com raio incidente e raio refratado"></svg></div>
    <div class="simulation-result" aria-live="polite"><div><span>Ângulo de refração</span><strong id="refractedAngle">—</strong></div><p id="simulationExplanation">Mude os meios e o ângulo para explorar o comportamento da luz.</p></div>
    ${inlineQuestionMarkup("law-question", "Ao passar obliquamente do ar para o vidro, o raio refratado normalmente...", ["se aproxima da normal.", "se afasta da normal.", "sempre segue pela superfície."], 0, "O vidro tem índice maior que o ar. A luz fica mais lenta no vidro e o raio se aproxima da normal.")}
    `;

  if (index === 3) return `
    <p class="lead-text">O <strong>ângulo limite (L)</strong> é um ângulo especial. Ele aparece quando a luz vai de um meio de maior índice para outro de menor índice, como do vidro para o ar. Ao aumentar a incidência, o raio refratado se aproxima cada vez mais da superfície.</p>
    <div class="beginner-steps"><strong>Imagine o que acontece em três momentos</strong><ol><li><strong>Abaixo do limite:</strong> parte da luz atravessa a superfície e há refração.</li><li><strong>No limite:</strong> o raio refratado forma 90° com a normal e segue rente à superfície.</li><li><strong>Acima do limite:</strong> não há raio refratado no segundo meio; ocorre reflexão total interna.</li></ol></div>
    <div class="formula-card formula-card-large"><span class="content-tag">FÓRMULA DO ÂNGULO LIMITE</span><div class="formula-display">sen(L) = ${fractionMarkup("n₂", "n₁")}</div><p>Use <strong>n₁</strong> para o índice maior (meio de origem) e <strong>n₂</strong> para o índice menor (segundo meio). Depois calcule L com o arco-seno.</p></div>
    <div class="worked-example"><h4>Exemplo — vidro para o ar</h4><p>Considere nvidro = 1,50 e nar = 1,00. A luz está no vidro e tenta sair para o ar.</p><div class="formula-card"><div class="formula-display">sen(L) = ${fractionMarkup("1,00", "1,50")} ≈ 0,6667</div><div class="formula-display">L = arcsen(0,6667) ≈ 41,81°</div><p>Portanto, a incidência precisa passar de aproximadamente 41,81° para ocorrer reflexão total interna.</p></div></div>
    <div class="direction-card"><div><strong>i &lt; L</strong><p>Existe raio refratado no segundo meio.</p></div><div><strong>i &gt; L</strong><p>Ocorre reflexão total interna. A luz retorna ao meio de maior índice.</p></div></div>
    <div class="note-card"><strong>Dois cuidados</strong><p>A reflexão total exige as duas condições: ir do maior para o menor índice e ultrapassar o ângulo limite. Não acontece quando a luz sai do ar e entra na água, porque nesse caso ela vai de menor para maior índice.</p></div>
    <div class="extra-learning-card"><span class="content-tag">COMO INTERPRETAR O LIMITE</span><h4>O que acontece exatamente no ângulo limite?</h4><p>Quando a incidência é exatamente igual ao ângulo limite, o raio refratado forma 90° com a normal e corre rente à fronteira dos meios. A reflexão total interna acontece quando o ângulo de incidência <strong>ultrapassa</strong> esse valor — além de a luz partir do meio de maior índice para o de menor índice.</p><p>Esse comportamento é aproveitado em fibras ópticas e em alguns prismas ópticos, que conduzem ou redirecionam a luz por reflexões internas.</p></div>
    <h4>Explore o ângulo limite</h4><p>Escolha os meios e mova o controle devagar. Observe o raio refratado chegar à superfície e, depois do limite, veja o raio refletido dentro do primeiro meio.</p>
    <div class="critical-controls"><label>Meios de propagação<select id="criticalPair"><option value="water-air">Água → ar</option><option value="glass-air" selected>Vidro → ar</option><option value="glass-water">Vidro → água</option></select></label><label class="angle-control">Ângulo de incidência <strong id="criticalAngleValue">30,0°</strong><input id="criticalIncidence" type="range" min="0" max="80" step="0.1" value="30" /><span class="range-ends"><span>0°</span><span>80°</span></span></label></div>
    <div class="ray-diagram-wrap"><svg id="criticalDiagram" class="ray-diagram" viewBox="0 0 360 260" role="img" aria-label="Diagrama interativo do ângulo limite e da reflexão total interna"></svg></div>
    <div class="simulation-result" aria-live="polite"><div><span>Ângulo limite calculado</span><strong id="criticalLimit">41,8°</strong></div><p id="criticalExplanation">Altere o ângulo para observar a diferença entre refração e reflexão total interna.</p></div>
    <div class="fiber-optics-card"><svg viewBox="0 0 300 86" role="img" aria-label="Esquema da luz refletindo várias vezes dentro de uma fibra óptica"><rect x="7" y="19" width="286" height="48" rx="24" fill="#74B4D8" fill-opacity=".18" stroke="#74B4D8" stroke-width="2"/><rect x="14" y="29" width="272" height="28" rx="14" fill="#2284A9" fill-opacity=".12"/><path d="M20 43 L65 31 L110 55 L155 31 L200 55 L245 31 L279 43" fill="none" stroke="#D9433D" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/><path d="M269 35 L280 43 L269 50" fill="none" stroke="#D9433D" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/></svg><div><strong>Aplicação: fibra óptica</strong><p>A fibra óptica pode conduzir luz por longas distâncias. A luz fica guiada dentro do núcleo graças à reflexão total interna repetida na fronteira do material.</p></div></div>
    ${inlineQuestionMarkup("critical-question", "Para haver reflexão total interna, a luz deve...", ["passar de menor para maior índice.", "passar de maior para menor índice, com incidência maior que o ângulo limite.", "incidir sempre perpendicularmente à superfície."], 1, "As duas condições são necessárias: o primeiro meio deve ter maior índice, e a incidência precisa superar o ângulo limite.")}
    `;

  if (index === 4) return `
    <p class="lead-text">Antes de começar qualquer conta, leia o enunciado com calma. Separe os dados, identifique o que a questão pede, escolha a fórmula e só então substitua os números. Ao final, confira se a resposta faz sentido.</p>
    <div class="beginner-steps"><strong>Um roteiro para resolver problemas</strong><ol><li>Escreva os valores conhecidos e as unidades.</li><li>Escolha a relação que contém a incógnita desejada.</li><li>Se houver divisão, escreva numerador em cima e denominador embaixo.</li><li>Calcule e interprete o resultado físico.</li></ol></div>
    <div class="extra-learning-card"><span class="content-tag">DICA DE CALCULADORA</span><h4>O que significa arcsen?</h4><p>Depois de encontrar, por exemplo, sen(r) = 0,333, precisamos descobrir qual ângulo tem esse seno. Use a função inversa do seno, chamada <strong>arcsen</strong> ou <strong>sen⁻¹</strong> na calculadora. Nesse exemplo, r ≈ 19,5°.</p><p>Atenção: sen⁻¹ aqui significa a função inversa do seno — não é o mesmo que dividir 1 pelo seno.</p></div>
    <h4>Exemplo preparatório — ângulo de refração</h4><p>Um raio passa do ar para um material com n₁ = 1,00 e n₂ = 1,50. O ângulo de incidência é 30°. Qual é o ângulo de refração?</p>
    <div class="worked-example"><div class="example-step"><span>1</span><div><strong>Separe os dados</strong><p>n₁ = 1,00 · n₂ = 1,50 · i = 30°.</p></div></div><div class="example-step"><span>2</span><div><strong>Use a lei de Snell-Descartes</strong><div class="formula-inline">n₁ · sen(i) = n₂ · sen(r)</div></div></div><div class="example-step"><span>3</span><div><strong>Substitua e isole sen(r)</strong><div class="formula-inline">sen(r) = ${fractionMarkup("1,00", "1,50")} · sen(30°) = ${fractionMarkup("0,5", "1,5")} ≈ 0,333</div></div></div><div class="example-step"><span>4</span><div><strong>Use o arco-seno</strong><div class="formula-inline">r = arcsen(0,333) ≈ 19,5°</div><p>O raio fica mais perto da normal, pois entrou em um meio de maior índice.</p></div></div></div>
    <div class="supplement-examples"><h4>Exemplos adicionais resolvidos</h4><p class="muted-intro">Estes são os problemas que aparecem na apresentação. Abra cada item depois de tentar resolvê-lo por conta própria.</p>
      <details class="source-solution"><summary>Exemplo 1 — Índice absoluto para v = 250.000 km/s</summary><div class="source-solution-body"><p><strong>Enunciado:</strong> a velocidade de uma luz monocromática em determinado meio material é 250.000 km/s. Sabendo que no vácuo a velocidade é 300.000 km/s, determine o índice absoluto.</p><p><strong>1. Deixe as unidades iguais.</strong> Usando km/s: c = 300.000 km/s e v = 250.000 km/s.</p><p><strong>2. Aplique a fórmula:</strong></p><div class="formula-inline">n = ${fractionMarkup("c", "v")} = ${fractionMarkup("300.000", "250.000")} = 1,2</div><p><strong>Resultado:</strong> n = 1,2.</p></div></details>
      <details class="source-solution"><summary>Exemplo 2 — Dois meios A e B (itens a, b e c)</summary><div class="source-solution-body"><p><strong>Enunciado:</strong> para a luz monocromática, o meio A tem índice nA = ${fractionMarkup("6", "5")} = 1,2. No meio B, a velocidade é 200.000 km/s. Considere c = 300.000 km/s. Calcule a velocidade em A, o índice de B e o índice de A em relação a B.</p><p><strong>a) Velocidade no meio A.</strong> Comece pela fórmula do índice e reorganize-a para descobrir a velocidade no meio A:</p><div class="formula-inline">vA = ${fractionMarkup("c", "nA")} = ${fractionMarkup("300.000", "1,2")} = 250.000 km/s</div><p><strong>b) Índice do meio B.</strong></p><div class="formula-inline">nB = ${fractionMarkup("c", "vB")} = ${fractionMarkup("300.000", "200.000")} = 1,5</div><p><strong>c) Índice relativo de A em relação a B.</strong></p><div class="formula-inline">nA,B = ${fractionMarkup("nA", "nB")} = ${fractionMarkup("1,2", "1,5")} = 0,8</div></div></details>
      <details class="source-solution"><summary>Exemplo 3 — Ar para vidro, nvidro = √2 e i = 45°</summary><div class="source-solution-body"><p><strong>Enunciado:</strong> um raio monocromático se propaga no ar (nar = 1,0) e incide no vidro (nvidro = √2) com 45°. Use c = 3 × 10⁸ m/s. Determine a velocidade no vidro e o ângulo refratado.</p><p><strong>a) Velocidade no vidro.</strong> Isolando a velocidade na fórmula do índice:</p><div class="formula-inline">v = ${fractionMarkup("c", "n")} = ${fractionMarkup("3 × 10⁸", "√2")} = 1,5√2 × 10⁸ m/s ≈ 2,12 × 10⁸ m/s</div><p><strong>b) Ângulo de refração.</strong></p><div class="formula-inline">1 · sen(45°) = √2 · sen(r)</div><div class="formula-inline">sen(r) = ${fractionMarkup("sen(45°)", "√2")} = ${fractionMarkup("1", "2")}</div><p><strong>Resultado:</strong> r = 30°.</p></div></details>
      <details class="source-solution"><summary>Exemplo 4 — Tabela: vidro (n = 1,5) para ar (n = 1,0)</summary><div class="source-solution-body"><p><strong>Enunciado:</strong> a luz passa do vidro para o ar. Calcule o ângulo refratado para os ângulos de incidência da tabela.</p><div class="table-scroll"><table class="source-angle-table"><thead><tr><th>Incidência (i)</th><th>Resultado</th></tr></thead><tbody><tr><td>0°</td><td>0°</td></tr><tr><td>20°</td><td>30,86°</td></tr><tr><td>40°</td><td>74,62°</td></tr><tr><td>60°</td><td><strong>Não há raio refratado</strong></td></tr></tbody></table></div><p>Para 60°, a incidência supera o ângulo limite vidro-ar (cerca de 41,81°). Por isso ocorre reflexão total interna, em vez de um ângulo refratado real. </p></div></details>
      <details class="source-solution"><summary>Exemplo 5 — Ângulo limite para vidro e ar</summary><div class="source-solution-body"><p><strong>Dados:</strong> nar = 1,0 e nvidro = 1,5. O índice do meio de origem é maior, então podemos calcular o limite.</p><div class="formula-inline">sen(L) = ${fractionMarkup("nmenor", "nmaior")} = ${fractionMarkup("1,0", "1,5")} ≈ 0,6667</div><div class="formula-inline">L = arcsen(0,6667) ≈ 41,81°</div><p><strong>Resultado:</strong> o ângulo limite é aproximadamente 41,81°.</p></div></details>
    </div>
    `;

  if (index === 5) return `
    <p class="lead-text">Agora é sua vez. As questões da aula são as mesmas para todos e a correção é feita pelo Estuda: depois de verificar cada uma, você vê a resposta certa e a explicação. Se travar, volte à teoria ou abra um exemplo resolvido.</p>
    <div class="quiz-header"><div><span class="content-tag">VERIFICAÇÃO DE APRENDIZADO</span><h4>Confira o que você aprendeu</h4></div></div>
    <div class="api-quiz" data-api-quiz="aula"></div>
    <div class="quiz-header"><div><span class="content-tag">PRÁTICA SORTEADA</span><h4>Exercícios de Física para treinar</h4></div></div>
    <p class="muted-intro">Exercícios com cálculo, tabelas e questões complementares, sorteados a cada nova prática.</p>
    <div class="api-quiz" data-api-quiz="pratica"></div>`;
  if (index === 6) return renderEnemQuestionSection();
  if (index === 7) return renderReferencesSection();
  return "";
}

function renderEnemQuestionCards() {
  const order = enemQuestionOrder.length ? enemQuestionOrder : shuffleValues(enemQuestions.map((_, index) => index));
  return order.map((questionId, displayIndex) => {
    const question = enemQuestions[questionId];
    const answerId = `enem-answer-${questionId}`;
    return `<article class="enem-question-card" data-enem-id="${questionId}" data-correct="${question.correct}">
      <div class="enem-question-meta"><span class="enem-year">ENEM ${esc(question.year)}</span><span class="enem-exam">${esc(question.exam)}</span></div>
      <div class="enem-question-heading"><span class="question-number">${String(displayIndex + 1).padStart(2, "0")}</span><h4>${esc(question.topic)}</h4></div>
      <p class="enem-question-prompt">${esc(question.prompt)}</p>
      <div class="enem-options" role="group" aria-label="Alternativas da questão ENEM ${esc(question.year)}">${question.options.map((option, optionIndex) => `<button type="button" class="enem-option" data-enem-option="${optionIndex}" aria-pressed="false"><span class="enem-option-letter">${String.fromCharCode(65 + optionIndex)}</span><span>${esc(option)}</span></button>`).join("")}</div>
      <div class="enem-question-actions"><button type="button" class="secondary-button toggle-enem-answer" aria-expanded="false" aria-controls="${answerId}">Ver resposta e explicação</button></div>
      <div class="enem-answer-panel" id="${answerId}" hidden></div>
    </article>`;
  }).join("");
}
function renderEnemQuestionSection() {
  return `<p class="lead-text">Esta é uma atividade complementar, fora do progresso obrigatório da aula. Selecione uma alternativa e clique em “Ver resposta e explicação” para conferir sua escolha, ou abra a resposta diretamente. Os enunciados e as alternativas foram resumidos ou reformulados para estudo; a ideia física cobrada foi preservada.</p>
    <div class="practice-random-notice"><strong>Ordem aleatória</strong><p>As questões aparecem em sequência embaralhada. Use o botão abaixo para sortear uma nova ordem sem precisar recarregar a aula.</p></div>
    <div class="enem-list-toolbar"><span class="quiz-counter">${enemQuestions.length} questões do ENEM</span><button type="button" class="secondary-button" id="shuffleEnemQuestions">Embaralhar questões</button></div>
    <div class="enem-question-list">${renderEnemQuestionCards()}</div>
    <div class="note-card"><strong>Como estudar com esta lista</strong><p>Leia o ano e o tema, tente escolher a alternativa com base na teoria e só depois abra a resposta. As provas originais e as leituras complementares estão reunidas na seção de referências.</p></div>`;
}
function renderReferencesSection() {
  return `<section class="lesson-references lesson-reference-only"><span class="content-tag">PARTE DE CONSULTA · FORA DO PROGRESSO</span><h3>Referências e fontes</h3><p>Esta seção serve para consulta e não precisa ser marcada como concluída. Ela não altera o percentual de progresso da aula. Consulte as fontes oficiais para acessar as provas completas e seus gabaritos originais.</p>
    <h4>Provas oficiais do ENEM</h4><ul>
      <li><a href="https://www.gov.br/inep/pt-br/areas-de-atuacao/avaliacao-e-exames-educacionais/enem/provas-e-gabaritos/2014" target="_blank" rel="noopener noreferrer">INEP — ENEM 2014: provas e gabaritos</a><span>Aplicação regular, questão sobre índice de refração da gasolina, e reaplicação/PPL sobre a folha com glicerina.</span></li>
      <li><a href="https://download.inep.gov.br/educacao_basica/enem/provas/2014/2014_PPL_PV_D1_CD3.pdf" target="_blank" rel="noopener noreferrer">INEP — ENEM 2014 PPL, prova do primeiro dia (PDF)</a><span>Consulte a questão sobre o papel que se torna translúcido após receber glicerina.</span></li>
      <li><a href="https://www.gov.br/inep/pt-br/areas-de-atuacao/avaliacao-e-exames-educacionais/enem/provas-e-gabaritos/2015" target="_blank" rel="noopener noreferrer">INEP — ENEM 2015: provas e gabaritos</a><span>Questão sobre a miragem atmosférica e a refração em camadas de ar.</span></li>
      <li><a href="https://download.inep.gov.br/educacao_basica/enem/provas/2018/2DIA_AMPLIADA_05_AMARELO_BAIXA.pdf" target="_blank" rel="noopener noreferrer">INEP — ENEM 2018, caderno 5 amarelo ampliado (PDF)</a><span>Questão 128 sobre o prisma e a separação das cores.</span></li>
      <li><a href="https://download.inep.gov.br/enem/provas_e_gabaritos/2022_PV_reaplicacao_PPL_D2_CD6_ampliada.pdf" target="_blank" rel="noopener noreferrer">INEP — ENEM 2022 reaplicação/PPL, prova ampliada (PDF)</a><span>Questão sobre a trajetória de um laser ao atravessar uma janela de vidro.</span></li>
      <li><a href="https://download.inep.gov.br/enem/provas_e_gabaritos/2022_PV_reaplicacao_PPL_D2_CD6_superampliada.pdf" target="_blank" rel="noopener noreferrer">INEP — ENEM 2022 reaplicação/PPL, prova superampliada (PDF)</a><span>Questão 110 sobre os índices da camada interna e externa de uma fibra óptica.</span></li>
    </ul>
    <h4>Leituras para revisar a teoria</h4><ul>
      <li><a href="https://www.todamateria.com.br/refracao-da-luz/" target="_blank" rel="noopener noreferrer">Toda Matéria — Refração da luz</a><span>Introdução, leis da refração, índices e exercícios.</span></li>
      <li><a href="https://brasilescola.uol.com.br/fisica/a-refracao-luz.htm" target="_blank" rel="noopener noreferrer">Brasil Escola — A refração da luz</a><span>Conceitos e exemplos resolvidos.</span></li>
      <li><a href="https://brasilescola.uol.com.br/fisica/indice-de-refracao.htm" target="_blank" rel="noopener noreferrer">Brasil Escola — Índice de refração</a><span>Índice absoluto, índice relativo e velocidade da luz.</span></li>
      <li><a href="https://salademo.lcc.ufmg.br/artigos/ver/84/7.-Reflexao-Total" target="_blank" rel="noopener noreferrer">UFMG — Sala de Demonstrações de Física: Reflexão Total</a><span>Explicação experimental do fenômeno.</span></li>
      <li><a href="https://openstax.org/books/college-physics/pages/25-4-total-internal-reflection" target="_blank" rel="noopener noreferrer">OpenStax — Total Internal Reflection (em inglês)</a><span>Lei de Snell e ângulo crítico.</span></li>
      <li><strong>Material fornecido para esta aula</strong><span>Apresentação “Refração da Luz”, do professor João Batista Flesch.</span></li>
    </ul></section>`;
}
function bindStepEvents(container) {
  container.querySelectorAll("[data-audio-letter], [data-audio-clip]").forEach((button) => {
    button.addEventListener("click", () => playLiteracyAudio(button));
  });
  container.querySelectorAll(".alphabet-activity").forEach((activity) => {
    const choices = activity.querySelectorAll(".alphabet-choice");
    const feedback = activity.querySelector(".alphabet-feedback");
    let selected = null;
    choices.forEach((choice) => choice.addEventListener("click", () => {
      if (activity.dataset.answered === "true") return;
      selected = choice.dataset.choice;
      choices.forEach((item) => {
        item.classList.toggle("selected", item === choice);
        item.setAttribute("aria-pressed", String(item === choice));
      });
      const correct = selected === activity.dataset.correct;
      activity.dataset.answered = "true";
      feedback.className = `alphabet-feedback visible ${correct ? "feedback-correct" : "feedback-incorrect"}`;
      feedback.textContent = correct ? `Muito bem! ${activity.dataset.explanation}` : `Vamos tentar de novo! ${activity.dataset.explanation}`;
      feedback.hidden = false;
      const retry = activity.querySelector(".alphabet-retry");
      if (retry) retry.hidden = false;
      if (correct) playCorrectSound();
      choices.forEach((item) => { item.disabled = true; if (item.dataset.choice === activity.dataset.correct) item.classList.add("correct-option"); });
    }));
    const retry = activity.querySelector(".alphabet-retry");
    if (retry) retry.addEventListener("click", () => {
      activity.dataset.answered = "false";
      selected = null;
      choices.forEach((item) => {
        item.disabled = false;
        item.classList.remove("selected", "correct-option", "wrong-option");
        item.setAttribute("aria-pressed", "false");
      });
      feedback.hidden = true;
      retry.hidden = true;
    });
  });
  container.querySelectorAll(".letter-order-activity").forEach((activity) => {
    const bank = activity.querySelector(".order-bank");
    const slots = activity.querySelector(".order-slots");
    const check = activity.querySelector(".order-check");
    const feedback = activity.querySelector(".order-feedback");
    const selectedLetters = [];
    const drawSlots = () => {
      slots.replaceChildren();
      for (let i = 0; i < activity.dataset.correctOrder.length; i += 1) {
        const slot = document.createElement("span");
        slot.textContent = selectedLetters[i] || "?";
        if (selectedLetters[i]) slot.classList.add("filled");
        slots.appendChild(slot);
      }
      check.disabled = selectedLetters.length !== activity.dataset.correctOrder.length;
    };
    bank.querySelectorAll(".order-letter").forEach((letter) => letter.addEventListener("click", () => {
      if (letter.disabled || selectedLetters.length >= activity.dataset.correctOrder.length) return;
      selectedLetters.push(letter.dataset.orderLetter);
      letter.disabled = true;
      drawSlots();
      feedback.hidden = true;
    }));
    check.addEventListener("click", () => {
      const correct = selectedLetters.join("") === activity.dataset.correctOrder;
      feedback.className = `alphabet-feedback visible ${correct ? "feedback-correct" : "feedback-incorrect"}`;
      feedback.textContent = correct
        ? (activity.dataset.orderSuccess || `Muito bem! A ordem é ${[...activity.dataset.correctOrder].join(", depois ")}.`)
        : (activity.dataset.orderRetry || `Vamos tentar de novo. A ordem é ${[...activity.dataset.correctOrder].join(", depois ")}.`);
      feedback.hidden = false;
      if (correct) playCorrectSound();
    });
    activity.querySelector(".order-reset").addEventListener("click", () => {
      selectedLetters.length = 0;
      bank.querySelectorAll(".order-letter").forEach((letter) => { letter.disabled = false; });
      feedback.hidden = true;
      drawSlots();
    });
    drawSlots();
  });
  container.querySelectorAll(".inline-question").forEach((question) => {
    let selected = null;
    const options = question.querySelectorAll(".inline-option");
    options.forEach((option) => option.addEventListener("click", () => {
      selected = Number(option.dataset.value);
      options.forEach((item) => {
        item.classList.toggle("selected", item === option);
        item.setAttribute("aria-pressed", String(item === option));
      });
      question.querySelector(".check-inline").disabled = false;
      question.querySelector(".answer-feedback").hidden = true;
    }));
    question.querySelector(".check-inline").addEventListener("click", () => {
      if (selected === null) return;
      const correct = selected === Number(question.dataset.correct);
      if (correct) playCorrectSound();
      const feedback = question.querySelector(".answer-feedback");
      feedback.className = `answer-feedback visible ${correct ? "feedback-correct" : "feedback-incorrect"}`;
      feedback.replaceChildren();
      const title = document.createElement("strong");
      title.textContent = correct ? "Correto!" : "Ainda não.";
      const message = document.createElement("p");
      message.innerHTML = renderTextWithFractions(question.dataset.explanation);
      feedback.append(title, message);
      feedback.hidden = false;
      options.forEach((option) => {
        option.disabled = true;
        if (Number(option.dataset.value) === Number(question.dataset.correct)) option.classList.add("correct-option");
        else if (Number(option.dataset.value) === selected) option.classList.add("wrong-option");
      });
      question.querySelector(".check-inline").disabled = true;
    });
  });
  const markCompleteButton = container.querySelector(".complete-step");
  if (markCompleteButton) markCompleteButton.addEventListener("click", () => {
    // Atualize apenas os elementos de progresso. Recriar a aula remove o botão em foco
    // e pode fazer o navegador saltar para o topo da página.
    const progress = getProgress(currentTopicId);
    const list = new Set(progress.completedSteps);
    if (list.has(currentLessonStep)) list.delete(currentLessonStep);
    else list.add(currentLessonStep);
    progress.completedSteps = [...list].sort((a, b) => a - b);
    saveProgress();
    refreshYearCardProgress();

    const nowCompleted = list.has(currentLessonStep);
    const completeButton = container.querySelector(".complete-step");
    completeButton.setAttribute("aria-pressed", String(nowCompleted));
    completeButton.textContent = nowCompleted ? "Etapa concluída ✓" : "Marcar etapa como concluída";

    const status = container.querySelector(".stage-status");
    if (status) {
      status.textContent = nowCompleted ? "Concluída" : "Em andamento";
      status.classList.toggle("is-complete", nowCompleted);
    }

    const view = subjectArea.querySelector(".lesson-view");
    const navButton = view?.querySelectorAll(".lesson-step-link")[currentLessonStep];
    if (navButton) {
      navButton.classList.toggle("completed", nowCompleted);
      navButton.querySelector(".step-index").textContent = nowCompleted ? "✓" : String(currentLessonStep + 1).padStart(2, "0");
      navButton.setAttribute("aria-label", `${currentLessonStep + 1}. ${lessons[currentTopicId].steps[currentLessonStep].title}${nowCompleted ? ", concluída" : ""}`);
    }

    const lesson = lessons[currentTopicId];
    const trackedIndices = getTrackedStepIndices(currentTopicId);
    const completeCount = trackedIndices.filter((index) => list.has(index)).length;
    const progressCount = view?.querySelector(".progress-count");
    const progressTrack = view?.querySelector(".progress-track");
    if (progressCount) progressCount.textContent = `${completeCount} de ${trackedIndices.length}`;
    if (progressTrack) {
      progressTrack.setAttribute("aria-valuenow", String(completeCount));
      const fill = progressTrack.querySelector("span");
      if (fill) fill.style.width = `${Math.round((completeCount / trackedIndices.length) * 100)}%`;
    }
  });
  container.querySelector(".prev-step").addEventListener("click", () => {
    if (currentLessonStep > 0) {
      currentLessonStep -= 1;
      prepareLessonStep(currentLessonStep);
      renderLesson();
    }
  });
  const nextStep = container.querySelector(".next-step");
  if (nextStep) nextStep.addEventListener("click", () => {
    // O ENEM e as referências são materiais complementares: continuam na sequência,
    // mas não contam como etapas concluídas nem entram no percentual de progresso.
    if (currentLessonStep < lessons[currentTopicId].steps.length - 1) {
      currentLessonStep += 1;
      prepareLessonStep(currentLessonStep);
      renderLesson();
    }
  });
  const nextLesson = container.querySelector(".next-lesson");
  if (nextLesson) nextLesson.addEventListener("click", advanceToNextLesson);
  // Partes que vêm da API (materiais, questões e prática) são montadas por integracao.js.
  window.Estuda.montar(container, currentTopicId);
  if (currentTopicId === "lentes") {
    window.bindLensesStepEvents(container, currentTopicId, currentLessonStep);
  } else if (currentTopicId === "refracao-da-luz") {
    if (currentLessonStep === 2) bindSimulator(container);
    if (currentLessonStep === 3) bindCriticalActivity(container);
    if (currentLessonStep === 6) bindEnemQuestionEvents(container);
  }
}

function bindEnemQuestionEvents(container) {
  const list = container.querySelector(".enem-question-list");
  if (!list) return;

  const bindCard = (card) => {
    const questionId = Number(card.dataset.enemId);
    const question = enemQuestions[questionId];
    if (!question) return;
    const options = [...card.querySelectorAll(".enem-option")];
    const revealButton = card.querySelector(".toggle-enem-answer");
    const panel = card.querySelector(".enem-answer-panel");
    let selected = null;
    let soundPlayedForSelection = false;

    const setPanelContent = () => {
      const correctLetter = String.fromCharCode(65 + question.correct);
      const hasSelection = selected !== null;
      const selectionIsCorrect = hasSelection && selected === question.correct;
      const choiceLine = !hasSelection ? "" : `<div class="enem-check-result ${selectionIsCorrect ? "feedback-correct" : "feedback-incorrect"}"><strong>${selectionIsCorrect ? "Correto!" : "Vamos rever."}</strong>${selectionIsCorrect ? ` Você escolheu a alternativa ${String.fromCharCode(65 + selected)} e acertou.` : ` Você escolheu ${String.fromCharCode(65 + selected)}. A resposta correta é ${correctLetter}.`}</div>`;
      panel.innerHTML = `${choiceLine}<strong>Resposta correta: ${correctLetter}. ${esc(question.options[question.correct])}</strong><p>${esc(question.explanation)}</p><small>Gabarito da prova original: alternativa ${esc(question.originalAnswer || correctLetter)}. O enunciado e as alternativas foram resumidos/adaptados, por isso a letra desta atividade pode ser diferente da prova. Consulte a seção de referências para as fontes oficiais.</small>`;
      panel.hidden = false;
      revealButton.setAttribute("aria-expanded", "true");
      revealButton.textContent = "Ocultar resposta";
      options.forEach((option) => {
        const value = Number(option.dataset.enemOption);
        option.classList.toggle("correct-option", value === question.correct);
        option.classList.toggle("wrong-option", hasSelection && value === selected && selected !== question.correct);
      });
      if (selectionIsCorrect && !soundPlayedForSelection) {
        playCorrectSound();
        soundPlayedForSelection = true;
      }
    };

    options.forEach((option) => option.addEventListener("click", () => {
      selected = Number(option.dataset.enemOption);
      soundPlayedForSelection = false;
      options.forEach((item) => {
        const isSelected = item === option;
        item.classList.toggle("selected", isSelected);
        item.setAttribute("aria-pressed", String(isSelected));
        item.classList.remove("correct-option", "wrong-option");
      });
      panel.hidden = true;
      panel.replaceChildren();
      revealButton.setAttribute("aria-expanded", "false");
      revealButton.textContent = "Ver resposta e explicação";
    }));

    revealButton.addEventListener("click", () => {
      const wasExpanded = revealButton.getAttribute("aria-expanded") === "true";
      if (wasExpanded) {
        panel.hidden = true;
        revealButton.setAttribute("aria-expanded", "false");
        revealButton.textContent = "Ver resposta e explicação";
      } else {
        setPanelContent();
      }
    });
  };

  const bindCards = () => list.querySelectorAll(".enem-question-card").forEach(bindCard);
  bindCards();

  const shuffleButton = container.querySelector("#shuffleEnemQuestions");
  if (shuffleButton) shuffleButton.addEventListener("click", () => {
    randomizeEnemQuestionOrder();
    list.innerHTML = renderEnemQuestionCards();
    bindCards();
  });
}

function bindSimulator(container) {
  const media = {
    air: { label: "Ar", n: 1.00 },
    water: { label: "Água", n: 1.33 },
    glass: { label: "Vidro", n: 1.50 }
  };
  const from = container.querySelector("#mediumFrom");
  const to = container.querySelector("#mediumTo");
  const angle = container.querySelector("#incidentAngle");
  const angleValue = container.querySelector("#angleValue");
  const refractedAngle = container.querySelector("#refractedAngle");
  const explanation = container.querySelector("#simulationExplanation");
  const diagram = container.querySelector("#rayDiagram");
  function draw() {
    const n1 = media[from.value].n;
    const n2 = media[to.value].n;
    const incidence = Number(angle.value);
    const sinR = (n1 / n2) * Math.sin(incidence * Math.PI / 180);
    const totalInternalReflection = sinR > 1 + 1e-9;
    const refraction = totalInternalReflection ? null : Math.asin(Math.max(-1, Math.min(1, sinR))) * 180 / Math.PI;
    const x0 = 180, y0 = 132, rayLength = 122;
    const iRad = incidence * Math.PI / 180;
    const ix = x0 - rayLength * Math.sin(iRad), iy = y0 - rayLength * Math.cos(iRad);
    const outgoingAngle = (totalInternalReflection ? incidence : refraction) * Math.PI / 180;
    const ox = x0 + rayLength * Math.sin(outgoingAngle);
    const oy = totalInternalReflection ? y0 - rayLength * Math.cos(outgoingAngle) : y0 + rayLength * Math.cos(outgoingAngle);
    const lowerRay = totalInternalReflection ? "" : `<line x1="${x0}" y1="${y0}" x2="${ox.toFixed(2)}" y2="${oy.toFixed(2)}" class="ray-line" marker-end="url(#rayArrow)" />`;
    const angleText = refraction === null ? "—" : formatAngle(refraction);
    const reflectionRay = totalInternalReflection ? `<line x1="${x0}" y1="${y0}" x2="${ox.toFixed(2)}" y2="${oy.toFixed(2)}" class="ray-line" marker-end="url(#rayArrow)"/>` : "";
    diagram.innerHTML = `<defs><marker id="rayArrow" markerWidth="7" markerHeight="7" refX="5" refY="3" orient="auto"><path d="M0,0 L6,3 L0,6 Z" fill="#D9433D"/></marker></defs>
      <rect x="0" y="0" width="360" height="132" rx="8" class="svg-upper"/><rect x="0" y="132" width="360" height="128" rx="8" class="svg-lower"/>
      <line x1="0" y1="132" x2="360" y2="132" class="svg-boundary"/><line x1="180" y1="15" x2="180" y2="246" class="svg-normal"/>
      <line x1="${ix.toFixed(2)}" y1="${iy.toFixed(2)}" x2="${x0}" y2="${y0}" class="ray-line" marker-end="url(#rayArrow)"/>${lowerRay}${reflectionRay}
      <text x="16" y="24" class="svg-medium-label">${media[from.value].label.toUpperCase()} (n = ${n1.toFixed(2)})</text><text x="16" y="155" class="svg-medium-label">${media[to.value].label.toUpperCase()} (n = ${n2.toFixed(2)})</text>
      <text x="190" y="24" class="svg-muted-label">Normal</text><text x="${Math.max(22, x0 - 62 * Math.sin(iRad) - 9)}" y="${y0 - 62 * Math.cos(iRad) + 6}" class="svg-angle-label">i = ${incidence}°</text>
      ${totalInternalReflection ? `<text x="196" y="109" class="svg-angle-label">Reflexão total</text>` : `<text x="${Math.min(300, x0 + 48 * Math.sin(outgoingAngle) + 8)}" y="${Math.min(250, y0 + 48 * Math.cos(outgoingAngle) + 8)}" class="svg-angle-label">r = ${refraction.toFixed(1).replace(".", ",")}°</text>`}
      <circle cx="${x0}" cy="${y0}" r="3.5" class="svg-intersection"/>`;
    angleValue.textContent = `${incidence}°`;
    refractedAngle.textContent = angleText;
    if (totalInternalReflection) {
      explanation.textContent = "O ângulo de incidência ultrapassou o limite. Como a luz vai de um meio de maior índice para outro de menor índice, ocorre reflexão total interna.";
    } else if (Math.abs(n1 - n2) < 0.001) {
      explanation.textContent = "Como os índices são iguais neste modelo, a direção não muda. A luz atravessa a fronteira mantendo o mesmo ângulo.";
    } else if (n2 > n1) {
      explanation.textContent = "O segundo meio tem maior índice. A luz diminui sua velocidade e o raio refratado se aproxima da normal.";
    } else {
      explanation.textContent = "O segundo meio tem menor índice. A luz aumenta sua velocidade e o raio se afasta da normal; com incidência suficientemente alta, pode ocorrer reflexão total interna.";
    }
  }
  [from, to, angle].forEach((control) => control.addEventListener("input", draw));
  [from, to].forEach((control) => control.addEventListener("change", draw));
  draw();
}

function bindCriticalActivity(container) {
  const pairs = {
    "water-air": { from: { label: "ÁGUA", n: 1.33 }, to: { label: "AR", n: 1.00 } },
    "glass-air": { from: { label: "VIDRO", n: 1.50 }, to: { label: "AR", n: 1.00 } },
    "glass-water": { from: { label: "VIDRO", n: 1.50 }, to: { label: "ÁGUA", n: 1.33 } }
  };
  const pair = container.querySelector("#criticalPair");
  const angle = container.querySelector("#criticalIncidence");
  const angleValue = container.querySelector("#criticalAngleValue");
  const criticalLimit = container.querySelector("#criticalLimit");
  const explanation = container.querySelector("#criticalExplanation");
  const diagram = container.querySelector("#criticalDiagram");
  function draw() {
    const mediumPair = pairs[pair.value];
    const n1 = mediumPair.from.n;
    const n2 = mediumPair.to.n;
    const incidence = Number(angle.value);
    const limit = Math.asin(n2 / n1) * 180 / Math.PI;
    const iRad = incidence * Math.PI / 180;
    const x0 = 180, y0 = 132, rayLength = 122;
    const ix = x0 - rayLength * Math.sin(iRad);
    const iy = y0 - rayLength * Math.cos(iRad);
    let mode = "refraction";
    let refracted = null;
    if (incidence > limit + 0.05) mode = "total";
    else if (Math.abs(incidence - limit) <= 0.05) mode = "limit";
    else {
      const sinR = (n1 / n2) * Math.sin(iRad);
      refracted = Math.asin(Math.max(-1, Math.min(1, sinR))) * 180 / Math.PI;
    }
    const outAngle = (mode === "total" ? incidence : mode === "limit" ? 90 : refracted) * Math.PI / 180;
    const ox = x0 + rayLength * Math.sin(outAngle);
    const oy = mode === "total" ? y0 - rayLength * Math.cos(outAngle) : y0 + rayLength * Math.cos(outAngle);
    const transmittedRay = mode === "total" ? "" : `<line x1="${x0}" y1="${y0}" x2="${ox.toFixed(2)}" y2="${oy.toFixed(2)}" class="ray-line" marker-end="url(#criticalArrow)"/>`;
    const reflectedRay = mode === "total" ? `<line x1="${x0}" y1="${y0}" x2="${ox.toFixed(2)}" y2="${oy.toFixed(2)}" class="ray-line" marker-end="url(#criticalArrow)"/>` : "";
    diagram.innerHTML = `<defs><marker id="criticalArrow" markerWidth="7" markerHeight="7" refX="5" refY="3" orient="auto"><path d="M0,0 L6,3 L0,6 Z" fill="#D9433D"/></marker></defs>
      <rect x="0" y="0" width="360" height="132" rx="8" class="svg-upper"/><rect x="0" y="132" width="360" height="128" rx="8" class="svg-lower"/>
      <line x1="0" y1="132" x2="360" y2="132" class="svg-boundary"/><line x1="180" y1="15" x2="180" y2="246" class="svg-normal"/>
      <line x1="${ix.toFixed(2)}" y1="${iy.toFixed(2)}" x2="${x0}" y2="${y0}" class="ray-line" marker-end="url(#criticalArrow)"/>${transmittedRay}${reflectedRay}
      <text x="16" y="24" class="svg-medium-label">${mediumPair.from.label} (n = ${n1.toFixed(2)})</text><text x="16" y="155" class="svg-medium-label">${mediumPair.to.label} (n = ${n2.toFixed(2)})</text>
      <text x="190" y="24" class="svg-muted-label">Normal</text><text x="${Math.max(23, x0 - 58 * Math.sin(iRad) - 9)}" y="${y0 - 58 * Math.cos(iRad) + 5}" class="svg-angle-label">i = ${formatAngle(incidence)}</text>
      ${mode === "total" ? `<text x="192" y="109" class="svg-angle-label">Reflexão total</text>` : mode === "limit" ? `<text x="226" y="124" class="svg-angle-label">r = 90°</text>` : `<text x="${Math.min(305, x0 + 48 * Math.sin(outAngle) + 8)}" y="${Math.min(252, y0 + 48 * Math.cos(outAngle) + 8)}" class="svg-angle-label">r = ${refracted.toFixed(1).replace(".", ",")}°</text>`}
      <circle cx="${x0}" cy="${y0}" r="3.5" class="svg-intersection"/>`;
    angleValue.textContent = formatAngle(incidence);
    criticalLimit.textContent = formatAngle(limit);
    if (mode === "total") {
      explanation.textContent = `A incidência (${formatAngle(incidence)}) é maior que o ângulo limite (${formatAngle(limit)}). Não há raio refratado no segundo meio: toda a luz é refletida internamente.`;
    } else if (mode === "limit") {
      explanation.textContent = `Você chegou ao ângulo limite (${formatAngle(limit)}). O raio refratado forma 90° com a normal e segue rente à superfície.`;
    } else {
      explanation.textContent = `A incidência (${formatAngle(incidence)}) é menor que o ângulo limite (${formatAngle(limit)}). A luz ainda atravessa a fronteira e existe raio refratado.`;
    }
  }
  [pair, angle].forEach((control) => control.addEventListener("input", draw));
  pair.addEventListener("change", draw);
  draw();
}

function parseNumericInput(value) {
  const normalized = String(value ?? "").trim().replace(/\s/g, "").replace(",", ".");
  if (!normalized) return NaN;
  return Number(normalized);
}
function showExerciseFeedback(element, isCorrect, heading, message) {
  if (isCorrect) playCorrectSound();
  element.className = `answer-feedback visible ${isCorrect ? "feedback-correct" : "feedback-incorrect"}`;
  const title = document.createElement("strong");
  title.textContent = heading;
  const body = document.createElement("p");
  body.innerHTML = message;
  element.replaceChildren(title, body);
  element.hidden = false;
}

