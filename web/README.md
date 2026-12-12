# Estuda — Site

Site do Estuda em HTML, CSS e JavaScript puros, integrado à API do Estuda, que fica na raiz deste repositório (ver o [README principal](../README.md)). A interface, a teoria e as simulações vêm do site modelo; o catálogo, as questões, a correção e o progresso vêm da API.

## Como funciona

- **Catálogo:** etapas, anos, matérias e aulas vêm da API. Cada aula tem uma `chave` (ex.: `refracao-da-luz`); se o site tem um módulo de teoria com essa chave, ele é usado. Senão, o site mostra uma página com a descrição e os materiais da aula.
- **Questões:** só a API conhece o gabarito. O estudante inicia a tentativa, verifica cada questão (a resposta certa e a explicação chegam depois da verificação) e finaliza para salvar o resultado. Professores conferem as questões sem registrar tentativa.
- **Questionário de personalização:** aparece para o estudante logo após o primeiro login (pode responder ou escolher "Agora não") e pode ser atualizado a qualquer momento no botão "Preferências".
- **Progresso:** o oficial vem da API (aulas concluídas) e só aparece para o estudante logado. Visitantes leem tudo, sem progresso. As etapas marcadas na trilha da aula ficam só no navegador, como lembrete.
- **Fica só no site:** teoria, simulações, as perguntas rápidas "Pare e verifique", as atividades de alfabetização e as questões *adaptadas* do ENEM da Refração (não são as questões oficiais).

## Segurança

- O token fica no `sessionStorage` (some ao fechar a aba) e vai só no cabeçalho `Authorization`; nada de cookies. Se a API responder `401`, a sessão é encerrada e o site avisa.
- Tudo que vem da API entra na página como texto (`textContent`), nunca como HTML. Links de materiais abrem com `rel="noopener noreferrer"`.
- `servidor.mjs` envia CSP (scripts só do próprio site; chamadas só para a API configurada), `nosniff`, `no-referrer` e bloqueio de iframe. Em produção, configure os mesmos cabeçalhos no servidor web.
- A API só aceita o site se o endereço dele estiver em `CORS_ORIGENS` (ver README da API).

## Rodar em desenvolvimento

Os comandos abaixo rodam dentro da pasta `web`.

Pré-requisitos: Node.js 22 e a API rodando (perfil `local`, porta 8080, que já libera `http://localhost:5500`).

```powershell
npm run dev
```

Abra `http://localhost:5500`. Para outra API: `$env:ESTUDA_API="https://api.exemplo/api/v1"; npm run dev`. Sem o servidor, o endereço da API fica em `config.js`.

## Testes de ponta a ponta (Playwright)

Os testes sobem tudo de verdade: um banco temporário (`estuda_web_testes`), a API como usuário restrito (`estuda_publico`) com CORS só para o site dos testes, e o site na porta 5599. No fim, apagam o banco e os usuários de banco. Pré-requisitos: PostgreSQL local, a variável `DB_PASSWORD` com a senha do `postgres` e o jar da API (`.\mvnw.cmd package` na raiz do repositório). Se os usuários `estuda_publico`/`estuda_admin` já existirem no PostgreSQL, os testes param sem alterá-los.

```powershell
npm install
```

```powershell
npm run instalar-navegador
```

```powershell
npm test
```

O Chromium dos testes fica dentro de `node_modules` (nada é instalado fora desta pasta).

Cobertura: navegação de visitante, cadastro e login (com erro da API), questionário de personalização (responder, não perguntar de novo, atualizar), aula completa corrigida pela API com progresso salvo, prática com tabela corrigida campo a campo, token adulterado e aula sem módulo (materiais como texto puro). Qualquer erro de script ou de CSP no console reprova o teste.
