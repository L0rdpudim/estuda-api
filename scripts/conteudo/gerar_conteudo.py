# Gera db/conteudo/R__conteudo_inicial.sql a partir dos arquivos do site modelo, lidos como TEXTO (nada é executado).
# Uso: python -I scripts/conteudo/gerar_conteudo.py <pasta do modelo> src/main/resources/db/conteudo/R__conteudo_inicial.sql
import json, math, re, sys
modelo, saida = sys.argv[1], sys.argv[2]
ler = lambda n: open(f"{modelo}/{n}", encoding="utf-8").read()
script, lentes = ler("script.js"), ler("lenses-content.js")

def js_para_json(trecho, aspas_simples=False):
    if aspas_simples:
        trecho = re.sub(r"'((?:[^'\\\n]|\\.)*)'", lambda m: json.dumps(m.group(1).replace("\\'", "'"), ensure_ascii=False), trecho)
    trecho = re.sub(r'([{,]\s*)([A-Za-z_]\w*)\s*:', r'\1"\2":', trecho)
    trecho = re.sub(r',(\s*[\]}])', r'\1', trecho)
    return json.loads(trecho)

def bloco(texto, inicio):
    i = texto.index(inicio) + len(inicio) - 1
    nivel = 0
    for j in range(i, len(texto)):
        c = texto[j]
        if c == '"' or c == "'":
            k = j + 1
            while texto[k] != c: k += 2 if texto[k] == "\\" else 1
            continue
        if c == "[": nivel += 1
        elif c == "]":
            nivel -= 1
            if nivel == 0: return texto[i:j + 1]
    raise ValueError(inicio)

def me(q):
    return dict(formato="MULTIPLA_ESCOLHA", enunciado=q["question"], explicacao=q["explanation"],
                estrutura={"alternativas": q["options"]}, gabarito={"correta": "ABCDE"[q["correct"]]})

refracao = [me(q) for q in js_para_json(bloco(script, "const practiceQuestions = ["))]
pratica_lentes = [me(q) for q in js_para_json(bloco(lentes, "window.LENSES_PRACTICE_QUESTIONS = ["), True)]
extras_lentes = [me(q) for q in js_para_json(bloco(lentes, "window.LENSES_EXTRA_QUESTIONS = ["), True)]
assert (len(refracao), len(pratica_lentes), len(extras_lentes)) == (11, 10, 5)

def tabela(enunciado, explicacao, cabecalho, linhas, esperados):
    return dict(formato="TABELA", enunciado=enunciado, explicacao=explicacao,
                estrutura={"cabecalho": cabecalho, "linhas": linhas}, gabarito={"esperados": esperados})
fixa = lambda t: {"texto": t}
campo = lambda c, tipo="NUMERO": {"campo": c, "tipo": tipo}
graus = lambda ang, n1, n2: round(math.degrees(math.asin(n1 / n2 * math.sin(math.radians(ang)))), 2)
frac = lambda a, b: f"[[frac:{a}|{b}]]"
r45 = graus(45, 1.00, 1.33)
exercicios = [
    tabela("Um raio passa do ar para a água (n₁ = 1,00 e n₂ = 1,33) com ângulo de incidência de 45°. Qual é aproximadamente o ângulo de refração? Dica: comece por n₁ · sen(i) = n₂ · sen(r), depois isole sen(r).",
           f"O resultado esperado é aproximadamente {str(round(r45, 1)).replace('.', ',')}°. Pela Lei de Snell, primeiro isolamos sen(r): sen(r) = {frac('1,00', '1,33')} · sen(45°). Depois, aplicamos o arco-seno para encontrar o ângulo.",
           ["Grandeza", "Valor (°)"], [[fixa("Ângulo de refração r"), campo("r")]], {"r": {"valor": r45, "tolerancia": 1.2}}),
    tabela("A velocidade da luz no meio é 250.000 km/s, enquanto no vácuo é 300.000 km/s. Usando a mesma unidade nas duas velocidades, calcule o índice de refração absoluto n = " + frac("c", "v") + ".",
           f"Use as velocidades na mesma unidade: n = {frac('300.000', '250.000')} = 1,2. O índice de refração é adimensional.",
           ["Grandeza", "Valor"], [[fixa("Índice absoluto n"), campo("n")]], {"n": {"valor": 1.2, "tolerancia": 0.02}}),
    tabela(f"O meio A tem nA = {frac('6', '5')} = 1,2. No meio B, a velocidade da luz é 200.000 km/s. Considere c = 300.000 km/s. Resolva os três itens.",
           f"a) vA = 250.000 km/s; b) nB = {frac('300.000', '200.000')} = 1,5; c) nA,B = {frac('1,2', '1,5')} = 0,8.",
           ["Item", "Resposta"],
           [[fixa("a) vA (km/s)"), campo("va")], [fixa("b) nB"), campo("nb")], [fixa("c) nA,B"), campo("nab")]],
           {"va": {"valor": 250000, "tolerancia": 100}, "nb": {"valor": 1.5, "tolerancia": 0.02}, "nab": {"valor": 0.8, "tolerancia": 0.02}}),
    tabela("Refração do vidro para o ar: use nvidro = 1,5 e nar = 1,0 para preencher os ângulos de refração. Se a Lei de Snell levar a um seno maior que 1, não existe um ângulo refratado real; escreva o que ocorre.",
           "Resultados: 0° → 0°; 20° → 30,86°; 40° → 74,62°. Para 60°, não existe ângulo refratado real: como 60° supera o limite de aproximadamente 41,81°, ocorre reflexão total interna.",
           ["Ângulo de incidência", "Ângulo de refração (°)"],
           [[fixa("0°"), campo("r0")], [fixa("20°"), campo("r20")], [fixa("40°"), campo("r40")], [fixa("60°"), campo("r60", "TEXTO")]],
           {"r0": {"valor": 0, "tolerancia": 0.35}, "r20": {"valor": graus(20, 1.5, 1.0), "tolerancia": 0.35},
            "r40": {"valor": graus(40, 1.5, 1.0), "tolerancia": 0.35},
            "r60": {"aceitas": ["Reflexão total interna", "Reflexão total", "Não há refração"]}}),
]

