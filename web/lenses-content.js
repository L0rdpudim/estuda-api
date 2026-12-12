/* Conteúdo da aula de Lentes. Mantido separado para facilitar futuras atualizações. */
(function () {
  const esc = (value) => String(value).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  const frac = (top, bottom) => `<span class="fraction" role="math" aria-label="${esc(top)} dividido por ${esc(bottom)}"><span class="fraction-numerator">${esc(top)}</span><span class="fraction-denominator">${esc(bottom)}</span></span>`;
  const q = (id, question, options, correct, explanation) => window.inlineQuestionMarkup(id, question, options, correct, explanation);

  window.LENSES_LESSON = {
    lentes: {
      title: 'Lentes',
      subject: 'Física',
      year: '3º ano',
      description: 'Descubra como as lentes desviam a luz, formam imagens e são usadas em câmeras, lupas e no olho humano.',
      steps: [
        { id: 'definicao-elementos', title: 'Definição e elementos geométricos', short: 'Conheça a lente', trackProgress: true },
        { id: 'nomenclatura', title: 'Nomenclatura das lentes', short: 'Tipos e formatos', trackProgress: true },
        { id: 'comportamento-optico', title: 'Comportamento óptico e representação', short: 'Convergência e divergência', trackProgress: true },
        { id: 'focos-raios', title: 'Focos e raios notáveis', short: 'Regras para desenhar raios', trackProgress: true },
        { id: 'construcao-imagens', title: 'Construção geométrica de imagens', short: 'Explore a posição do objeto', trackProgress: true },
        { id: 'estudo-analitico', title: 'Estudo analítico e equação de Gauss', short: 'Calcule onde a imagem se forma', trackProgress: true },
        { id: 'aumento-vergencia', title: 'Aumento linear e vergência', short: 'Tamanho da imagem e grau da lente', trackProgress: true },
        { id: 'olho-acomodacao', title: 'Olho humano e acomodação visual', short: 'Como conseguimos focalizar', trackProgress: true },
        { id: 'defeitos-visao', title: 'Defeitos da visão e correções', short: 'Óculos e formação da imagem', trackProgress: true },
        { id: 'pratica-lentes', title: 'Prática', short: 'Teste o que aprendeu', trackProgress: true, kind: 'lenses-practice' },
        { id: 'questoes-complementares', title: 'Questões complementares', short: 'Desafios adicionais', trackProgress: false, icon: '🧠', kind: 'lenses-extra', extraLabel: 'QUESTÕES COMPLEMENTARES · EXTRA' },
        { id: 'referencias-lentes', title: 'Referências e fontes', short: 'Slides e leituras', trackProgress: false, icon: '📚', kind: 'references', extraLabel: 'FONTES DE CONSULTA' }
      ]
    }
  };

  // As questões da prática (aula) e as complementares (prática sorteada) vêm da API, que corrige (RN-026).


  function svgLensBehavior(converging) {
    const rays = converging
      ? '<path d="M24 50 H278 L448 116"/><path d="M24 84 H278 L448 116"/><path d="M24 148 H278 L448 116"/><path d="M24 182 H278 L448 116"/><circle cx="448" cy="116" r="5" class="lens-svg-focus"/>'
      : '<path d="M24 50 H278 L505 12"/><path d="M24 84 H278 L505 58"/><path d="M24 148 H278 L505 174"/><path d="M24 182 H278 L505 220"/>';
    return `<svg id="lensBehaviorSvg" class="lenses-diagram" viewBox="0 0 540 232" role="img" aria-label="Raios paralelos atravessando uma lente ${converging ? 'convergente' : 'divergente'}"><defs><marker id="lensArrowBehavior" markerWidth="7" markerHeight="7" refX="5" refY="3" orient="auto"><path d="M0,0 L6,3 L0,6 z" fill="currentColor"/></marker></defs><line x1="12" y1="116" x2="528" y2="116" class="lens-svg-axis"/><path d="M279 17 Q236 116 279 215 Q322 116 279 17Z" class="lens-svg-glass"/><path d="${converging ? 'M24 50 H278 L448 116' : 'M24 50 H278 L505 12'}" class="lens-svg-ray" marker-end="url(#lensArrowBehavior)"/><path d="${converging ? 'M24 84 H278 L448 116' : 'M24 84 H278 L505 58'}" class="lens-svg-ray lens-ray-alt" marker-end="url(#lensArrowBehavior)"/><path d="${converging ? 'M24 148 H278 L448 116' : 'M24 148 H278 L505 174'}" class="lens-svg-ray lens-ray-alt" marker-end="url(#lensArrowBehavior)"/><path d="${converging ? 'M24 182 H278 L448 116' : 'M24 182 H278 L505 220'}" class="lens-svg-ray" marker-end="url(#lensArrowBehavior)"/><text x="18" y="18" class="lens-svg-label">Raios incidentes paralelos</text><text x="284" y="14" class="lens-svg-label">Lente</text><text x="${converging ? 420 : 380}" y="${converging ? 142 : 203}" class="lens-svg-label">${converging ? 'Foco' : 'Raios se afastam'}</text></svg>`;
  }

  function svgRayRule(rule) {
    const common = '<defs><marker id="rayRuleArrow" markerWidth="7" markerHeight="7" refX="5" refY="3" orient="auto"><path d="M0,0 L6,3 L0,6 z" fill="currentColor"/></marker></defs><line x1="18" y1="132" x2="562" y2="132" class="lens-svg-axis"/><path d="M300 18 Q264 132 300 246 Q336 132 300 18Z" class="lens-svg-glass"/><text x="309" y="24" class="lens-svg-label">Lente convergente</text><text x="220" y="154" class="lens-svg-label">F</text><text x="374" y="154" class="lens-svg-label">F′</text><circle cx="225" cy="132" r="3" class="lens-svg-focus"/><circle cx="375" cy="132" r="3" class="lens-svg-focus"/><text x="289" y="153" class="lens-svg-label">O</text>';
    const rays = {
      parallel: '<path d="M35 68 H300 L375 132" class="lens-svg-ray" marker-end="url(#rayRuleArrow)"/><path d="M300 68 L375 132" class="lens-svg-ray"/><text x="24" y="54" class="lens-svg-label">Paralelo ao eixo</text><text x="388" y="116" class="lens-svg-label">Passa por F′</text>',
      focus: '<path d="M65 197 L300 68 H555" class="lens-svg-ray" marker-end="url(#rayRuleArrow)"/><circle cx="225" cy="132" r="4" class="lens-svg-focus"/><text x="28" y="216" class="lens-svg-label">Passa por F</text><text x="390" y="54" class="lens-svg-label">Sai paralelo</text>',
      center: '<path d="M55 58 L300 132 L555 209" class="lens-svg-ray" marker-end="url(#rayRuleArrow)"/><text x="24" y="42" class="lens-svg-label">Pelo centro óptico</text><text x="373" y="226" class="lens-svg-label">Segue praticamente reto</text>',
      antiprincipal: '<circle cx="150" cy="132" r="4" class="lens-svg-focus"/><circle cx="450" cy="132" r="4" class="lens-svg-focus"/><path d="M150 92 L300 132 L450 172" class="lens-svg-ray" marker-end="url(#rayRuleArrow)"/><text x="132" y="80" class="lens-svg-label">A</text><text x="443" y="80" class="lens-svg-label">A′</text><text x="330" y="200" class="lens-svg-label">Relaciona pontos antiprincipais</text>'
    };
    return `<svg id="lensRayRuleSvg" class="lenses-diagram" viewBox="0 0 580 260" role="img" aria-label="Diagrama interativo de um raio notável">${common}${rays[rule] || rays.parallel}</svg>`;
  }

  function svgImageFormation(type, ratio) {
    const center = 300, axis = 138, scale = 72, objectHeight = 30, objectX = center - ratio * scale;
    const f = type === 'converging' ? 1 : -1;
    const denom = ratio - f;
    const infinite = Math.abs(denom) < 0.001;
    const pImage = infinite ? Infinity : (f * ratio / denom);
    const magnification = infinite ? Infinity : -pImage / ratio;
    const rawX = infinite ? Infinity : center + pImage * scale;
    const outOfView = infinite || Math.abs(pImage) > 3.2;
    const imageX = infinite ? 540 : Math.max(42, Math.min(558, rawX));
    const imageHeight = infinite ? 0 : Math.max(-75, Math.min(75, magnification * objectHeight));
    const imageY = axis - imageHeight;
    const tipY = axis - objectHeight;
    const focusX = type === 'converging' ? center + scale : center - scale;
    const virtual = !infinite && pImage < 0;
    const imageMarkup = (!infinite && !outOfView) ? `<line x1="${imageX}" y1="${axis}" x2="${imageX}" y2="${imageY}" class="lens-svg-image" marker-end="url(#lensImageArrow)"/><text x="${Math.min(530, imageX + 6)}" y="${Math.max(25, imageY - 8)}" class="lens-svg-label">Imagem</text>` : '';
    const centerRay = `<path d="M${objectX} ${tipY} L${center} ${axis} L560 ${axis + (axis - tipY) * (560 - center) / (center - objectX)}" class="lens-svg-ray lens-ray-alt" marker-end="url(#lensImageArrow)"/>`;
    let parallelRay;
    if (infinite && type === 'converging') {
      parallelRay = `<path d="M${objectX} ${tipY} H${center} L560 ${tipY}" class="lens-svg-ray" marker-end="url(#lensImageArrow)"/><path d="M${objectX} ${tipY} L${center} ${axis} L560 ${axis}" class="lens-svg-ray lens-ray-alt" marker-end="url(#lensImageArrow)"/>`;
    } else {
      const hitY = tipY;
      const endpointY = hitY + ((hitY - imageY) / (center - imageX || 1)) * (560 - center);
      parallelRay = `<path d="M${objectX} ${tipY} H${center} L560 ${Math.max(8, Math.min(250, endpointY))}" class="lens-svg-ray" marker-end="url(#lensImageArrow)"/>${virtual ? `<path d="M${imageX} ${imageY} L${center} ${hitY}" class="lens-svg-extension"/>` : (!outOfView ? `<path d="M${center} ${hitY} L${imageX} ${imageY}" class="lens-svg-ray"/>` : '')}`;
    }
    const description = infinite
      ? 'O objeto está no foco da lente convergente. No modelo ideal, os raios emergem paralelos e a imagem fica no infinito.'
      : outOfView
        ? `A imagem está muito distante para aparecer por inteiro nesta escala. A equação indica imagem ${virtual ? 'virtual' : 'real'}, ${magnification > 0 ? 'direita' : 'invertida'} e ${Math.abs(magnification) > 1 ? 'ampliada' : 'reduzida'}.`
        : `${virtual ? 'Imagem virtual' : 'Imagem real'}, ${magnification > 0 ? 'direita' : 'invertida'} e ${Math.abs(magnification) > 1.02 ? 'ampliada' : Math.abs(magnification) < 0.98 ? 'reduzida' : 'do mesmo tamanho'}.`;
    const metrics = infinite ? 'p′ → infinito · A não possui valor finito' : `p′/f ≈ ${pImage.toFixed(2)} · A ≈ ${magnification.toFixed(2).replace('.', ',')}`;
    return { svg: `<svg id="lensImageSvg" class="lenses-diagram" viewBox="0 0 600 265" role="img" aria-label="Diagrama de formação de imagem em lente ${type === 'converging' ? 'convergente' : 'divergente'}"><defs><marker id="lensImageArrow" markerWidth="7" markerHeight="7" refX="5" refY="3" orient="auto"><path d="M0,0 L6,3 L0,6 z" fill="currentColor"/></marker></defs><line x1="15" y1="${axis}" x2="585" y2="${axis}" class="lens-svg-axis"/><path d="${type === 'converging' ? `M${center} 17 Q${center - 37} ${axis} ${center} 250 Q${center + 37} ${axis} ${center} 17Z` : `M${center - 10} 17 Q${center + 20} ${axis} ${center - 10} 250 Q${center + 10} ${axis} ${center + 10} 17Z`}" class="lens-svg-glass"/><circle cx="${center - scale}" cy="${axis}" r="3" class="lens-svg-focus"/><circle cx="${center + scale}" cy="${axis}" r="3" class="lens-svg-focus"/><text x="${center - scale - 7}" y="${axis + 17}" class="lens-svg-label">F</text><text x="${center + scale - 3}" y="${axis + 17}" class="lens-svg-label">F′</text><text x="${center + 9}" y="24" class="lens-svg-label">Lente</text><line x1="${objectX}" y1="${axis}" x2="${objectX}" y2="${tipY}" class="lens-svg-object" marker-end="url(#lensImageArrow)"/><text x="${Math.max(16, objectX - 18)}" y="${tipY - 8}" class="lens-svg-label">Objeto</text>${parallelRay}${centerRay}${imageMarkup}<text x="15" y="254" class="lens-svg-muted">O desenho é esquemático; use também os valores calculados abaixo.</text></svg>`, description, metrics, pImage, magnification };
  }

  function svgEye(mode) {
    const near = mode === 'near';
    return `<svg id="lensEyeSvg" class="lenses-diagram" viewBox="0 0 560 210" role="img" aria-label="Esquema do olho humano e do cristalino"><defs><marker id="eyeArrow" markerWidth="6" markerHeight="6" refX="5" refY="3" orient="auto"><path d="M0,0 L6,3 L0,6 z" fill="currentColor"/></marker></defs><path d="M120 28 Q42 105 120 182 Q214 220 330 177 Q380 105 330 33 Q218 -8 120 28Z" class="eye-outline"/><path d="M119 29 Q91 105 119 181" fill="none" stroke="currentColor" stroke-width="3" opacity=".6"/><path d="M319 41 Q298 105 319 169" class="eye-retina"/><path d="M150 75 Q${near ? '176 105 150 135' : '168 105 150 135'}" fill="none" stroke="currentColor" stroke-width="4" stroke-linecap="round"/><path d="M150 75 Q${near ? '190 105 150 135' : '171 105 150 135'}" fill="none" stroke="#238653" stroke-width="3"/><path d="M15 78 L${near ? 150 : 165} 87 L319 94" class="lens-svg-ray"/><path d="M15 132 L${near ? 150 : 165} 123 L319 116" class="lens-svg-ray lens-ray-alt"/><text x="20" y="25" class="lens-svg-label">Luz que entra</text><text x="171" y="54" class="lens-svg-label">Cristalino</text><text x="340" y="107" class="lens-svg-label">Retina</text><text x="170" y="200" class="lens-svg-muted">${near ? 'Visão próxima: cristalino mais curvo' : 'Visão distante: cristalino mais plano'}</text></svg>`;
  }

  function svgVision(mode) {
    const focusX = mode === 'myopia' ? 283 : mode === 'hyperopia' ? 374 : mode === 'presbyopia' ? 365 : 325;
    const title = mode === 'myopia' ? 'Foco antes da retina' : mode === 'hyperopia' ? 'Foco depois da retina' : mode === 'presbyopia' ? 'Dificuldade para focalizar perto' : 'Focos diferentes por direção';
    return `<svg class="lenses-diagram" viewBox="0 0 500 190" role="img" aria-label="Diagrama ilustrativo de um defeito visual"><path d="M105 24 Q24 95 105 166 Q235 220 346 166 Q410 95 346 24 Q235 -30 105 24Z" class="eye-outline"/><path d="M335 38 Q318 95 335 152" class="eye-retina"/><path d="M20 62 L130 72 L${focusX} 95" class="lens-svg-ray"/><path d="M20 126 L130 116 L${focusX} 95" class="lens-svg-ray lens-ray-alt"/><circle cx="${focusX}" cy="95" r="5" class="lens-svg-focus"/><text x="348" y="96" class="lens-svg-label">Retina</text><text x="18" y="24" class="lens-svg-label">Raios de luz</text><text x="${Math.min(350, focusX - 45)}" y="${focusX < 335 ? 81 : 126}" class="lens-svg-label">${title}</text></svg>`;
  }

  window.getLensesStepContent = function (index) {
    switch (index) {
      case 0: return `
        <p class="lead-text">Uma <strong>lente esférica</strong> é uma peça transparente formada por um material óptico limitado por duas superfícies: duas podem ser curvas, ou uma pode ser curva e a outra plana. Quando a luz atravessa suas superfícies, sofre refração e pode mudar de direção.</p>
        <div class="lenses-illustration-card"><svg class="lenses-diagram" viewBox="0 0 600 225" role="img" aria-label="Elementos geométricos de uma lente biconvexa"><line x1="25" y1="112" x2="575" y2="112" class="lens-svg-axis"/><path d="M285 20 Q220 112 285 204 Q350 112 285 20Z" class="lens-svg-glass"/><line x1="285" y1="20" x2="285" y2="204" class="lens-svg-dimension"/><line x1="235" y1="55" x2="235" y2="169" class="lens-svg-dimension"/><circle cx="195" cy="112" r="4" class="lens-svg-focus"/><circle cx="400" cy="112" r="4" class="lens-svg-focus"/><line x1="195" y1="112" x2="240" y2="76" class="lens-svg-dimension"/><line x1="400" y1="112" x2="348" y2="77" class="lens-svg-dimension"/><text x="260" y="15" class="lens-svg-label">S₁: face</text><text x="354" y="34" class="lens-svg-label">S₂: face</text><text x="167" y="99" class="lens-svg-label">C₁</text><text x="406" y="99" class="lens-svg-label">C₂</text><text x="204" y="60" class="lens-svg-label">R₁</text><text x="366" y="60" class="lens-svg-label">R₂</text><text x="292" y="130" class="lens-svg-label">e</text><text x="18" y="210" class="lens-svg-muted">Esquema simplificado — não está em escala.</text></svg><div class="lenses-element-list"><div><strong>S₁ e S₂</strong><span>As faces ou superfícies da lente.</span></div><div><strong>C₁ e C₂</strong><span>Centros das esferas imaginárias usadas para descrever as faces curvas.</span></div><div><strong>R₁ e R₂</strong><span>Raios de curvatura dessas superfícies.</span></div><div><strong>e</strong><span>Espessura da lente; n indica o índice de refração de seu material.</span></div></div></div>
        <p>Os três meios mencionados na definição dos slides são o meio externo de um lado, o material da lente e o meio externo do outro lado. No modelo básico, a lente está no ar e a consideramos fina quando sua espessura é pequena em comparação com as distâncias e curvaturas relevantes.</p>
        ${q('lens-def', 'Qual é a função central de uma lente esférica neste capítulo?', ['Produzir refração e ajudar a formar imagens.', 'Impedir que toda luz atravesse o material.', 'Transformar luz em som.', 'Refletir toda a luz como um espelho.'], 0, 'A lente refrata a luz ao atravessar suas superfícies. A combinação dos raios emergentes determina onde e como a imagem aparece.')}
        <div class="extra-learning-card"><span class="content-tag">LEMBRETE</span><h4>Uma lente não precisa aumentar tudo</h4><p>Dependendo do tipo de lente e da posição do objeto, a imagem pode ficar maior, menor ou ter o mesmo tamanho. Ela também pode ser real ou virtual; vamos descobrir o que cada palavra significa nas próximas partes.</p></div>`;
      case 1: return `
        <p class="lead-text">Para nomear uma lente, observe o formato das duas faces e compare a espessura no centro com a espessura nas bordas. No ar e quando o material da lente é mais refringente que o meio externo, as lentes de bordas delgadas costumam ser convergentes; as de bordas espessas, divergentes.</p>
        <div class="lens-shape-gallery" id="lensShapeGallery">
          <button type="button" class="lens-shape-card active" data-lens-name="Biconvexa" data-kind="delgada"><svg viewBox="0 0 100 84" aria-hidden="true"><path d="M50 8 Q14 42 50 76 Q86 42 50 8Z"/></svg><strong>Biconvexa</strong><span>Duas faces convexas</span></button>
          <button type="button" class="lens-shape-card" data-lens-name="Plano-convexa" data-kind="delgada"><svg viewBox="0 0 100 84" aria-hidden="true"><path d="M32 8 Q2 42 32 76 L72 76 L72 8Z"/></svg><strong>Plano-convexa</strong><span>Uma plana, uma convexa</span></button>
          <button type="button" class="lens-shape-card" data-lens-name="Côncavo-convexa" data-kind="delgada"><svg viewBox="0 0 100 84" aria-hidden="true"><path d="M32 8 Q58 42 32 76 Q88 42 32 8Z"/></svg><strong>Côncavo-convexa</strong><span>Formato de menisco</span></button>
          <button type="button" class="lens-shape-card" data-lens-name="Bicôncava" data-kind="espessa"><svg viewBox="0 0 100 84" aria-hidden="true"><path d="M13 8 Q48 42 13 76 L87 76 Q52 42 87 8Z"/></svg><strong>Bicôncava</strong><span>Duas faces côncavas</span></button>
          <button type="button" class="lens-shape-card" data-lens-name="Plano-côncava" data-kind="espessa"><svg viewBox="0 0 100 84" aria-hidden="true"><path d="M25 8 Q55 42 25 76 L70 76 L70 8Z"/></svg><strong>Plano-côncava</strong><span>Uma plana, uma côncava</span></button>
          <button type="button" class="lens-shape-card" data-lens-name="Convexo-côncava" data-kind="espessa"><svg viewBox="0 0 100 84" aria-hidden="true"><path d="M18 8 Q76 42 18 76 Q44 42 18 8Z"/></svg><strong>Convexo-côncava</strong><span>Menisco com bordas espessas</span></button>
        </div>
        <div class="note-card lens-shape-feedback" id="lensShapeFeedback"><strong>Biconvexa</strong><p>O centro é mais espesso que as bordas. Em ar, com índice da lente maior que o do ar, ela é normalmente convergente.</p></div>
        <div class="lenses-two-columns"><div class="concept-card"><h4>Bordas delgadas</h4><p>O centro é mais espesso. Exemplos: biconvexa, plano-convexa e menisco convergente.</p></div><div class="concept-card"><h4>Bordas espessas</h4><p>O centro é mais fino. Exemplos: bicôncava, plano-côncava e menisco divergente.</p></div></div>
        ${q('lens-name-q', 'A nomenclatura plano-convexa indica que a lente tem…', ['Duas faces planas.', 'Uma face plana e uma convexa.', 'Uma face côncava e outra plana.', 'Duas faces convexas.'], 1, '“Plano” descreve uma face plana; “convexa” descreve a outra face curva.')}`;
      case 2: return `
        <p class="lead-text">O que determina se a lente converge ou diverge os raios não é apenas o formato. Também importa a comparação entre o índice de refração da lente e o índice do meio ao redor. No caso usual de uma lente de vidro no ar, a lente de bordas delgadas converge raios paralelos; a de bordas espessas os afasta.</p>
        <div class="interactive-panel"><label class="control-label" for="lensMediumRelation">Compare os índices de refração</label><select id="lensMediumRelation"><option value="lensMore">Índice da lente maior que o do meio externo</option><option value="mediumMore">Índice da lente menor que o do meio externo</option></select><div id="lensBehaviorVisual">${svgLensBehavior(true)}</div><div class="note-card" id="lensBehaviorFeedback"><strong>A lente está mais refringente que o meio externo.</strong><p>Nesse caso usual, os raios paralelos aproximam-se e encontram-se no foco: comportamento convergente.</p></div></div>
        <h4>Representação nos desenhos</h4><p>Para facilitar os diagramas, uma lente delgada é representada por um símbolo simples no eixo principal. Uma lente convergente costuma ser desenhada como uma linha vertical com pontas voltadas para fora; uma divergente, com pontas voltadas para dentro. O símbolo substitui o contorno real, permitindo concentrar a atenção no trajeto dos raios.</p>
        <div class="lenses-two-columns"><div class="concept-card"><h4>Convergente</h4><svg viewBox="0 0 160 74" role="img" aria-label="Símbolo de lente convergente"><line x1="12" y1="37" x2="148" y2="37" class="lens-svg-axis"/><line x1="80" y1="12" x2="80" y2="62" stroke="currentColor" stroke-width="2"/><path d="M70 22 L80 12 L90 22 M70 52 L80 62 L90 52" fill="none" stroke="currentColor" stroke-width="2"/></svg><p>Faz os raios paralelos aproximarem-se, quando está no meio óptico adequado.</p></div><div class="concept-card"><h4>Divergente</h4><svg viewBox="0 0 160 74" role="img" aria-label="Símbolo de lente divergente"><line x1="12" y1="37" x2="148" y2="37" class="lens-svg-axis"/><line x1="80" y1="12" x2="80" y2="62" stroke="currentColor" stroke-width="2"/><path d="M70 12 L80 22 L90 12 M70 62 L80 52 L90 62" fill="none" stroke="currentColor" stroke-width="2"/></svg><p>Faz os raios paralelos afastarem-se, quando está no meio óptico adequado.</p></div></div>
        ${q('lens-optics-q', 'Uma lente que é convergente no ar pode mudar de comportamento quando imersa em outro material?', ['Não: o formato é o único fator que importa.', 'Sim: a relação entre os índices da lente e do meio externo pode inverter o comportamento.', 'Sim, mas somente se o material se tornar opaco.', 'Não: o índice de refração só importa para espelhos.'], 1, 'O comportamento óptico depende do formato e dos índices de refração dos dois meios. Se o meio externo tiver índice maior que o da lente, o comportamento pode se inverter.')}`;
      case 3: return `
        <p class="lead-text">Os <strong>raios notáveis</strong> são caminhos simples que usamos para desenhar onde a imagem vai aparecer. Em geral, basta traçar dois deles a partir da ponta do objeto; o encontro dos raios refratados, ou de seus prolongamentos, indica a posição da imagem.</p>
        <div class="interactive-panel"><div class="lens-rule-buttons" role="group" aria-label="Escolher raio notável"><button type="button" class="secondary-button active" data-ray-rule="parallel">Raio paralelo</button><button type="button" class="secondary-button" data-ray-rule="focus">Raio pelo foco</button><button type="button" class="secondary-button" data-ray-rule="center">Centro óptico</button><button type="button" class="secondary-button" data-ray-rule="antiprincipal">Pontos A e A′</button></div><div id="lensRayRuleVisual">${svgRayRule('parallel')}</div><div class="note-card" id="lensRayRuleDescription"><strong>Raio paralelo ao eixo</strong><p>Ao atravessar a lente convergente, emerge passando pelo foco principal imagem F′.</p></div></div>
        <div class="lenses-two-columns"><div class="concept-card"><h4>Foco imagem F′</h4><p>Local em que raios incidentes paralelos ao eixo se encontram depois de uma lente convergente. Numa lente divergente, eles parecem partir de um foco virtual.</p></div><div class="concept-card"><h4>Foco objeto F</h4><p>Raio direcionado para o foco objeto de uma lente convergente sai paralelo ao eixo principal. Os focos principais ficam em lados opostos e, para uma lente delgada simétrica em condições iguais, à mesma distância do centro óptico.</p></div></div>
        <div class="extra-learning-card"><span class="content-tag">PONTOS ANTIPRINCIPAIS</span><h4>O que são A e A′?</h4><p>São pontos do eixo principal localizados a duas distâncias focais do centro óptico. Se a distância focal é f, então OA = OA′ = 2f. Eles ajudam a reconhecer quando a imagem tem o mesmo tamanho do objeto.</p></div>
        ${q('lens-ray-q', 'Qual raio é útil para construir uma imagem porque passa pelo centro óptico e segue praticamente sem desvio?', ['O raio pelo centro óptico.', 'Qualquer raio que incida sobre a borda.', 'Somente o raio que chega perpendicular à lente.', 'Nenhum raio atravessa o centro óptico.'], 0, 'No modelo de lente delgada, o raio pelo centro óptico continua praticamente na mesma direção e é um dos raios notáveis.')}`;
      case 4: return `
        <p class="lead-text">A imagem depende do tipo de lente e da distância entre o objeto e o centro óptico. Use a simulação para alterar a distância do objeto e comparar lentes convergentes e divergentes. Observe tanto o desenho quanto a descrição.</p>
        <div class="interactive-panel lens-image-simulator"><div class="sim-controls-grid"><label class="control-label" for="lensImageType">Tipo de lente<select id="lensImageType"><option value="converging">Convergente</option><option value="diverging">Divergente</option></select></label><label class="control-label" for="lensObjectDistance">Distância do objeto em unidades de |f| <output id="lensObjectDistanceValue">2,00 f</output><input id="lensObjectDistance" type="range" min="0.5" max="3" step="0.25" value="2"></label></div><div id="lensImageVisual">${svgImageFormation('converging', 2).svg}</div><div class="lens-image-stats" id="lensImageStats">p′/f ≈ 2,00 · A ≈ -1,00</div><div class="note-card" id="lensImageDescription"><strong>Imagem real, invertida e do mesmo tamanho.</strong><p>Quando o objeto está a duas distâncias focais de uma lente convergente, a imagem real também fica a 2f e possui o mesmo tamanho, mas é invertida.</p></div></div>
        <h4>Os cinco casos da lente convergente</h4><div class="image-case-list"><div><strong>Objeto além de A (2f)</strong><span>Imagem real, invertida e menor; aparece entre F′ e A′. Exemplo: alguns sistemas de câmeras.</span></div><div><strong>Objeto em A (2f)</strong><span>Imagem real, invertida e do mesmo tamanho.</span></div><div><strong>Objeto entre A e F</strong><span>Imagem real, invertida e maior.</span></div><div><strong>Objeto em F</strong><span>Raios emergem paralelos; imagem no infinito no modelo ideal.</span></div><div><strong>Objeto entre F e O</strong><span>Imagem virtual, direita e maior; é o princípio da lupa.</span></div></div>
        <div class="note-card"><strong>Lente divergente</strong><p>Para um objeto real, a imagem é sempre virtual, direita e menor. Os prolongamentos dos raios parecem se encontrar no mesmo lado do objeto.</p></div>`;
      case 5: return `
        <p class="lead-text">O desenho mostra o caminho dos raios. A <strong>equação de Gauss</strong> permite calcular as distâncias sem precisar desenhar em escala. Usaremos p para a distância do objeto à lente, p′ para a distância da imagem e f para a distância focal.</p>
        <div class="formula-card formula-card-large"><div class="formula-caption">Equação dos pontos conjugados (Gauss)</div><div class="formula-display">${frac('1', 'f')} = ${frac('1', 'p')} + ${frac('1', 'p′')}</div><p>Use unidades iguais para f, p e p′. Uma distância focal positiva corresponde a uma lente convergente; negativa, a uma lente divergente, seguindo o referencial usado nesta aula.</p></div>
        <div class="formula-card"><div class="formula-caption">Convenção de sinais do material</div><div class="sign-convention-grid"><div><strong>Objeto real</strong><span>p &gt; 0</span></div><div><strong>Objeto virtual</strong><span>p &lt; 0</span></div><div><strong>Imagem real</strong><span>p′ &gt; 0</span></div><div><strong>Imagem virtual</strong><span>p′ &lt; 0</span></div></div><p>A imagem direita tem altura com o mesmo sinal da altura do objeto. A imagem invertida tem sinais opostos.</p></div>
        <h4>Exemplo do slide: imagem projetada em uma tela</h4><p>Uma imagem é projetada numa tela a 3,6 m da lente e possui altura quatro vezes maior que a do objeto. Determine o tipo de lente, a distância do objeto e a distância focal.</p>
        <ol class="beginner-steps-list"><li><strong>Identifique a natureza da imagem:</strong> se ela aparece numa tela, é real e, neste caso, invertida. Precisamos de uma lente convergente.</li><li><strong>Converta a distância:</strong> p′ = +3,6 m = +360 cm. Como A = −4, então ${frac('−p′', 'p')} = −4. Daí p = 90 cm.</li><li><strong>Calcule o foco:</strong> ${frac('1', 'f')} = ${frac('1', '90')} + ${frac('1', '360')} = ${frac('1', '72')}. Portanto, f = +72 cm.</li></ol>
        ${q('lens-gauss-q', 'Uma lente divergente delgada tem f = −20 cm. Qual sinal deve ter f na equação de Gauss?', ['Positivo, pois todas as distâncias são positivas.', 'Negativo, pois a distância focal de lente divergente é negativa.', 'Zero, pois a imagem é virtual.', 'Não é possível definir o sinal do foco.'], 1, 'Na convenção adotada, a distância focal é positiva para lente convergente e negativa para lente divergente. Mantenha esse sinal ao substituir na equação.')}`;
      case 6: return `
        <p class="lead-text">A equação de Gauss calcula a posição da imagem. O <strong>aumento linear transversal</strong> compara a altura da imagem com a altura do objeto. Já a <strong>vergência</strong>, popularmente chamada de grau da lente, mede a capacidade de convergir ou divergir a luz.</p>
        <div class="formula-card formula-card-large"><div class="formula-caption">Aumento linear transversal</div><div class="formula-display">A = ${frac('i', 'o')} = −${frac('p′', 'p')}</div><p><strong>i</strong> é a altura da imagem e <strong>o</strong>, a altura do objeto. Se A for positivo, a imagem é direita; se for negativo, é invertida. O módulo de A informa quantas vezes a imagem fica maior ou menor.</p></div>
        <div class="formula-card formula-card-large"><div class="formula-caption">Vergência ou potência da lente</div><div class="formula-display">V = ${frac('1', 'f')}</div><p>A distância focal precisa estar em metros. A unidade é m⁻¹, chamada dioptria (di). Lente convergente: V &gt; 0. Lente divergente: V &lt; 0.</p></div>
        <h4>Exemplo: a lente de uma câmera</h4><p>A objetiva tem f = 10 cm e fotografa um objeto de 20 cm de altura a p = 80 cm.</p><div class="worked-example"><ol><li>${frac('1', '10')} = ${frac('1', '80')} + ${frac('1', 'p′')}.</li><li>${frac('1', 'p′')} = ${frac('1', '10')} − ${frac('1', '80')} = ${frac('7', '80')}, logo p′ ≈ 11,4 cm.</li><li>A = −${frac('11,4', '80')} ≈ −0,143. Assim, i = A · o ≈ −0,143 · 20 ≈ −2,86 cm.</li></ol><p>A imagem é real, invertida e menor; o sinal negativo da altura indica a inversão.</p></div>
        <h4>Dois exercícios do material</h4><div class="worked-example"><p><strong>1. Distância focal de 25 cm:</strong> f = 0,25 m. V = ${frac('1', '0,25')} = +4 di.</p><p><strong>2. Objeto a 20 cm e imagem direita com o dobro da altura:</strong> A = +2 = −p′/20, portanto p′ = −40 cm. Então ${frac('1', 'f')} = ${frac('1', '20')} + ${frac('1', '−40')} = ${frac('1', '40')}. Logo f = +40 cm = 0,40 m e V = +2,5 di.</p></div>
        <details class="extra-learning-card"><summary><strong>Equação dos fabricantes de lentes</strong></summary><p>Ela relaciona a vergência ao índice de refração relativo entre a lente e o meio externo e aos raios de curvatura das duas faces. Uma forma usada em óptica é:</p><div class="formula-display">V = ${frac('1', 'f')} = ( ${frac('nₗₑₙₜₑ', 'nₘₑᵢₒ')} − 1 ) · ( ${frac('1', 'R₁')} + ${frac('1', 'R₂')} )</div><p>Os raios R₁ e R₂ devem respeitar a convenção de sinais do curso; face convexa é positiva e côncava é negativa na convenção apresentada nos slides. Se a face for plana, seu raio de curvatura é infinito e o termo correspondente vale zero.</p></details>
        ${q('lens-vergence-q', 'Uma lente divergente tem f = −0,50 m. Qual é sua vergência?', ['+2 di', '−2 di', '+0,50 di', '−0,50 di'], 1, 'V = 1/f = 1/(−0,50) = −2 di. O sinal negativo indica que a lente é divergente.')}`;
      case 7: return `
        <p class="lead-text">O olho também é um sistema óptico. A luz entra pela córnea e pela pupila; o <strong>cristalino</strong>, uma lente convergente flexível, ajusta o foco. A imagem real é formada sobre a <strong>retina</strong>, que contém células sensíveis à luz.</p>
        <div class="interactive-panel"><label class="control-label" for="lensEyeDistance">Para onde você está olhando?<select id="lensEyeDistance"><option value="far">Objeto distante</option><option value="near">Objeto próximo</option></select></label><div id="lensEyeVisual">${svgEye('far')}</div><div class="note-card" id="lensEyeFeedback"><strong>Visão distante</strong><p>Os músculos ciliares ficam relaxados. O cristalino fica menos curvo, aumentando sua distância focal e diminuindo sua vergência.</p></div></div>
        <div class="lenses-element-list"><div><strong>Íris e pupila</strong><span>Regulam quanta luz entra no olho.</span></div><div><strong>Cristalino</strong><span>Altera a curvatura para focalizar objetos a distâncias diferentes.</span></div><div><strong>Retina</strong><span>Superfície sensível à luz onde se forma a imagem.</span></div></div>
        <h4>Acomodação visual</h4><p>A acomodação é a mudança na curvatura do cristalino para manter a imagem na retina. Ao olhar para algo próximo, o cristalino fica mais curvo, a distância focal diminui e a vergência aumenta. Para um olho normal no modelo escolar, o ponto próximo costuma ser tomado como 25 cm e objetos a mais de cerca de 10 m podem ser tratados como muito distantes.</p>
        <div class="formula-card"><div class="formula-caption">Amplitude de acomodação</div><div class="formula-display">a = ${frac('1', 'd')} − ${frac('1', 'D')}</div><p>d é a distância do ponto próximo e D é a distância do ponto remoto, ambas em metros. Para um ponto remoto muito distante, 1/D é aproximadamente zero; se d = 0,25 m, a ≈ 4 di.</p></div>
        ${q('lens-eye-q', 'O que acontece com o cristalino ao focalizar um objeto próximo?', ['Fica mais curvo e aumenta a vergência.', 'Fica plano e diminui a vergência.', 'Deixa de refratar a luz.', 'Move a retina para fora do olho.'], 0, 'Para a visão próxima, o cristalino aumenta sua curvatura. Isso aumenta a vergência e permite focalizar a imagem na retina.')}`;
      case 8: return `
        <p class="lead-text">Quando o sistema óptico do olho não focaliza a imagem sobre a retina, a visão pode ficar borrada. O tipo de correção depende da causa óptica. Selecione uma condição para ver uma explicação simples do modelo estudado.</p>
        <div class="interactive-panel"><label class="control-label" for="lensVisionCondition">Escolha a condição<select id="lensVisionCondition"><option value="myopia">Miopia</option><option value="hyperopia">Hipermetropia</option><option value="presbyopia">Presbiopia (vista cansada)</option><option value="astigmatism">Astigmatismo</option></select></label><div id="lensVisionVisual">${svgVision('myopia')}</div><div class="note-card" id="lensVisionFeedback"><strong>Miopia</strong><p>A imagem de objetos distantes tende a se formar antes da retina. A correção óptica usual usa uma lente divergente.</p></div></div>
        <div class="vision-correction-grid"><article class="concept-card"><h4>Miopia</h4><p>Objetos distantes ficam pouco nítidos; o foco tende a ficar antes da retina. Correção usual: lente divergente.</p></article><article class="concept-card"><h4>Hipermetropia</h4><p>O foco tenderia a ficar depois da retina; o olho precisa acomodar mais, inclusive para alguns objetos próximos. Correção usual: lente convergente.</p></article><article class="concept-card"><h4>Presbiopia</h4><p>A capacidade de acomodação diminui com a idade e o ponto próximo se afasta. Usa-se com frequência correção convergente para a visão próxima.</p></article><article class="concept-card"><h4>Astigmatismo</h4><p>Curvaturas diferentes em direções distintas dificultam que todas as direções focalizem no mesmo ponto. A correção pode usar lentes cilíndricas específicas.</p></article></div>
        <div class="note-card"><strong>Importante</strong><p>Este conteúdo explica o modelo físico estudado em sala. A escolha de lentes corretivas é individual e deve ser feita com avaliação profissional da visão.</p></div>
        ${q('lens-vision-q', 'Qual lente é usada, em geral, para corrigir a miopia?', ['Convergente', 'Divergente', 'Uma lente sem poder óptico', 'Sempre uma lente cilíndrica'], 1, 'Na miopia, o foco de objetos distantes tende a ocorrer antes da retina. Uma lente divergente reduz a convergência do sistema óptico.')}`;
      case 9:
        return `<p class="lead-text">Resolva as questões sem consultar o gabarito primeiro. A correção é feita pelo Estuda: ao verificar cada uma, você vê a resposta certa e a explicação.</p><div class="api-quiz" data-api-quiz="aula"></div>`;
      case 10:
        return `<p class="lead-text">Esta é uma lista complementar, fora do progresso obrigatório: exercícios de Física sorteados a cada nova prática, com questões autorais de óptica e exercícios de cálculo.</p><div class="api-quiz" data-api-quiz="pratica"></div>`;
      case 11: return `<section class="lesson-references lesson-reference-only"><span class="content-tag">CONSULTA LIVRE · FORA DO PROGRESSO</span><h3>Referências e fontes</h3><p>Use estas fontes para revisar conceitos, consultar esquemas de raios e comparar exemplos. A trilha de referências não precisa ser marcada como concluída e não altera o progresso da aula.</p><h4>Material fornecido</h4><ul><li><strong>Apresentação “Lentes” — Física, Prof. João Batista Flesch.</strong><span>Base da sequência de tópicos, convenção de sinais e exemplos resolvidos: equação de Gauss, câmera fotográfica, vergência e olho humano.</span></li></ul><h4>Leituras complementares</h4><ul><li><a href="https://www.todamateria.com.br/lentes-esfericas/" target="_blank" rel="noopener noreferrer">Toda Matéria — Lentes esféricas</a><span>Tipos de lentes, foco, formação de imagens, equação de Gauss, aumento linear e vergência.</span></li><li><a href="https://www.todamateria.com.br/lentes-convergentes-e-divergentes/" target="_blank" rel="noopener noreferrer">Toda Matéria — Lentes convergentes e divergentes</a><span>Comparação entre formatos, comportamento óptico e pontos focais.</span></li><li><a href="https://brasilescola.uol.com.br/fisica/lentes-esfericas.htm" target="_blank" rel="noopener noreferrer">Brasil Escola — Lentes esféricas</a><span>Elementos geométricos, raios notáveis, construção de imagens e fórmulas.</span></li><li><a href="https://brasilescola.uol.com.br/fisica/equacao-dos-pontos-conjugados.htm" target="_blank" rel="noopener noreferrer">Brasil Escola — Equação dos pontos conjugados</a><span>Entenda a equação de Gauss e os cálculos com distância do objeto, imagem e foco.</span></li><li><a href="https://brasilescola.uol.com.br/o-que-e/fisica/o-que-e-vergencia.htm" target="_blank" rel="noopener noreferrer">Brasil Escola — Vergência</a><span>Definição de vergência e sua relação com a distância focal e a dioptria.</span></li><li><a href="https://openstax.org/books/college-physics-2e/pages/25-6-image-formation-by-lenses" target="_blank" rel="noopener noreferrer">OpenStax — Image Formation by Lenses (em inglês)</a><span>Traçado de raios, formação de imagens reais e virtuais, aumento e equações de lentes delgadas.</span></li><li><a href="https://openstax.org/books/college-physics-2e/pages/26-1-physics-of-the-eye" target="_blank" rel="noopener noreferrer">OpenStax — Physics of the Eye (em inglês)</a><span>Formação de imagens na retina e acomodação visual.</span></li><li><a href="https://portaldoprofessor.mec.gov.br/fichaTecnicaColecaoAula.html?id=597" target="_blank" rel="noopener noreferrer">MEC — Portal do Professor: Óptica geométrica</a><span>Sequência didática sobre lentes, instrumentos ópticos e aplicações cotidianas.</span></li></ul></section>`;
      default: return '';
    }
  };

  window.bindLensesStepEvents = function (container, topicId, stepIndex) {
    if (topicId === 'lentes' && stepIndex === 1) {
      const gallery = container.querySelector('#lensShapeGallery');
      if (gallery) gallery.querySelectorAll('.lens-shape-card').forEach((card) => card.addEventListener('click', () => {
        gallery.querySelectorAll('.lens-shape-card').forEach((other) => other.classList.toggle('active', other === card));
        const name = card.dataset.lensName;
        const thin = card.dataset.kind === 'delgada';
        const feedback = container.querySelector('#lensShapeFeedback');
        feedback.innerHTML = `<strong>${esc(name)}</strong><p>${thin ? 'Esta forma possui, no modelo comum no ar, o centro mais espesso e as bordas mais delgadas; se o índice da lente for maior que o do meio externo, tende a ser convergente.' : 'Esta forma possui, no modelo comum no ar, o centro mais fino e as bordas mais espessas; se o índice da lente for maior que o do meio externo, tende a ser divergente.'} O comportamento pode se inverter quando a lente está num meio com índice maior que o da própria lente.</p>`;
      }));
    }
    if (topicId === 'lentes' && stepIndex === 2) {
      const select = container.querySelector('#lensMediumRelation');
      const update = () => {
        const converging = select.value === 'lensMore';
        container.querySelector('#lensBehaviorVisual').innerHTML = svgLensBehavior(converging);
        container.querySelector('#lensBehaviorFeedback').innerHTML = converging ? '<strong>Índice da lente maior que o do meio externo.</strong><p>No caso de uma lente de bordas delgadas, os raios paralelos se aproximam e se encontram no foco: comportamento convergente.</p>' : '<strong>Índice da lente menor que o do meio externo.</strong><p>A refração pode inverter o comportamento: uma lente de bordas delgadas passa a divergir os raios paralelos, enquanto a de bordas espessas pode convergir.</p>';
      };
      select.addEventListener('change', update);
      update();
    }
    if (topicId === 'lentes' && stepIndex === 3) {
      const ruleInfo = {
        parallel: ['Raio paralelo ao eixo', 'Depois da lente convergente, o raio segue na direção do foco principal imagem F′.'],
        focus: ['Raio que passa pelo foco objeto', 'Ao atravessar a lente convergente, emerge paralelo ao eixo principal.'],
        center: ['Raio pelo centro óptico', 'No modelo de lente delgada, o raio atravessa o centro óptico e segue praticamente sem desvio.'],
        antiprincipal: ['Pontos antiprincipais A e A′', 'Os pontos A e A′ ficam a duas distâncias focais do centro óptico. A relação geométrica ajuda a localizar imagens de mesmo tamanho.']
      };
      const buttons = container.querySelectorAll('[data-ray-rule]');
      buttons.forEach((button) => button.addEventListener('click', () => {
        buttons.forEach((other) => other.classList.toggle('active', other === button));
        container.querySelector('#lensRayRuleVisual').innerHTML = svgRayRule(button.dataset.rayRule);
        const info = ruleInfo[button.dataset.rayRule];
        container.querySelector('#lensRayRuleDescription').innerHTML = `<strong>${info[0]}</strong><p>${info[1]}</p>`;
      }));
    }
    if (topicId === 'lentes' && stepIndex === 4) {
      const type = container.querySelector('#lensImageType');
      const distance = container.querySelector('#lensObjectDistance');
      const distanceLabel = container.querySelector('#lensObjectDistanceValue');
      const redraw = () => {
        const ratio = Number(distance.value);
        const result = svgImageFormation(type.value, ratio);
        distanceLabel.textContent = `${ratio.toFixed(2).replace('.', ',')} f`;
        container.querySelector('#lensImageVisual').innerHTML = result.svg;
        container.querySelector('#lensImageStats').textContent = result.metrics;
        container.querySelector('#lensImageDescription').innerHTML = `<strong>${result.description}</strong><p>O resultado usa a equação das lentes delgadas. Observe o lado em que a imagem aparece, a orientação e o tamanho relativo ao objeto.</p>`;
      };
      [type, distance].forEach((el) => el.addEventListener('input', redraw));
      [type].forEach((el) => el.addEventListener('change', redraw));
      redraw();
    }
    if (topicId === 'lentes' && stepIndex === 7) {
      const select = container.querySelector('#lensEyeDistance');
      const update = () => {
        const near = select.value === 'near';
        container.querySelector('#lensEyeVisual').innerHTML = svgEye(near ? 'near' : 'far');
        container.querySelector('#lensEyeFeedback').innerHTML = near ? '<strong>Visão próxima</strong><p>Os músculos ciliares se contraem, deixando o cristalino mais curvo. A distância focal diminui e a vergência aumenta, ajudando a imagem a continuar sobre a retina.</p>' : '<strong>Visão distante</strong><p>Os músculos ciliares ficam relaxados. O cristalino fica menos curvo, a distância focal aumenta e a vergência diminui.</p>';
      };
      select.addEventListener('change', update);
      update();
    }
    if (topicId === 'lentes' && stepIndex === 8) {
      const select = container.querySelector('#lensVisionCondition');
      const info = {
        myopia: ['Miopia', 'A imagem de objetos distantes tende a se formar antes da retina. A correção óptica usual usa uma lente divergente.'],
        hyperopia: ['Hipermetropia', 'O foco tende a ficar depois da retina. Uma lente convergente aumenta a convergência do sistema óptico e ajuda a levar a imagem à retina.'],
        presbyopia: ['Presbiopia (vista cansada)', 'A capacidade de acomodação diminui, tornando difícil focalizar objetos próximos. A correção para perto costuma usar lente convergente.'],
        astigmatism: ['Astigmatismo', 'A curvatura da córnea ou de outras superfícies ópticas faz com que diferentes direções não focalizem da mesma forma. A correção pode usar lentes cilíndricas específicas.']
      };
      const update = () => {
        const key = select.value;
        container.querySelector('#lensVisionVisual').innerHTML = svgVision(key);
        const text = info[key];
        container.querySelector('#lensVisionFeedback').innerHTML = `<strong>${text[0]}</strong><p>${text[1]}</p>`;
      };
      select.addEventListener('change', update);
      update();
    }
  };
})();
