-- Conteúdo inicial do Estuda (#024): catálogo e questões do site modelo. Gerado por scripts/conteudo/gerar_conteudo.py; não editar à mão.
-- Migration repetível, em local próprio (db/conteudo): roda na aplicação e no ponta a ponta, não nos testes
-- automatizados. Idempotente: só insere o que falta (ON CONFLICT DO NOTHING / NOT EXISTS). Questões já
-- carregadas não são alteradas aqui: questão usada em tentativa muda por nova versão (#020).
-- Teoria, simulações, atividades de alfabetização e questões adaptadas do ENEM ficam no site (estuda-web).

INSERT INTO tb_etapa_ensino (nome, ordem) VALUES ('Ensino Fundamental', 1), ('Ensino Médio', 2)
ON CONFLICT DO NOTHING;

INSERT INTO tb_ano_escolar (etapa_ensino_id, nome, ordem)
SELECT e.id, a.nome, a.ordem FROM (VALUES
    ('Ensino Fundamental', '1º ano', 1),
    ('Ensino Fundamental', '2º ano', 2),
    ('Ensino Fundamental', '3º ano', 3),
    ('Ensino Fundamental', '4º ano', 4),
    ('Ensino Fundamental', '5º ano', 5),
    ('Ensino Fundamental', '6º ano', 6),
    ('Ensino Fundamental', '7º ano', 7),
    ('Ensino Fundamental', '8º ano', 8),
    ('Ensino Fundamental', '9º ano', 9),
    ('Ensino Médio', '1º ano', 1),
    ('Ensino Médio', '2º ano', 2),
    ('Ensino Médio', '3º ano', 3)
) AS a (etapa, nome, ordem) JOIN tb_etapa_ensino e ON e.nome = a.etapa
ON CONFLICT DO NOTHING;

INSERT INTO tb_disciplina (ano_escolar_id, nome, ordem)
SELECT an.id, d.nome, d.ordem FROM (VALUES
    ('Ensino Fundamental', '1º ano', 'Língua Portuguesa', 1),
    ('Ensino Fundamental', '1º ano', 'Matemática', 2),
    ('Ensino Fundamental', '1º ano', 'Ciências da Natureza', 3),
    ('Ensino Fundamental', '1º ano', 'História', 4),
    ('Ensino Fundamental', '1º ano', 'Geografia', 5),
    ('Ensino Médio', '3º ano', 'Matemática', 1),
    ('Ensino Médio', '3º ano', 'Física', 2),
    ('Ensino Médio', '3º ano', 'Sistemas de Microcontroladores', 3)
) AS d (etapa, ano, nome, ordem)
JOIN tb_etapa_ensino e ON e.nome = d.etapa
JOIN tb_ano_escolar an ON an.etapa_ensino_id = e.id AND an.nome = d.ano
ON CONFLICT DO NOTHING;

INSERT INTO tb_aula (disciplina_id, chave, titulo, descricao, ordem, situacao, publicada_em)
SELECT di.id, x.chave, x.titulo, x.descricao, x.ordem, 'PUBLICADO', now() FROM (VALUES
    ('Ensino Fundamental', '1º ano', 'Língua Portuguesa', 'alfabeto-e-letras', 'Alfabeto e Letras', 'Sons das letras, vogais e consoantes, ordem alfabética.', 1),
    ('Ensino Médio', '3º ano', 'Física', 'refracao-da-luz', 'Refração da Luz', 'Entenda como a luz se comporta ao passar de um meio para outro, explore as leis da refração e pratique com atividades interativas.', 1),
    ('Ensino Médio', '3º ano', 'Física', 'lentes', 'Lentes', 'Lentes esféricas, focos e raios notáveis, construção de imagens, equação de Gauss, vergência, olho humano e defeitos de visão.', 2)
) AS x (etapa, ano, disciplina, chave, titulo, descricao, ordem)
JOIN tb_etapa_ensino e ON e.nome = x.etapa
JOIN tb_ano_escolar an ON an.etapa_ensino_id = e.id AND an.nome = x.ano
JOIN tb_disciplina di ON di.ano_escolar_id = an.id AND di.nome = x.disciplina
ON CONFLICT DO NOTHING;

-- Referências e fontes de cada aula (só consulta).
INSERT INTO tb_material_didatico (aula_id, tipo, titulo, conteudo, url, ordem)
SELECT a.id, 'REFERENCIA', m.titulo, m.citacao, m.url, m.ordem FROM (VALUES
    ('refracao-da-luz', 'Apresentação “Refração da Luz”', 'FLESCH, João Batista. Refração da Luz. Física (apresentação de aula).', NULL, 1),
    ('refracao-da-luz', 'INEP — ENEM 2014: provas e gabaritos', NULL, 'https://www.gov.br/inep/pt-br/areas-de-atuacao/avaliacao-e-exames-educacionais/enem/provas-e-gabaritos/2014', 2),
    ('refracao-da-luz', 'INEP — ENEM 2014 PPL, prova do primeiro dia (PDF)', NULL, 'https://download.inep.gov.br/educacao_basica/enem/provas/2014/2014_PPL_PV_D1_CD3.pdf', 3),
    ('refracao-da-luz', 'INEP — ENEM 2015: provas e gabaritos', NULL, 'https://www.gov.br/inep/pt-br/areas-de-atuacao/avaliacao-e-exames-educacionais/enem/provas-e-gabaritos/2015', 4),
    ('refracao-da-luz', 'INEP — ENEM 2018, caderno 5 amarelo ampliado (PDF)', NULL, 'https://download.inep.gov.br/educacao_basica/enem/provas/2018/2DIA_AMPLIADA_05_AMARELO_BAIXA.pdf', 5),
    ('refracao-da-luz', 'INEP — ENEM 2022 reaplicação/PPL, prova ampliada (PDF)', NULL, 'https://download.inep.gov.br/enem/provas_e_gabaritos/2022_PV_reaplicacao_PPL_D2_CD6_ampliada.pdf', 6),
    ('refracao-da-luz', 'INEP — ENEM 2022 reaplicação/PPL, prova superampliada (PDF)', NULL, 'https://download.inep.gov.br/enem/provas_e_gabaritos/2022_PV_reaplicacao_PPL_D2_CD6_superampliada.pdf', 7),
    ('refracao-da-luz', 'Toda Matéria — Refração da luz', NULL, 'https://www.todamateria.com.br/refracao-da-luz/', 8),
    ('refracao-da-luz', 'Brasil Escola — A refração da luz', NULL, 'https://brasilescola.uol.com.br/fisica/a-refracao-luz.htm', 9),
    ('refracao-da-luz', 'Brasil Escola — Índice de refração', NULL, 'https://brasilescola.uol.com.br/fisica/indice-de-refracao.htm', 10),
    ('refracao-da-luz', 'UFMG — Sala de Demonstrações de Física: Reflexão Total', NULL, 'https://salademo.lcc.ufmg.br/artigos/ver/84/7.-Reflexao-Total', 11),
    ('refracao-da-luz', 'OpenStax — Total Internal Reflection (em inglês)', NULL, 'https://openstax.org/books/college-physics/pages/25-4-total-internal-reflection', 12),
    ('lentes', 'Apresentação “Lentes”', 'FLESCH, João Batista. Lentes. Física (apresentação de aula).', NULL, 1),
    ('lentes', 'Toda Matéria — Lentes esféricas', NULL, 'https://www.todamateria.com.br/lentes-esfericas/', 2),
    ('lentes', 'Toda Matéria — Lentes convergentes e divergentes', NULL, 'https://www.todamateria.com.br/lentes-convergentes-e-divergentes/', 3),
    ('lentes', 'Brasil Escola — Lentes esféricas', NULL, 'https://brasilescola.uol.com.br/fisica/lentes-esfericas.htm', 4),
    ('lentes', 'Brasil Escola — Equação dos pontos conjugados', NULL, 'https://brasilescola.uol.com.br/fisica/equacao-dos-pontos-conjugados.htm', 5),
    ('lentes', 'Brasil Escola — Vergência', NULL, 'https://brasilescola.uol.com.br/o-que-e/fisica/o-que-e-vergencia.htm', 6),
    ('lentes', 'OpenStax — Image Formation by Lenses (em inglês)', NULL, 'https://openstax.org/books/college-physics-2e/pages/25-6-image-formation-by-lenses', 7),
    ('lentes', 'OpenStax — Physics of the Eye (em inglês)', NULL, 'https://openstax.org/books/college-physics-2e/pages/26-1-physics-of-the-eye', 8),
    ('lentes', 'MEC — Portal do Professor: Óptica geométrica', NULL, 'https://portaldoprofessor.mec.gov.br/fichaTecnicaColecaoAula.html?id=597', 9)
) AS m (chave, titulo, citacao, url, ordem) JOIN tb_aula a ON a.chave = m.chave
ON CONFLICT DO NOTHING;

-- Questões fixas das aulas (RN-022), corrigidas pela API (RN-026).
INSERT INTO tb_questao (formato, uso, disciplina_id, aula_id, ordem, enunciado, explicacao, estrutura, gabarito, situacao, publicada_em)
SELECT 'MULTIPLA_ESCOLHA', 'AULA', a.disciplina_id, a.id, q.ordem, q.enunciado, q.explicacao, q.estrutura::jsonb, q.gabarito::jsonb, 'PUBLICADO', now()
FROM (VALUES
    ('refracao-da-luz', 1, 'O que caracteriza a refração da luz?', 'O que define a refração é a mudança da velocidade quando a luz passa de um meio para outro. A direção também pode mudar, mas isso não acontece quando o raio chega perpendicularmente à superfície.', '{"alternativas": ["A luz sempre volta para o meio de origem.", "A luz passa para outro meio e sua velocidade muda.", "A luz deixa de transportar energia.", "A luz necessariamente se transforma em calor."]}', '{"correta": "B"}'),
    ('refracao-da-luz', 2, 'Qual relação define o índice de refração absoluto?', 'O índice absoluto é a velocidade da luz no vácuo dividida pela velocidade da luz no meio: n = [[frac:c|v]]. As duas velocidades devem estar na mesma unidade.', '{"alternativas": ["n = [[frac:v|c]]", "n = c · v", "n = [[frac:c|v]]", "n = c + v"]}', '{"correta": "C"}'),
    ('refracao-da-luz', 3, 'Qual grandeza permanece constante quando a luz passa de um meio para outro?', 'A frequência permanece constante porque está ligada à fonte que emite a luz. A velocidade muda no novo meio; por isso, o comprimento de onda também muda.', '{"alternativas": ["A frequência", "A velocidade", "O comprimento de onda", "O índice de refração"]}', '{"correta": "A"}'),
    ('refracao-da-luz', 4, 'O que afirma a primeira lei da refração?', 'Imagine o desenho dos raios feito em uma mesma folha plana. A primeira lei diz que o raio que chega, o raio que atravessa e a normal ficam nesse mesmo plano.', '{"alternativas": ["O raio refratado é sempre perpendicular à superfície.", "O raio incidente, o raio refratado e a normal pertencem ao mesmo plano.", "O ângulo de incidência é sempre igual ao de refração.", "A frequência muda ao atravessar um meio."]}', '{"correta": "B"}'),
    ('refracao-da-luz', 5, 'Um raio passa do ar para o vidro (n₁ = 1,00; n₂ = 1,50) com incidência de 30°. Qual é aproximadamente o ângulo de refração?', 'Pela Lei de Snell-Descartes, 1,00 · sen(30°) = 1,50 · sen(r). Como sen(30°) = 0,5, obtemos sen(r) = [[frac:0,5|1,5]] ≈ 0,333. O arco-seno de 0,333 dá r ≈ 19,5°.', '{"alternativas": ["10°", "19,5°", "30°", "48°"]}', '{"correta": "B"}'),
    ('refracao-da-luz', 6, 'A luz vai do vidro (n = 1,50) para o ar (n = 1,00) com incidência de 50°. O que acontece?', 'Para vidro-ar, o ângulo limite é aproximadamente 41,8°. Como 50° é maior que esse limite, não existe raio refratado saindo para o ar; a luz é refletida de volta para o vidro.', '{"alternativas": ["O raio se aproxima da normal e atravessa o ar.", "O raio refratado forma um ângulo de 50°.", "Ocorre reflexão total interna, pois a incidência supera o ângulo limite.", "A velocidade da luz no vidro aumenta."]}', '{"correta": "C"}'),
    ('refracao-da-luz', 7, 'Quais condições são necessárias para haver reflexão total interna?', 'São necessárias duas condições ao mesmo tempo: a luz tenta sair do meio de maior índice para um de menor índice, e o ângulo de incidência é maior que o ângulo limite.', '{"alternativas": ["A luz deve passar de menor para maior índice, com qualquer ângulo.", "A luz deve ir de maior para menor índice e a incidência deve superar o ângulo limite.", "A luz precisa incidir perpendicularmente à superfície.", "Os dois meios devem ter o mesmo índice de refração."]}', '{"correta": "B"}'),
    ('refracao-da-luz', 8, 'Qual expressão representa o índice de refração do meio 1 em relação ao meio 2?', 'O índice relativo do meio 1 em relação ao meio 2 pode ser calculado dividindo o índice absoluto do meio 1 pelo do meio 2. Também equivale à velocidade no meio 2 dividida pela velocidade no meio 1.', '{"alternativas": ["n₁,₂ = [[frac:n₁|n₂]] = [[frac:v₂|v₁]]", "n₁,₂ = n₁ · n₂", "n₁,₂ = [[frac:v₁|v₂]]", "n₁,₂ = c · v₁"]}', '{"correta": "A"}'),
    ('refracao-da-luz', 9, 'No exemplo, a luz passa do ar para o vidro (n = √2) com incidência de 45°. Qual é o ângulo de refração?', 'A lei dá 1 · sen(45°) = √2 · sen(r). Como sen(45°) = [[frac:√2|2]], então sen(r) = [[frac:1|2]] e r = 30°.', '{"alternativas": ["15°", "30°", "45°", "60°"]}', '{"correta": "B"}'),
    ('refracao-da-luz', 10, 'No exemplo vidro-ar (nvidro = 1,5; nar = 1,0), o que acontece quando o ângulo de incidência é 60°?', 'O ângulo limite para vidro-ar é aproximadamente 41,81°. Como 60° é maior, não há raio refratado real no ar: ocorre reflexão total interna.', '{"alternativas": ["O raio refratado forma aproximadamente 30°.", "O raio refratado forma aproximadamente 74,6°.", "Ocorre reflexão total interna, pois 60° supera o ângulo limite.", "A luz não muda de comportamento porque os índices são diferentes."]}', '{"correta": "C"}'),
    ('refracao-da-luz', 11, 'Qual é aproximadamente o ângulo limite para vidro (n = 1,5) e ar (n = 1,0)?', 'Use sen(L) = [[frac:nmenor|nmaior]] = [[frac:1,0|1,5]] ≈ 0,6667. Depois, aplique o arco-seno: L ≈ 41,81°.', '{"alternativas": ["30°", "41,81°", "60°", "90°"]}', '{"correta": "B"}'),
    ('lentes', 1, 'Uma lente convergente tem distância focal de 25 cm. Qual é sua vergência?', 'Transforme a distância focal para metros: 25 cm = 0,25 m. A vergência é V = 1/f = 1/0,25 = +4 di. O sinal positivo indica uma lente convergente.', '{"alternativas": ["+4 di", "−4 di", "+0,25 di", "−0,25 di"]}', '{"correta": "A"}'),
    ('lentes', 2, 'Uma câmera usa uma lente convergente com f = 10 cm. Um objeto está a 80 cm da lente. Aproximadamente a que distância deve ficar o filme para receber uma imagem nítida?', 'Pela equação de Gauss, 1/f = 1/p + 1/p′. Assim, 1/p′ = 1/10 − 1/80 = 7/80, portanto p′ ≈ 11,4 cm. Como a imagem é projetada no filme, ela é real e invertida.', '{"alternativas": ["8,0 cm", "10,0 cm", "11,4 cm", "80 cm"]}', '{"correta": "C"}'),
    ('lentes', 3, 'Uma imagem real projetada em uma tela é quatro vezes maior que o objeto. A distância da tela à lente é 3,6 m. Qual é a distância do objeto à lente?', 'A imagem real é invertida, logo A = −4. Pela relação A = −p′/p e p′ = 360 cm: −4 = −360/p, então p = 90 cm.', '{"alternativas": ["45 cm", "90 cm", "180 cm", "360 cm"]}', '{"correta": "B"}'),
    ('lentes', 4, 'Um objeto fica a 20 cm de uma lente e forma imagem virtual, direita e com o dobro da altura. Qual é a vergência da lente?', 'Como A = +2, temos +2 = −p′/20, portanto p′ = −40 cm. Pela equação de Gauss: 1/f = 1/20 + 1/(−40) = 1/40 cm⁻¹; logo f = +40 cm = 0,40 m e V = 1/0,40 = +2,5 di.', '{"alternativas": ["−2,5 di", "+2,5 di", "+5 di", "−5 di"]}', '{"correta": "B"}'),
    ('lentes', 5, 'No ar, uma lente de vidro possui o centro mais espesso que as bordas. Supondo que o vidro seja mais refringente que o ar, como ela se comporta?', 'Quando o material da lente é mais refringente que o meio externo, uma lente de bordas delgadas, normalmente convexa, é convergente: raios paralelos ao eixo tendem a se encontrar no foco.', '{"alternativas": ["Como lente convergente", "Como lente divergente", "Como espelho plano", "Não altera os raios de luz"]}', '{"correta": "A"}'),
    ('lentes', 6, 'Um objeto real é observado por meio de uma lente divergente delgada no ar. Como é a imagem produzida?', 'Para um objeto real, uma lente divergente forma uma imagem virtual, direita e menor, independentemente da posição do objeto no modelo de lente delgada.', '{"alternativas": ["Sempre real, invertida e maior", "Sempre real, direita e menor", "Virtual, direita e menor", "Virtual, invertida e maior"]}', '{"correta": "C"}'),
    ('lentes', 7, 'Qual raio notável atravessa o centro óptico de uma lente delgada sem sofrer desvio significativo?', 'No modelo de lente delgada, o raio que atravessa o centro óptico continua praticamente na mesma direção. Os outros raios seguem as regras relacionadas aos focos.', '{"alternativas": ["O raio que chega paralelo ao eixo", "O raio que passa pelo centro óptico", "O raio que chega pelo foco objeto", "Todo raio incidente"]}', '{"correta": "B"}'),
    ('lentes', 8, 'Um objeto está exatamente no foco objeto de uma lente convergente. O que ocorre com os raios emergentes principais?', 'Quando o objeto está no foco objeto de uma lente convergente, os raios emergem paralelos. No modelo ideal, diz-se que a imagem se forma no infinito.', '{"alternativas": ["Convergem imediatamente no centro óptico", "Emergem paralelos entre si", "Formam sempre uma imagem virtual menor", "Retornam pelo caminho de entrada"]}', '{"correta": "B"}'),
    ('lentes', 9, 'Qual tipo de lente é usado, normalmente, para corrigir a miopia?', 'A correção usual da miopia utiliza uma lente divergente, que ajuda a deslocar o foco de um objeto distante para a retina.', '{"alternativas": ["Convergente", "Divergente", "Plano-paralela sem vergência", "Prismática em todos os casos"]}', '{"correta": "B"}'),
    ('lentes', 10, 'A retina de um olho normal recebe uma imagem que, no modelo óptico simplificado, é:', 'O cristalino funciona como uma lente convergente e forma sobre a retina uma imagem real e invertida. O cérebro interpreta as informações visuais de modo que percebamos o ambiente na orientação habitual.', '{"alternativas": ["Virtual, direita e ampliada", "Real, invertida e geralmente menor", "Virtual, invertida e do mesmo tamanho", "Real, direita e ampliada"]}', '{"correta": "B"}')
) AS q (chave, ordem, enunciado, explicacao, estrutura, gabarito) JOIN tb_aula a ON a.chave = q.chave
ON CONFLICT DO NOTHING;

-- Prática de Física do 3º ano (sorteada): exercícios de tabela da Refração e questões complementares de Lentes.
INSERT INTO tb_questao (formato, uso, disciplina_id, enunciado, explicacao, estrutura, gabarito, situacao, publicada_em)
SELECT q.formato, 'PRATICA', di.id, q.enunciado, q.explicacao, q.estrutura::jsonb, q.gabarito::jsonb, 'PUBLICADO', now()
FROM (VALUES
    ('TABELA', 'Um raio passa do ar para a água (n₁ = 1,00 e n₂ = 1,33) com ângulo de incidência de 45°. Qual é aproximadamente o ângulo de refração? Dica: comece por n₁ · sen(i) = n₂ · sen(r), depois isole sen(r).', 'O resultado esperado é aproximadamente 32,1°. Pela Lei de Snell, primeiro isolamos sen(r): sen(r) = [[frac:1,00|1,33]] · sen(45°). Depois, aplicamos o arco-seno para encontrar o ângulo.', '{"cabecalho": ["Grandeza", "Valor (°)"], "linhas": [[{"texto": "Ângulo de refração r"}, {"campo": "r", "tipo": "NUMERO"}]]}', '{"esperados": {"r": {"valor": 32.12, "tolerancia": 1.2}}}'),
    ('TABELA', 'A velocidade da luz no meio é 250.000 km/s, enquanto no vácuo é 300.000 km/s. Usando a mesma unidade nas duas velocidades, calcule o índice de refração absoluto n = [[frac:c|v]].', 'Use as velocidades na mesma unidade: n = [[frac:300.000|250.000]] = 1,2. O índice de refração é adimensional.', '{"cabecalho": ["Grandeza", "Valor"], "linhas": [[{"texto": "Índice absoluto n"}, {"campo": "n", "tipo": "NUMERO"}]]}', '{"esperados": {"n": {"valor": 1.2, "tolerancia": 0.02}}}'),
    ('TABELA', 'O meio A tem nA = [[frac:6|5]] = 1,2. No meio B, a velocidade da luz é 200.000 km/s. Considere c = 300.000 km/s. Resolva os três itens.', 'a) vA = 250.000 km/s; b) nB = [[frac:300.000|200.000]] = 1,5; c) nA,B = [[frac:1,2|1,5]] = 0,8.', '{"cabecalho": ["Item", "Resposta"], "linhas": [[{"texto": "a) vA (km/s)"}, {"campo": "va", "tipo": "NUMERO"}], [{"texto": "b) nB"}, {"campo": "nb", "tipo": "NUMERO"}], [{"texto": "c) nA,B"}, {"campo": "nab", "tipo": "NUMERO"}]]}', '{"esperados": {"va": {"valor": 250000, "tolerancia": 100}, "nb": {"valor": 1.5, "tolerancia": 0.02}, "nab": {"valor": 0.8, "tolerancia": 0.02}}}'),
    ('TABELA', 'Refração do vidro para o ar: use nvidro = 1,5 e nar = 1,0 para preencher os ângulos de refração. Se a Lei de Snell levar a um seno maior que 1, não existe um ângulo refratado real; escreva o que ocorre.', 'Resultados: 0° → 0°; 20° → 30,86°; 40° → 74,62°. Para 60°, não existe ângulo refratado real: como 60° supera o limite de aproximadamente 41,81°, ocorre reflexão total interna.', '{"cabecalho": ["Ângulo de incidência", "Ângulo de refração (°)"], "linhas": [[{"texto": "0°"}, {"campo": "r0", "tipo": "NUMERO"}], [{"texto": "20°"}, {"campo": "r20", "tipo": "NUMERO"}], [{"texto": "40°"}, {"campo": "r40", "tipo": "NUMERO"}], [{"texto": "60°"}, {"campo": "r60", "tipo": "TEXTO"}]]}', '{"esperados": {"r0": {"valor": 0, "tolerancia": 0.35}, "r20": {"valor": 30.87, "tolerancia": 0.35}, "r40": {"valor": 74.62, "tolerancia": 0.35}, "r60": {"aceitas": ["Reflexão total interna", "Reflexão total", "Não há refração"]}}}'),
    ('MULTIPLA_ESCOLHA', 'Uma lupa amplia um texto quando o objeto está entre a lente convergente e seu foco. Como é a imagem?', 'Com o objeto dentro da distância focal, os raios emergem divergentes e seus prolongamentos parecem se encontrar no mesmo lado do objeto. A imagem é virtual, direita e ampliada.', '{"alternativas": ["Virtual, direita e maior", "Real, invertida e menor", "Real, direita e maior", "Virtual, invertida e menor"]}', '{"correta": "A"}'),
    ('MULTIPLA_ESCOLHA', 'Uma lente divergente tem distância focal de −0,50 m. Qual é sua vergência?', 'V = 1/f = 1/(−0,50 m) = −2 m⁻¹, ou −2 di. A vergência negativa indica comportamento divergente.', '{"alternativas": ["+2 di", "−2 di", "+0,5 di", "−0,5 di"]}', '{"correta": "B"}'),
    ('MULTIPLA_ESCOLHA', 'Por que o cristalino precisa mudar seu formato ao olharmos para um objeto próximo?', 'A acomodação visual altera a curvatura do cristalino e, portanto, sua distância focal, ajudando a manter a imagem focada sobre a retina.', '{"alternativas": ["Para mudar a cor do objeto", "Para ajustar sua distância focal e manter a imagem sobre a retina", "Para fazer a pupila desaparecer", "Para transformar a imagem real em virtual"]}', '{"correta": "B"}'),
    ('MULTIPLA_ESCOLHA', 'Uma lente de bordas delgadas está imersa em um líquido mais refringente que o material da lente. O comportamento óptico pode se inverter?', 'O comportamento depende tanto do formato quanto da relação entre os índices de refração da lente e do meio externo. Se o meio externo for mais refringente, o comportamento pode se inverter.', '{"alternativas": ["Não, o formato sempre determina a convergência", "Sim, ela pode se tornar divergente", "Ela se transforma em espelho", "Ela deixa de refratar em qualquer situação"]}', '{"correta": "B"}'),
    ('MULTIPLA_ESCOLHA', 'Uma imagem tem aumento linear A negativo. O que isso indica, na convenção apresentada nesta aula?', 'O sinal negativo do aumento indica que a imagem está invertida em relação ao objeto. O sinal da posição da imagem é usado junto com a equação de Gauss para distinguir imagem real e virtual.', '{"alternativas": ["Imagem direita", "Imagem invertida", "Imagem necessariamente virtual", "Objeto no centro óptico"]}', '{"correta": "B"}')
) AS q (formato, enunciado, explicacao, estrutura, gabarito)
JOIN tb_etapa_ensino e ON e.nome = 'Ensino Médio'
JOIN tb_ano_escolar an ON an.etapa_ensino_id = e.id AND an.nome = '3º ano'
JOIN tb_disciplina di ON di.ano_escolar_id = an.id AND di.nome = 'Física'
WHERE NOT EXISTS (SELECT 1 FROM tb_questao x WHERE x.uso = 'PRATICA' AND x.disciplina_id = di.id AND x.enunciado = q.enunciado);

-- Se um catálogo já existente ocupar a mesma ordem ou nome, as inserções acima pulam a linha em silêncio.
-- Esta verificação faz a carga falhar com a explicação, em vez de deixar o conteúdo pela metade.
SELECT CASE WHEN c.n = 3 THEN 0 ELSE CAST('Conteudo inicial incompleto: ' || c.n || ' de 3 aulas criadas, pois o catalogo existente conflita (mesma ordem ou nome). Ver README.' AS integer) END
FROM (SELECT count(*) AS n FROM tb_aula WHERE chave IN ('alfabeto-e-letras', 'refracao-da-luz', 'lentes')) AS c;