referencias = {"refracao-da-luz": [], "lentes": []}
for arquivo, chave in ((script, "refracao-da-luz"), (lentes, "lentes")):
    for m in re.finditer(r'<a [^>]*href="(https?://[^"]+)"[^>]*>(.*?)</a>', arquivo, re.S):
        referencias[chave].append((re.sub(r"<[^>]+>|\s+", " ", m.group(2)).strip(), None, m.group(1)))
referencias["refracao-da-luz"].insert(0, ("Apresentação “Refração da Luz”", "FLESCH, João Batista. Refração da Luz. Física (apresentação de aula).", None))
referencias["lentes"].insert(0, ("Apresentação “Lentes”", "FLESCH, João Batista. Lentes. Física (apresentação de aula).", None))

def s(v):
    if v is None: return "NULL"
    if isinstance(v, (dict, list)): v = json.dumps(v, ensure_ascii=False)
    if isinstance(v, int): return str(v)
    assert "${" not in v
    return "'" + str(v).replace("'", "''") + "'"

L = ["""-- Conteúdo inicial do Estuda (#024): catálogo e questões do site modelo. Gerado por scripts/conteudo/gerar_conteudo.py; não editar à mão.
-- Migration repetível, em local próprio (db/conteudo): roda na aplicação e no ponta a ponta, não nos testes
-- automatizados. Idempotente: só insere o que falta (ON CONFLICT DO NOTHING / NOT EXISTS). Questões já
-- carregadas não são alteradas aqui: questão usada em tentativa muda por nova versão (#020).
-- Teoria, simulações, atividades de alfabetização e questões adaptadas do ENEM ficam no site (estuda-web).
"""]
L.append("INSERT INTO tb_etapa_ensino (nome, ordem) VALUES ('Ensino Fundamental', 1), ('Ensino Médio', 2)\nON CONFLICT DO NOTHING;\n")
anos = [("Ensino Fundamental", f"{i}º ano", i) for i in range(1, 10)] + [("Ensino Médio", f"{i}º ano", i) for i in range(1, 4)]
L.append("INSERT INTO tb_ano_escolar (etapa_ensino_id, nome, ordem)\nSELECT e.id, a.nome, a.ordem FROM (VALUES\n    "
         + ",\n    ".join(f"({s(e)}, {s(n)}, {o})" for e, n, o in anos)
         + "\n) AS a (etapa, nome, ordem) JOIN tb_etapa_ensino e ON e.nome = a.etapa\nON CONFLICT DO NOTHING;\n")
disc = [("Ensino Fundamental", "1º ano", n, i + 1) for i, n in enumerate(["Língua Portuguesa", "Matemática", "Ciências da Natureza", "História", "Geografia"])] \
     + [("Ensino Médio", "3º ano", n, i + 1) for i, n in enumerate(["Matemática", "Física", "Sistemas de Microcontroladores"])]
L.append("INSERT INTO tb_disciplina (ano_escolar_id, nome, ordem)\nSELECT an.id, d.nome, d.ordem FROM (VALUES\n    "
         + ",\n    ".join(f"({s(e)}, {s(a)}, {s(n)}, {o})" for e, a, n, o in disc)
         + "\n) AS d (etapa, ano, nome, ordem)\nJOIN tb_etapa_ensino e ON e.nome = d.etapa\nJOIN tb_ano_escolar an ON an.etapa_ensino_id = e.id AND an.nome = d.ano\nON CONFLICT DO NOTHING;\n")
aulas = [("Ensino Fundamental", "1º ano", "Língua Portuguesa", "alfabeto-e-letras", "Alfabeto e Letras", "Sons das letras, vogais e consoantes, ordem alfabética.", 1),
         ("Ensino Médio", "3º ano", "Física", "refracao-da-luz", "Refração da Luz", "Entenda como a luz se comporta ao passar de um meio para outro, explore as leis da refração e pratique com atividades interativas.", 1),
         ("Ensino Médio", "3º ano", "Física", "lentes", "Lentes", "Lentes esféricas, focos e raios notáveis, construção de imagens, equação de Gauss, vergência, olho humano e defeitos de visão.", 2)]
