/*
 * Conteúdo da aula infantil “Alfabeto e Letras”.
 * Edite aqui títulos, instruções, exemplos, figuras e perguntas.
 * Os caminhos dos MP3s ficam em literacy-audio.js; a lógica fica em script.js.
 */
(function () {
  const escapeHtml = (value) => String(value).replace(/[&<>"']/g, (character) => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[character]));

  const letters = [
    ['A', 'a', 'avião'], ['B', 'bê', 'bola'], ['C', 'cê', 'casa'], ['D', 'dê', 'dado'], ['E', 'é', 'elefante'],
    ['F', 'efe', 'foca'], ['G', 'gê', 'gato'], ['H', 'agá', 'hora'], ['I', 'i', 'igreja'], ['J', 'jota', 'janela'],
    ['K', 'cá', 'kiwi'], ['L', 'ele', 'lua'], ['M', 'eme', 'mala'], ['N', 'ene', 'navio'], ['O', 'ó', 'ovo'],
    ['P', 'pê', 'pato'], ['Q', 'quê', 'queijo'], ['R', 'erre', 'rato'], ['S', 'esse', 'sapo'], ['T', 'tê', 'tatu'],
    ['U', 'u', 'uva'], ['V', 'vê', 'vaca'], ['W', 'dáblio', 'waffle'], ['X', 'xis', 'xícara'], ['Y', 'ípsilon', 'yakisoba'], ['Z', 'zê', 'zebra']
  ];
  const vowels = new Set(['A', 'E', 'I', 'O', 'U']);
  const pictures = {
    A: '✈️', B: '⚽', C: '🏠', D: '🎲', E: '🐘', F: '🦭', G: '🐱', H: '🕒', I: '⛪',
    J: '🪟', K: '🥝', L: '🌙', M: '🧳', N: '🚢', O: '🥚', P: '🦆', Q: '🧀', R: '🐀',
    S: '🐸', T: '🦔', U: '🍇', V: '🐄', W: '🧇', X: '☕', Y: '🥢', Z: '🦓'
  };

  function shuffle(list) {
    const result = [...list];
    for (let i = result.length - 1; i > 0; i -= 1) {
      const j = Math.floor(Math.random() * (i + 1));
      [result[i], result[j]] = [result[j], result[i]];
    }
    return result;
  }

  function letterCard(letter, compact = false) {
    const item = letters.find(([character]) => character === letter);
    if (!item) return '';
    const [character, , example] = item;
    return `<button type="button" class="alphabet-letter-button${compact ? ' compact-letter' : ''}" data-audio-letter="${character}" aria-label="Ouvir a letra ${character}, maiúscula e minúscula, exemplo ${example}" aria-pressed="false">
      <span class="letter-picture" aria-hidden="true">${pictures[character] || '🔤'}</span>
      <span class="letter-glyph-pair"><span class="letter-glyph">${character}</span><span class="letter-lowercase" aria-hidden="true">${character.toLowerCase()}</span></span>
      <span class="letter-example">${example}</span>
      <span class="letter-speaker" aria-hidden="true">🔊 Ouvir</span>
    </button>`;
  }

  function instructionCard(title, audioKey, buttonText = '🔊 Ouvir instrução', emoji = '🔊') {
    return `<div class="literacy-welcome-card literacy-instruction-card">
      <span class="literacy-emoji" aria-hidden="true">${emoji}</span>
      <div><h4>${title}</h4></div>
      <button type="button" class="literacy-speak-prompt" data-audio-clip="${escapeHtml(audioKey)}">${buttonText}</button>
    </div>`;
  }

  function categoryBanner(title, subtitle, emoji, kind) {
    return `<div class="literacy-category-banner ${kind}">
      <span class="literacy-category-emoji" aria-hidden="true">${emoji}</span>
      <div><strong>${title}</strong><span>${subtitle}</span></div>
    </div>`;
  }

  function choiceQuestion(id, prompt, sourceChoices, correct, explanation, audioKey = '', randomizeChoices = false) {
    const choices = randomizeChoices ? shuffle(sourceChoices) : sourceChoices;
    const options = choices.map((choice) => {
      const visual = Boolean(choice.emoji);
      const accessibleLabel = choice.accessibleLabel || choice.label;
      return `<button type="button" class="alphabet-choice${visual ? ' alphabet-choice-visual' : ''}" data-choice="${escapeHtml(choice.value)}" aria-label="${escapeHtml(accessibleLabel)}" aria-pressed="false">
        ${visual ? `<span class="alphabet-choice-emoji" aria-hidden="true">${choice.emoji}</span><span class="alphabet-choice-label">${escapeHtml(choice.label || '')}</span>` : `<span>${escapeHtml(choice.label)}</span>${choice.example ? `<small>${escapeHtml(choice.example)}</small>` : ''}`}
      </button>`;
    }).join('');
    return `<div class="alphabet-activity" data-alphabet-question="${escapeHtml(id)}" data-correct="${escapeHtml(correct)}" data-explanation="${escapeHtml(explanation)}">
      <div class="literacy-question-prompt"><p>${escapeHtml(prompt)}</p>${audioKey ? `<button type="button" class="literacy-speak-prompt" data-audio-clip="${escapeHtml(audioKey)}">🔊 Ouvir pergunta</button>` : ''}</div>
      <div class="alphabet-choice-grid">${options}</div>
      <div class="alphabet-feedback" hidden aria-live="polite"></div>
      <button type="button" class="alphabet-retry secondary-button" hidden>↻ Tentar novamente</button>
    </div>`;
  }

  function orderActivity({ order, scrambled, title, emoji = '🧩', instruction, success, retry }) {
    return `<div class="alphabet-order-card letter-order-activity" data-correct-order="${order}" data-order-success="${escapeHtml(success)}" data-order-retry="${escapeHtml(retry)}">
      <div class="order-title"><span aria-hidden="true">${emoji}</span><div><h4>${title}</h4><p>${instruction}</p></div></div>
      <div class="order-bank">${scrambled.map((letter) => `<button type="button" class="order-letter" data-order-letter="${letter}" aria-label="Escolher letra ${letter}">${letter}</button>`).join('')}</div>
      <div class="order-answer-row"><span class="order-caption">Sua ordem</span><div class="order-slots" aria-live="polite">${Array.from(order).map(() => '<span>?</span>').join('')}</div></div>
      <div class="order-actions"><button type="button" class="secondary-button order-reset">Tentar de novo</button><button type="button" class="primary-button order-check" disabled>Conferir ordem</button></div>
      <div class="alphabet-feedback order-feedback" hidden aria-live="polite"></div>
    </div>`;
  }

  function renderStep(index) {
    // PARTE 1 — Cartões neutros; o verde é reservado ao cartão cujo MP3 está tocando.
    if (index === 0) return `
      ${instructionCard('Toque em uma letra para ouvir o nome e um exemplo.', 'intro', '🔊 Como brincar', '🔤')}
      <section class="letter-case-intro" aria-label="Como as letras podem ser escritas">
        <div class="letter-case-copy"><strong>Uma letra pode aparecer de dois jeitos</strong><p>A letra grande é <b>maiúscula</b>. A letra pequena é <b>minúscula</b>. O nome da letra continua o mesmo.</p></div>
        <div class="letter-case-examples" aria-label="Exemplos: A e a, B e b, M e m">
          <div class="letter-case-example"><span>A</span><span>a</span></div>
          <div class="letter-case-example"><span>B</span><span>b</span></div>
          <div class="letter-case-example"><span>M</span><span>m</span></div>
        </div>
      </section>
      <div class="alphabet-tiles">${letters.map(([letter]) => letterCard(letter, false)).join('')}</div>
      <p class="literacy-note">Olhe a figura, veja as duas formas da letra e toque no cartão para ouvir.</p>`;

    // PARTE 2 — Destaque é feito no cabeçalho da categoria, não no estado permanente dos cartões.
    if (index === 1) return `
      ${categoryBanner('As 5 vogais', 'A · E · I · O · U', '🎵', 'vowels-banner')}
      ${instructionCard('Escute cada vogal. Depois, tente encontrar uma vogal nas palavras que você conhece.', 'vowels-instruction', '🔊 Ouvir explicação', '🗣️')}
      <div class="vowel-banner" aria-label="As cinco vogais"><span>A</span><span>E</span><span>I</span><span>O</span><span>U</span></div>
      <div class="alphabet-tiles alphabet-tiles-five">${['A', 'E', 'I', 'O', 'U'].map((letter) => letterCard(letter)).join('')}</div>
      ${choiceQuestion('vowel-start', 'Qual vogal aparece no começo de UVA?', [
        { value: 'A', label: 'A', example: 'avião' }, { value: 'E', label: 'E', example: 'elefante' }, { value: 'U', label: 'U', example: 'uva' }
      ], 'U', 'Muito bem! UVA começa com a vogal U.', 'quiz-vowel-start')}
      ${choiceQuestion('vowel-recognition', 'Encontre uma vogal.', [
        { value: 'M', label: 'M' }, { value: 'O', label: 'O' }, { value: 'T', label: 'T' }
      ], 'O', 'Isso mesmo! O é uma vogal. As cinco vogais são A, E, I, O e U.', 'quiz-vowel-recognize')}`;

    // PARTE 3 — Consoantes apenas, com exemplos visuais e perguntas curtas.
    if (index === 2) {
      const consonants = letters.filter(([letter]) => !vowels.has(letter)).map(([letter]) => letter);
      return `
        ${categoryBanner('As consoantes', 'São 21 letras do alfabeto: todas, menos A, E, I, O e U.', '🧩', 'consonants-banner')}
        <div class="consonant-learning-note"><span class="consonant-count">21</span><div><strong>As outras letras também são importantes!</strong><p>B, C, D, F, G, H, J, K, L, M, N, P, Q, R, S, T, V, W, X, Y e Z são consoantes. Toque em cada cartão, escute o nome e observe a palavra que começa com essa letra.</p></div></div>
        ${instructionCard('Vamos conhecer as consoantes. Toque nas letras para ouvir o nome e um exemplo.', 'consonants-instruction', '🔊 Ouvir explicação', '🗣️')}
        <div class="alphabet-tiles consonant-tiles">${consonants.map((letter) => letterCard(letter)).join('')}</div>
        ${choiceQuestion('consonant-start', 'Qual letra começa a palavra BOLA?', [
          { value: 'B', label: 'B' }, { value: 'M', label: 'M' }, { value: 'S', label: 'S' }
        ], 'B', 'BOLA começa com a consoante B.', 'quiz-consonant-start')}
        ${choiceQuestion('consonant-picture', 'Qual figura começa com o som de G em GATO?', [
          { value: 'G', label: 'G', emoji: '🐱', accessibleLabel: 'Gato, letra G' },
          { value: 'S', label: 'S', emoji: '🐸', accessibleLabel: 'Sapo, letra S' },
          { value: 'B', label: 'B', emoji: '⚽', accessibleLabel: 'Bola, letra B' }
        ], 'G', 'GATO começa com a consoante G.', 'quiz-consonant-g')}`;
    }

    // PARTE 4 — Sequência alfabética simples.
    if (index === 3) return `
      ${instructionCard('O alfabeto tem 26 letras. Veja a ordem e toque em qualquer letra para ouvir.', 'order-instruction', '🔊 Ouvir instrução', '🧩')}
      <section class="alphabet-sequence-panel"><h4>O alfabeto de A até Z</h4><p>As letras aparecem sempre nesta ordem.</p><div class="alphabet-sequence-board">${letters.map(([letter]) => `<button type="button" class="alphabet-sequence-letter" data-audio-letter="${letter}" aria-label="Ouvir letra ${letter}" aria-pressed="false">${letter}<small>${letter.toLowerCase()}</small></button>`).join('')}</div></section>
      ${orderActivity({
        order: 'ABC', scrambled: ['C', 'A', 'B'], title: 'Agora, organize A, B e C', emoji: '🔤',
        instruction: 'Toque nas letras: primeiro a que vem antes, depois a próxima.',
        success: 'Muito bem! A ordem é A, depois B e depois C.',
        retry: 'Vamos de novo. Primeiro vem A, depois B e depois C.'
      })}
      ${instructionCard('Ouça o alfabeto de A até Z.', 'alphabet-sequence', '▶ Ouvir alfabeto', '🎶')}`;

    // PARTE 5 — Revisão variada: ouvir, reconhecer figuras, distinguir vogais/consoantes e ordenar.
    return `
      ${categoryBanner('Hora de praticar!', 'Ouça, observe e escolha. Você pode tentar novamente.', '🌟', 'practice-banner')}
      ${instructionCard('Escute cada pergunta e escolha uma resposta.', 'practice-instruction', '🔊 Ouvir instrução', '👂')}
      ${choiceQuestion('practice-listen-a', 'Ouça o áudio. Qual letra você ouviu?', [
        { value: 'A', label: 'A', emoji: '✈️', accessibleLabel: 'Avião, alternativa A' },
        { value: 'O', label: 'O', emoji: '🥚', accessibleLabel: 'Ovo, alternativa O' },
        { value: 'U', label: 'U', emoji: '🍇', accessibleLabel: 'Uva, alternativa U' }
      ], 'A', 'Você ouviu a letra A. A de avião!', 'quiz-letter-a', true)}
      ${choiceQuestion('practice-picture-m', 'Qual figura começa com M?', [
        { value: 'M', label: 'M', emoji: '🧳', accessibleLabel: 'Mala, letra M' },
        { value: 'B', label: 'B', emoji: '⚽', accessibleLabel: 'Bola, letra B' },
        { value: 'V', label: 'V', emoji: '🐄', accessibleLabel: 'Vaca, letra V' }
      ], 'M', 'MALA começa com M.', 'quiz-letter-m', true)}
      ${choiceQuestion('practice-first-vowel', 'Qual figura começa com a vogal E?', [
        { value: 'I', label: 'I', emoji: '⛪', accessibleLabel: 'Igreja, letra I' },
        { value: 'E', label: 'E', emoji: '🐘', accessibleLabel: 'Elefante, letra E' },
        { value: 'A', label: 'A', emoji: '✈️', accessibleLabel: 'Avião, letra A' }
      ], 'E', 'ELEFANTE começa com a vogal E.', 'quiz-letter-e', true)}
      ${choiceQuestion('practice-consonant-s', 'Qual letra começa SAPO?', [
        { value: 'A', label: 'A' }, { value: 'S', label: 'S' }, { value: 'O', label: 'O' }
      ], 'S', 'SAPO começa com a consoante S.', 'quiz-consonant-s', true)}
      ${choiceQuestion('practice-vowel-or-consonant', 'Toque em uma consoante.', [
        { value: 'U', label: 'U' }, { value: 'L', label: 'L' }, { value: 'E', label: 'E' }
      ], 'L', 'L é uma consoante. A, E, I, O e U são as vogais.', 'quiz-consonant-choice', true)}
      <section class="letter-case-intro practice-case-intro" aria-label="Revisão de letra maiúscula e minúscula">
        <div class="letter-case-copy"><strong>Olhe as letras grandes e pequenas</strong><p>A grande é <b>maiúscula</b> e a pequena é <b>minúscula</b>. A e a são a mesma letra, escrita de dois jeitos.</p></div>
        <div class="letter-case-examples" aria-label="A e a, B e b, M e m"><div class="letter-case-example"><span>A</span><span>a</span></div><div class="letter-case-example"><span>B</span><span>b</span></div><div class="letter-case-example"><span>M</span><span>m</span></div></div>
      </section>
      ${choiceQuestion('practice-same-letter', 'Qual cartão mostra A maiúscula e depois a minúscula a?', [
        { value: 'Aa', label: 'A a' }, { value: 'aA', label: 'a A' }, { value: 'Ab', label: 'A b' }
      ], 'Aa', 'Muito bem! A é maiúscula e a é minúscula. As duas formas representam a mesma letra.', 'quiz-uppercase-lowercase', true)}
      ${orderActivity({
        order: 'LMN', scrambled: ['N', 'L', 'M'], title: 'Desafio da ordem', emoji: '🧩',
        instruction: 'Coloque estas três letras na ordem em que aparecem no alfabeto.',
        success: 'Muito bem! Depois de L vem M, e depois vem N.',
        retry: 'Tente outra vez: depois de L vem M, e depois vem N.'
      })}
      <div class="literacy-finish-card"><span aria-hidden="true">🌟🎉🌈</span><h4>Você conseguiu!</h4><p>Você ouviu, observou e praticou. Parabéns!</p><button type="button" class="literacy-speak-prompt" data-audio-clip="congratulations">🔊 Ouvir parabéns</button></div>`;
  }

  window.LITERACY_CONTENT = { renderStep };
})();