L.append("INSERT INTO tb_aula (disciplina_id, chave, titulo, descricao, ordem, situacao, publicada_em)\nSELECT di.id, x.chave, x.titulo, x.descricao, x.ordem, 'PUBLICADO', now() FROM (VALUES\n    "
         + ",\n    ".join("(" + ", ".join(s(v) for v in a) + ")" for a in aulas)
         + "\n) AS x (etapa, ano, disciplina, chave, titulo, descricao, ordem)\nJOIN tb_etapa_ensino e ON e.nome = x.etapa\nJOIN tb_ano_escolar an ON an.etapa_ensino_id = e.id AND an.nome = x.ano\nJOIN tb_disciplina di ON di.ano_escolar_id = an.id AND di.nome = x.disciplina\nON CONFLICT DO NOTHING;\n")
mats = [(c, t, cit, u, i + 1) for c, lst in referencias.items() for i, (t, cit, u) in enumerate(lst)]
L.append("-- Referências e fontes de cada aula (só consulta).\nINSERT INTO tb_material_didatico (aula_id, tipo, titulo, conteudo, url, ordem)\nSELECT a.id, 'REFERENCIA', m.titulo, m.citacao, m.url, m.ordem FROM (VALUES\n    "
         + ",\n    ".join(f"({s(c)}, {s(t)}, {s(cit)}, {s(u)}, {o})" for c, t, cit, u, o in mats)
         + "\n) AS m (chave, titulo, citacao, url, ordem) JOIN tb_aula a ON a.chave = m.chave\nON CONFLICT DO NOTHING;\n")
qa = [("refracao-da-luz", i + 1, q) for i, q in enumerate(refracao)] + [("lentes", i + 1, q) for i, q in enumerate(pratica_lentes)]
L.append("-- Questões fixas das aulas (RN-022), corrigidas pela API (RN-026).\nINSERT INTO tb_questao (formato, uso, disciplina_id, aula_id, ordem, enunciado, explicacao, estrutura, gabarito, situacao, publicada_em)\nSELECT 'MULTIPLA_ESCOLHA', 'AULA', a.disciplina_id, a.id, q.ordem, q.enunciado, q.explicacao, q.estrutura::jsonb, q.gabarito::jsonb, 'PUBLICADO', now()\nFROM (VALUES\n    "
         + ",\n    ".join(f"({s(c)}, {o}, {s(q['enunciado'])}, {s(q['explicacao'])}, {s(q['estrutura'])}, {s(q['gabarito'])})" for c, o, q in qa)
         + "\n) AS q (chave, ordem, enunciado, explicacao, estrutura, gabarito) JOIN tb_aula a ON a.chave = q.chave\nON CONFLICT DO NOTHING;\n")
pr = exercicios + extras_lentes
L.append("-- Prática de Física do 3º ano (sorteada): exercícios de tabela da Refração e questões complementares de Lentes.\nINSERT INTO tb_questao (formato, uso, disciplina_id, enunciado, explicacao, estrutura, gabarito, situacao, publicada_em)\nSELECT q.formato, 'PRATICA', di.id, q.enunciado, q.explicacao, q.estrutura::jsonb, q.gabarito::jsonb, 'PUBLICADO', now()\nFROM (VALUES\n    "
         + ",\n    ".join(f"({s(q['formato'])}, {s(q['enunciado'])}, {s(q['explicacao'])}, {s(q['estrutura'])}, {s(q['gabarito'])})" for q in pr)
         + "\n) AS q (formato, enunciado, explicacao, estrutura, gabarito)\nJOIN tb_etapa_ensino e ON e.nome = 'Ensino Médio'\nJOIN tb_ano_escolar an ON an.etapa_ensino_id = e.id AND an.nome = '3º ano'\nJOIN tb_disciplina di ON di.ano_escolar_id = an.id AND di.nome = 'Física'\nWHERE NOT EXISTS (SELECT 1 FROM tb_questao x WHERE x.uso = 'PRATICA' AND x.disciplina_id = di.id AND x.enunciado = q.enunciado);\n")
chaves = ", ".join(s(a[3]) for a in aulas)
L.append(f"""-- Se um catálogo já existente ocupar a mesma ordem ou nome, as inserções acima pulam a linha em silêncio.
-- Esta verificação faz a carga falhar com a explicação, em vez de deixar o conteúdo pela metade.
SELECT CASE WHEN c.n = {len(aulas)} THEN 0 ELSE CAST('Conteudo inicial incompleto: ' || c.n || ' de {len(aulas)} aulas criadas, pois o catalogo existente conflita (mesma ordem ou nome). Ver README.' AS integer) END
FROM (SELECT count(*) AS n FROM tb_aula WHERE chave IN ({chaves})) AS c;
""")
open(saida, "w", encoding="utf-8", newline="\n").write("\n".join(L))
print("aulas", len(aulas), "referencias", len(mats), "questoes de aula", len(qa), "pratica", len(pr))
