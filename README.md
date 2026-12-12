# Estuda

**Plataforma gratuita de apoio aos estudos para o ensino fundamental e médio:** o estudante encontra a aula do seu ano, aprende com teoria e simulações, pratica com questões corrigidas na hora e acompanha o próprio progresso, inclusive na preparação para o ENEM.

![Java 21](https://img.shields.io/badge/Java-21-blue) ![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen) ![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-336791) ![Testes](https://img.shields.io/badge/testes-111%20API%20%2B%208%20navegador-success)

## Por que o Estuda existe

O material de estudo costuma estar espalhado (PDFs, vídeos, listas soltas), e quem estuda sozinho não sabe se acertou nem o quanto avançou. O Estuda junta, num só lugar e organizado pelo ano escolar, a aula, a prática com correção imediata e o registro do que já foi feito. Professores validados poderão contribuir com conteúdo, revisado pela equipe antes de ser publicado.

## O que já funciona

| Para quem | Funcionalidade | Situação |
|---|---|---|
| Visitante | Catálogo público por etapa → ano → disciplina → aula, com teoria e simulações | ✅ |
| Estudante | Cadastro e login; questionário de personalização (opcional, atualizável) | ✅ |
| Estudante | Questões fixas da aula e prática sorteada, em 5 formatos, corrigidas pela API (o gabarito nunca vai ao navegador antes da verificação) | ✅ |
| Estudante | Tentativas guardadas sem apagar as anteriores; progresso por disciplina e taxa de acerto | ✅ |
| Estudante | ENEM: prova completa, por disciplina ou sorteio, com resultados separados | ✅ na API |
| Professor | Envio da comprovação docente (documentos cifrados, apagados 30 dias após a decisão) | ✅ |
| Equipe | Instância administrativa isolada: validação de professores e auditoria | ✅ |
| Todos | Site integrado à API (pasta [`web`](web/README.md)) | ✅ local · publicação no GitHub Pages em preparo |

Próximos passos em [Melhorias futuras](#melhorias-futuras).

## Como funciona

```mermaid
flowchart LR
    S["Site (HTML, CSS e JS)<br/>GitHub Pages"] -- "JSON + token Bearer<br/>CORS só para o site" --> P["API pública<br/>Spring Boot · porta 8080"]
    P -- "usuário restrito<br/>estuda_publico" --> DB[("PostgreSQL<br/>Flyway V1–V14")]
    A["Instância administrativa<br/>só rede interna · porta 8081"] -- "usuário restrito<br/>estuda_admin" --> DB
```

1. O visitante navega pelo catálogo sem conta; ao entrar, o estudante responde (ou pula) o questionário de preferências.
2. Na aula, ele responde e pede a verificação: a API corrige com o gabarito guardado no banco e devolve o resultado e a explicação.
3. Ao finalizar, a tentativa é gravada e o progresso da disciplina é recalculado no servidor.

**Segurança desde o início:** tokens JWT de curta duração, senhas com BCrypt, permissões por perfil checadas a cada requisição, usuários de banco com o mínimo de acesso, documentos docentes cifrados (AES-256 + RSA), auditoria administrativa imutável e site sem `innerHTML` para dados da API, com CSP.

## Demonstração rápida

Pré-requisitos: JDK 21, PostgreSQL com o banco `estuda` criado e Node.js 22 (detalhes em [Pré-requisitos](#pré-requisitos)).

```powershell
$env:DB_PASSWORD = "SUA_SENHA_DO_POSTGRES"
.\mvnw.cmd spring-boot:run
```

Em outro terminal:

```powershell
cd web; npm run dev
```

Abra `http://localhost:5500`, entre em **Ensino Médio → 3º ano → Física → Lentes**, crie uma conta de estudante e faça a atividade da aula: a correção e o progresso vêm da API. O conteúdo inicial (3 aulas com questões) é carregado automaticamente na primeira execução.

## Melhorias futuras

| Próximo passo | O que entrega |
|---|---|
| Publicação | API em servidor com HTTPS e site no GitHub Pages (CSP por `<meta>`, `config.js` de produção, workflow de publicação) |
| Recomendações básicas (#018) | Sugerir aulas a partir das disciplinas, metodologias e interesse no ENEM do questionário |
| Trilhas de estudo (#019) | Sequência de aulas pelo ano escolar e pelas preferências |
| Área do professor (#020 a #022) | Cadastro de conteúdo, sugestões revisadas pela equipe e créditos de autoria |
| ENEM no site | Telas para as provas e o sorteio que a API já oferece |
| Painel de acompanhamento (#023) | Evolução do estudante ao longo do tempo |
| Operação (#025, #027) | Metas mensuráveis de desempenho e disponibilidade; acesso administrativo reforçado (2º fator) |
| ChatBot | Tirar dúvidas durante a aula, usando o conteúdo da própria aula e sem entregar a resposta antes da verificação |
| Ensino técnico | Aulas das disciplinas técnicas (a primeira, *Sistemas de Microcontroladores*, já está no catálogo) |
| Recomendações adaptativas | Trilha que se ajusta pelo desempenho (RN-021, fora do MVP) |

## Sumário técnico

- [Tecnologias](#tecnologias) · [Pré-requisitos](#pré-requisitos) · [Banco de dados](#como-configurar-o-banco-de-dados) · [Executar](#como-executar-a-aplicação)
- API: [Autenticação](#cadastro-autenticação-e-permissões) · [Catálogo](#catálogo-educacional) · [Atividades](#atividades-questões-e-verificação-de-respostas) · [Questionário](#questionário-de-personalização) · [Administração](#instância-administrativa)
- [Site](#site-pasta-web) · [Testes](#testes-e-build) · [Organização do código](#como-o-backend-está-organizado) · [Regras de negócio](#regras-de-negócio)

## Tecnologias

- **Java 21** — linguagem de programação.
- **Spring Boot 4.1.2** — estrutura principal da aplicação.
- **Spring Web MVC** — criação dos endpoints REST.
- **Spring Security** — autenticação stateless e autorização.
- **JJWT** — assinatura e validação de tokens JWT.
- **Spring Data JPA / Hibernate** — integração e mapeamento de persistência.
- **PostgreSQL** — único SGBD utilizado pela aplicação e pelos testes automatizados.
- **Flyway** — controle de versões e execução de alterações no banco (migrations).
- **Maven Wrapper** — execução dos comandos Maven sem exigir uma instalação global do Maven.
- **Site:** HTML, CSS e JavaScript puros (sem framework); testes de ponta a ponta com **Playwright** (Node.js 22).

## Pré-requisitos

Antes de executar o projeto, tenha instalado e configurado:

1. **JDK 21** — necessário para compilar e executar a aplicação. Verifique com `java -version`.
2. **PostgreSQL** — servidor do banco de dados instalado e em execução.
3. **Git** — necessário apenas para clonar o repositório.
4. **Visual Studio Code** ou outra IDE Java — recomendado para editar e executar o projeto.

O Maven não precisa ser instalado separadamente, pois o repositório possui Maven Wrapper (`mvnw` e `mvnw.cmd`). Na primeira execução, o Wrapper poderá baixar a distribuição do Maven automaticamente; portanto, será necessário acesso à internet.

## Como configurar o banco de dados

A aplicação e os testes utilizam exclusivamente PostgreSQL. A aplicação usa o perfil `local`; os testes usam o perfil `test`. Ambos usam as mesmas variáveis de conexão e, por padrão, o banco `estuda`.

### 1. Iniciar o PostgreSQL

Certifique-se de que o serviço do PostgreSQL esteja em execução. A configuração padrão do projeto considera:

| Configuração | Valor padrão |
|---|---|
| Host | `localhost` |
| Porta | `5432` |
| Banco de dados | `estuda` |
| Usuário | `postgres` |
| Senha | A senha definida na instalação do PostgreSQL |

### 2. Criar o banco `estuda`

É possível criar o banco pelo pgAdmin 4:

1. Conecte-se ao servidor PostgreSQL.
2. Clique com o botão direito em **Databases**.
3. Selecione **Create → Database**.
4. Informe `estuda` no campo **Database**.
5. Selecione `postgres` como **Owner** e mantenha as demais opções padrão.
6. Salve.

Também é possível executar o comando abaixo pelo Query Tool do pgAdmin ou pelo `psql`:

```sql
CREATE DATABASE estuda;
```

**Não é necessário criar tabelas manualmente.** Ao iniciar a aplicação, o Flyway executa as migrations localizadas em `src/main/resources/db/migration`. A `V2` cria `tb_usuario` e `tb_perfil_usuario`; a `V3` cria o catálogo (`tb_etapa_ensino`, `tb_ano_escolar`, `tb_disciplina`, `tb_aula` e `tb_material_didatico`); a `V4` adiciona o estado de publicação das aulas; a `V5` remove a tabela `tb_teste_conexao`, criada pela `V1` só para validar o Flyway; a `V6` restringe as URLs de materiais a `http`/`https`; a `V7` cria o perfil interno de administração e a auditoria administrativa; a `V8` cria as questões (`tb_questao`) e as provas do ENEM (`tb_prova_enem`); a `V9` impede o `TRUNCATE` da auditoria; a `V10` cria as tentativas (`tb_tentativa`, `tb_tentativa_questao` e `tb_resposta_tentativa`), protegidas contra alteração e exclusão; a `V11` exige o número de cada questão do ENEM na prova, sem repetir; a `V12` cria a validação docente (`tb_solicitacao_validacao` e `tb_documento_validacao`), com gatilhos que tornam a decisão definitiva e só permitem apagar o conteúdo dos documentos; e a `V13` dá a cada aula uma `chave` única (ex.: `refracao-da-luz`), que o site usa para ligar a aula à sua teoria e às simulações; e a `V14` cria as preferências do questionário de personalização (`tb_preferencia_estudo`, com as disciplinas e metodologias em tabelas próprias).

Depois das migrations, o Flyway aplica o **conteúdo inicial** do site (`src/main/resources/db/conteudo/R__conteudo_inicial.sql`): etapas, anos (1º ao 9º do Fundamental, 1º ao 3º do Médio), disciplinas, as aulas *Alfabeto e Letras*, *Refração da Luz* e *Lentes* com suas referências, as questões fixas dessas aulas e a prática de Física do 3º ano. A carga só insere o que falta e nunca altera questões já gravadas. Se o banco já tiver um catálogo que ocupe as mesmas posições (mesma `ordem` ou nome), a aplicação **não sobe** e explica o conflito em `Conteudo inicial incompleto`, sem gravar nada pela metade: reorganize ou apague esse catálogo antes. Os testes automatizados não carregam esse conteúdo (há um teste próprio para ele). O Hibernate está configurado para validar o mapeamento, não para atualizar a estrutura automaticamente.

### 3. Configurar a senha do PostgreSQL

A senha é lida pela variável de ambiente `DB_PASSWORD` e não deve ser publicada no repositório.

**Windows — PowerShell:**

```powershell
$env:DB_PASSWORD = "SUA_SENHA_DO_POSTGRES"
```

**Linux ou macOS — terminal:**

```bash
export DB_PASSWORD="SUA_SENHA_DO_POSTGRES"
```

Substitua `SUA_SENHA_DO_POSTGRES` pela senha definida para o usuário PostgreSQL.

As variáveis `DB_USERNAME` e `DB_URL` são opcionais. Quando não forem definidas, o projeto utilizará os valores padrão `postgres` e `jdbc:postgresql://localhost:5432/estuda`, respectivamente.

Exemplo opcional no PowerShell:

```powershell
$env:DB_USERNAME = "postgres"
$env:DB_URL = "jdbc:postgresql://localhost:5432/estuda"
```

A variável `DB_PASSWORD` precisa ser definida novamente quando um novo terminal do PowerShell for aberto, a menos que tenha sido configurada permanentemente no sistema.

### Configurar a chave dos tokens

A aplicação gera uma chave aleatória para assinar os tokens JWT quando `JWT_SECRET` não estiver configurada. Essa chave é recriada a cada inicialização, invalidando tokens emitidos antes do reinício. Para ambientes persistentes, configure `JWT_SECRET` com uma chave aleatória de pelo menos 32 caracteres/bytes e não publique essa chave no repositório.

**Windows — PowerShell:**

```powershell
$bytes = New-Object byte[] 48
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
```

**Linux ou macOS — terminal:**

```bash
export JWT_SECRET="$(openssl rand -base64 48)"
```

Os tokens expiram após uma hora. Para alterar esse período, configure `app.jwt.expiration` com uma duração ISO-8601, por exemplo `PT30M`.

## Como executar a aplicação

Abra o terminal na pasta raiz do projeto, onde está localizado o arquivo `pom.xml`.

### Windows — PowerShell

```powershell
# Iniciar a API
.\mvnw.cmd spring-boot:run
```

### Linux ou macOS

```bash
# Necessário apenas se o arquivo não tiver permissão de execução
chmod +x mvnw

# Iniciar a API
./mvnw spring-boot:run
```

A aplicação será iniciada na porta `8080`.

### Verificar se a API está funcionando

Com a aplicação em execução, acesse pelo navegador ou por uma ferramenta de requisições HTTP:

```text
http://localhost:8080/api/v1/status
```

Resposta esperada:

```json
{
  "status": "online",
  "mensagem": "API funcionando corretamente"
}
```

O endereço `http://localhost:8080/` pode retornar erro 404 porque não existe uma rota configurada para a raiz `/`. Para verificar a API, utilize o endpoint `/api/v1/status`.

## Cadastro, autenticação e permissões

Todas as rotas abaixo usam JSON. O cadastro retorna `201 Created` e já fornece um token Bearer; o login retorna `200 OK`. Os perfis aceitos são `ESTUDANTE` e `PROFESSOR`.

### Cadastrar estudante

```http
POST /api/v1/auth/cadastro
Content-Type: application/json

{
  "nome": "Ana Estudante",
  "email": "ana@example.com",
  "senha": "senha-segura-123",
  "tipoPerfil": "ESTUDANTE"
}
```

Para cadastrar um professor, envie `"tipoPerfil": "PROFESSOR"`. Professores iniciam com status `PENDENTE`; durante esse período recebem somente a permissão `ROLE_ESTUDANTE`, podendo usar a área de estudante, mas não funcionalidades protegidas com `ROLE_PROFESSOR`. A permissão de professor é concedida somente após a validação do perfil (ver [Validação de professores](#validação-de-professores)). O token contém apenas o ID do usuário; perfil, status e situação da conta são lidos do banco a cada requisição. Assim, a validação de um professor ou a desativação de uma conta valem na requisição seguinte, sem novo login. O login executa o BCrypt mesmo para e-mails inexistentes, para que o tempo de resposta não revele quais e-mails estão cadastrados.

### Autenticar

```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "email": "ana@example.com",
  "senha": "senha-segura-123"
}
```

A resposta contém `token`, `tipoToken` (`Bearer`) e `expiraEmSegundos`. Envie o token nas rotas autenticadas:

```http
GET /api/v1/auth/me
Authorization: Bearer <token>
```

`/api/v1/auth/me` retorna a identidade e as permissões efetivas do usuário autenticado. O endpoint `/api/v1/status`, cadastro, login e as consultas `GET` do catálogo (`/api/v1/catalogo/**`) são públicos; as demais rotas exigem autenticação. Rotas sob `/api/v1/professores/**` exigem perfil de professor validado; rotas sob `/api/v1/estudantes/**` exigem permissão de estudante. Para autorização por método, utilize também `@PreAuthorize("hasRole('PROFESSOR')")` ou `@PreAuthorize("hasRole('ESTUDANTE')")`. Senhas são armazenadas com BCrypt e nunca retornadas pela API. E-mails duplicados retornam `409 Conflict`, credenciais incorretas `401 Unauthorized` e dados inválidos `400 Bad Request`.

## Catálogo educacional

O catálogo é público (RN-037): visitantes e usuários autenticados consultam sem token. Somente aulas **publicadas** aparecem; aulas em **rascunho** não são listadas e a consulta direta retorna `404` (RN-006, RN-037). A navegação segue a hierarquia `etapa → ano escolar → disciplina → aula`. As respostas são DTOs e as listas são ordenadas pelo campo `ordem`.

| Método | Endpoint | Finalidade |
|---|---|---|
| `GET` | `/api/v1/catalogo/etapas` | Lista as etapas de ensino |
| `GET` | `/api/v1/catalogo/etapas/{etapaId}/anos` | Lista os anos de uma etapa |
| `GET` | `/api/v1/catalogo/anos/{anoId}/disciplinas` | Lista as disciplinas de um ano |
| `GET` | `/api/v1/catalogo/disciplinas/{disciplinaId}/aulas` | Lista as aulas de uma disciplina |
| `GET` | `/api/v1/catalogo/aulas/{aulaId}` | Consulta uma aula e seus materiais |

Exemplo de requisição (sem autenticação):

```http
GET /api/v1/catalogo/etapas
```

O estado de publicação fica na aula (`situacao`: `RASCUNHO` ou `PUBLICADO`, com `publicada_em`), criado pela migration `V4__situacao_publicacao_aula.sql`. Aulas novas nascem como rascunho; as aulas existentes antes da V4 foram marcadas como publicadas. Etapas, anos e disciplinas são a estrutura do catálogo e permanecem visíveis.

As aulas trazem também a `chave` (V13). O detalhe de uma aula retorna os materiais didáticos com `tipo`, `titulo`, `conteudo`, `url` e `ordem`. IDs inexistentes retornam `404 Not Found`; uma relação existente sem itens retorna `200 OK` com uma lista vazia.

### Acesso pelo site (CORS)

O site (pasta `web`) roda em outro endereço, então a API pública só aceita chamadas do navegador vindas dos endereços em `CORS_ORIGENS` (separados por vírgula, sem curinga nem caminho: ex. `https://estuda.exemplo`). Vazio, nenhum site de outra origem acessa a API. No perfil `local`, o padrão é `http://localhost:5500,http://127.0.0.1:5500`. Só `GET`, `POST` e `PUT` com `Authorization` e `Content-Type` são liberados, e sem cookies: o token vai no cabeçalho. A instância administrativa não tem CORS.

### Encerrar a aplicação

No terminal em que o Spring Boot está sendo executado, pressione **Ctrl + C**. Isso encerra a aplicação, mas não desliga o servidor PostgreSQL. Os dados armazenados no PostgreSQL permanecem salvos.

Para iniciar novamente, execute o comando `spring-boot:run` indicado acima.

## Atividades: questões e verificação de respostas

As atividades **exigem login** (RN-037): sem token, a resposta é `401`. Só aparecem questões publicadas de aulas publicadas; o resto responde `404`. As questões chegam **sem gabarito e sem explicação**; os dois só aparecem no resultado da verificação, que é calculado no backend (RN-025, RN-026).

| Método | Endpoint | Finalidade |
|---|---|---|
| `GET` | `/api/v1/aulas/{aulaId}/questoes` | Questões fixas da aula, na ordem |
| `GET` | `/api/v1/disciplinas/{disciplinaId}/pratica?quantidade=10` | Sorteia de 1 a 20 questões de prática, sem repetição |
| `POST` | `/api/v1/questoes/{questaoId}/verificacao` | Verificação avulsa, sem registro: **só professores** (RN-039) |
| `POST` | `/api/v1/tentativas` | Estudante inicia uma tentativa: `{"tipo":"AULA","aulaId":1}` ou `{"tipo":"PRATICA","disciplinaId":1,"quantidade":10}` (201, com as questões) |
| `POST` | `/api/v1/tentativas/{id}/questoes/{questaoId}/verificacao` | Estudante verifica uma questão da tentativa, **uma vez só** (de novo → `409`) |
| `POST` | `/api/v1/tentativas/{id}/finalizacao` | Fecha a tentativa e devolve `acertos`, `total`, `verificadas` e `nota` |
| `GET` | `/api/v1/tentativas?tipo=&disciplinaId=&pagina=` | Histórico do estudante, da mais recente para a mais antiga, 20 por página |
| `GET` | `/api/v1/tentativas/{id}` | Detalhe: cada questão com a resposta e a correção; as não verificadas vêm sem gabarito |
| `GET` | `/api/v1/progresso` | Disciplinas estudadas, taxa de acerto geral e atividades realizadas |
| `GET` | `/api/v1/progresso/disciplinas/{id}` | Progresso e taxas da disciplina e situação de cada aula (primeiro, melhor e último resultado) |
| `GET` | `/api/v1/progresso/enem` | Indicadores do ENEM, separados: resultados por prova e taxa de acerto por disciplina |
| `GET` | `/api/v1/enem/provas` | Provas do ENEM com questões publicadas, da mais recente para a mais antiga |
| `GET` | `/api/v1/enem/provas/{id}/questoes?disciplinaId=` | Prova completa na ordem dos números (ou só uma disciplina dela), sem gabarito; cada questão traz `provaEnemId` e `numero` |
| `GET` | `/api/v1/enem/disciplinas` | Disciplinas com questões do ENEM |
| `GET` | `/api/v1/enem/disciplinas/{id}/questoes?quantidade=10` | Sorteio entre as questões do ENEM da disciplina (1 a 45), sem gabarito |

O corpo da verificação depende do formato (o que faltar conta como errado):

```jsonc
{"alternativa": "B"}                       // múltipla escolha
{"resposta": true}                         // verdadeiro ou falso
{"campos": {"c1": "12,5", "c2": "ferro"}}  // tabela; deslizante usa {"campos": {"valor": "45"}}
{"opcoesMarcadas": [1, 3]}                 // seleção múltipla (posições a partir de 1)
```

Resultado: `correta` (todos os campos certos), `nota` (fração de acertos), `acertos`, `total`, `campos` (certo ou errado por campo), `gabarito` e `explicacao`. Números aceitam vírgula ou ponto, com a tolerância cadastrada; textos ignoram maiúsculas, acentos e espaços extras. Qualquer nota enviada pelo frontend é ignorada.

**Tentativas (RN-027, RN-034):** a tentativa é a sessão. Ela grava as questões apresentadas (as de prática são sorteadas), cada resposta como foi enviada, com a correção do momento, e o resultado ao finalizar; questões não verificadas contam como erradas. Refazer cria outra tentativa; nada é alterado nem apagado (gatilhos da V10). Só o próprio estudante acessa a tentativa (a de outro responde `404`), e professores não têm tentativas, histórico nem progresso (`403`).

**Progresso (RN-033, RN-035):** progresso da disciplina = aulas concluídas ÷ aulas publicadas com questões; taxa de acerto = soma das notas das questões ÷ número de questões, usando a primeira tentativa de cada aula e todas as práticas. Tentativas abertas e do ENEM não contam. Valores de 0 a 1, com duas casas.

**ENEM (RN-029 a RN-032):** o estudante responde numa tentativa do tipo `ENEM`: `{"tipo":"ENEM","provaEnemId":1}` (prova completa), com `"disciplinaId"` para só uma disciplina da prova, ou só `{"tipo":"ENEM","disciplinaId":1,"quantidade":10}` (sorteio). Os resultados do ENEM ficam separados no histórico e no progresso.

## Contas de administração

A equipe de administração (RN-036) é um perfil interno: **não existe endpoint** para criá-lo, ele não pode ser escolhido no cadastro público e suas contas não entram pela API pública (login e token são recusados como credenciais inválidas). A equipe entra só pela instância administrativa, descrita abaixo.

Cada integrante recebe uma conta nominal, criada por um comando interno que roda sem servidor web, registra a criação na auditoria e encerra. A senha é digitada no terminal, sem aparecer na tela nem no log, e precisa ter ao menos 12 caracteres.

```powershell
.\mvnw.cmd -DskipTests package
$env:ADMIN_NOME = "Nome do integrante"
$env:ADMIN_EMAIL = "integrante@exemplo.com"
java -jar (Get-ChildItem target\*.jar -Exclude *plain*).FullName --spring.profiles.active=criar-admin
Remove-Item Env:ADMIN_NOME, Env:ADMIN_EMAIL
```

Use o mesmo `DB_URL`/`DB_PASSWORD` do banco em que a conta deve ser criada. Em ambientes sem terminal interativo, a senha pode vir de `ADMIN_SENHA` (remova a variável logo depois).

## Instância administrativa

A administração roda como um **processo separado** da API pública, com o mesmo código e o perfil `admin` (#026):

| | Instância pública | Instância administrativa |
|---|---|---|
| Como iniciar | sem perfil `admin` | `--spring.profiles.active=admin` |
| Endereço | todas as interfaces, porta 8080 | só `127.0.0.1`, porta 8081 (`ADMIN_ADDRESS`, `ADMIN_PORT`) |
| Rotas | status, cadastro, login, catálogo, atividades, envio da comprovação docente | status, `POST /admin/api/v1/auth/login`, `GET /admin/api/v1/auditoria`, análise da validação docente |
| Tokens | `JWT_SECRET`, emissor `estuda-publico`, 1 h | `ADMIN_JWT_SECRET` (aleatória se vazia), emissor `estuda-admin`, 15 min |
| Usuário do banco | `DB_USERNAME` | `ADMIN_DB_USERNAME` |
| Documentos docentes | `DOCUMENTOS_CHAVE_PUBLICA` (só cifra) | `DOCUMENTOS_CHAVE_PRIVADA` (abre e apaga) |

As rotas administrativas não existem na instância pública: respondem como qualquer rota inexistente. Um token de uma instância é recusado na outra, mesmo que as chaves sejam iguais. Os logins da equipe, aceitos e recusados, ficam na auditoria.

```powershell
java -jar (Get-ChildItem target\*.jar -Exclude *plain*).FullName --spring.profiles.active=admin
```

Fora da máquina local, a equipe chega à porta 8081 por VPN ou túnel SSH; ela nunca deve ser aberta para a internet.

### Validação de professores

O professor ainda não validado envia a comprovação pela API pública; a equipe analisa só na instância administrativa (RN-012 a RN-016; regras de retenção R1 a R9 no vault).

| Instância | Método | Rota | Descrição |
|---|---|---|---|
| Pública | `POST` | `/api/v1/validacao-docente` | `multipart/form-data`: `tipoDocumento` (`CNDB`, `CONTRATO_DE_TRABALHO`, `TERMO_DE_POSSE`, `CTPS`, `CONTRACHEQUE`, `DECLARACAO_DA_INSTITUICAO`, `CARTEIRA_FUNCIONAL_DIGITAL`) e de 1 a 3 `arquivos` PDF, JPG ou PNG de até 5 MB. Uma solicitação pendente por vez |
| Pública | `GET` | `/api/v1/validacao-docente` | Solicitações do professor, com o motivo da recusa (nunca quem analisou) |
| Pública | `POST` | `/api/v1/validacao-docente/{id}/cancelamento` | Cancela a pendente e apaga os documentos na hora |
| Administrativa | `GET` | `/admin/api/v1/validacoes?situacao=PENDENTE` | Fila, das mais antigas para as mais novas |
| Administrativa | `GET` | `/admin/api/v1/validacoes/{id}` | Detalhe, com os metadados dos documentos |
| Administrativa | `GET` | `/admin/api/v1/validacoes/{id}/documentos/{documentoId}` | Download do original (anexo, sem cache); cada abertura vai para a auditoria |
| Administrativa | `POST` | `/admin/api/v1/validacoes/{id}/aprovacao` | Aprova: o professor passa a `VALIDADO` e ganha `ROLE_PROFESSOR` na requisição seguinte |
| Administrativa | `POST` | `/admin/api/v1/validacoes/{id}/recusa` | `{"motivo":"DOCUMENTO_ILEGIVEL"}` (`DOCUMENTO_VENCIDO`, `NAO_COMPROVA_DOCENCIA` ou `OUTRO`, que exige `observacao`) |

Os arquivos ficam no banco **cifrados**: cada um com uma chave AES-256 própria, protegida por uma chave RSA. A instância pública só tem a chave pública (cifra, mas não abre) e não sobe se receber a privada. Uma rotina diária da instância administrativa apaga o conteúdo 30 dias depois da decisão (`app.documentos.retencao`); ficam só tipo, tamanho, *hash* e o registro da análise. Gere o par de chaves uma vez e guarde a privada fora do repositório:

```powershell
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out documentos-privada.pem
openssl pkey -in documentos-privada.pem -pubout -out documentos-publica.pem
```

O conteúdo de `documentos-publica.pem` vai em `DOCUMENTOS_CHAVE_PUBLICA` (instância pública) e o de `documentos-privada.pem` em `DOCUMENTOS_CHAVE_PRIVADA` (só a administrativa). Sem chaves, cada instância gera um par temporário, apenas para desenvolvimento: o que for enviado não poderá ser aberto pela outra instância nem depois de reiniciar.

### Usuários de banco com permissões mínimas

Em produção, cada instância usa um usuário de banco próprio. O script `scripts/db/usuarios-banco.sql` cria `estuda_publico` (sem acesso à auditoria, sem ler os documentos docentes nem mudar o status de validação) e `estuda_admin` (sem permissão de excluir contas). Rode-o com o dono do banco depois das migrations, e de novo a cada migration nova:

```powershell
psql -U postgres -d estuda -f scripts\db\usuarios-banco.sql
```

Defina as senhas dos dois usuários com `\password` no `psql`. Com usuários restritos, as instâncias sobem com `FLYWAY_ENABLED=false`: as migrations e o comando `criar-admin` rodam com o dono do banco, na implantação. Em desenvolvimento, nada disso é obrigatório: as duas instâncias funcionam com o usuário `postgres`.

## Questionário de personalização

Opcional e só para estudantes (RN-017 a RN-019; professores recebem `403` e nada é gravado para eles). Sem resposta, o questionário está `PENDENTE` e o site o oferece logo após o login.

| Método | Endpoint | Finalidade |
|---|---|---|
| `GET` | `/api/v1/preferencias` | Situação (`PENDENTE`, `RESPONDIDO` ou `IGNORADO`) e respostas |
| `PUT` | `/api/v1/preferencias` | Responde ou atualiza; substitui todas as respostas anteriores |
| `POST` | `/api/v1/preferencias/ignorar` | Ignora (`204`); depois de responder, `409` |

```json
{ "anoEscolarId": 12, "disciplinaIds": [31, 32], "metodologias": ["VIDEO", "ATIVIDADES_PRATICAS"], "interesseEnem": true }
```

Só `interesseEnem` é obrigatório. As disciplinas de interesse precisam ser do ano escolhido (até 20), e as metodologias são `TEXTO`, `VIDEO` e `ATIVIDADES_PRATICAS`.

## Site (pasta `web`)

O site do Estuda fica em [`web/`](web/README.md): HTML, CSS e JavaScript puros, integrado a esta API (catálogo, conta, questões e progresso). Para rodar, suba a API com o perfil `local` e, dentro de `web`, execute `npm run dev` (abre em `http://localhost:5500`, já liberado no CORS do perfil `local`). Os testes de navegador (`npm test` em `web`) sobem a API do jar gerado por `mvnw package`, num banco temporário com o usuário restrito, e apagam tudo no fim.

## Testes e build

Os testes automatizados utilizam PostgreSQL com o perfil `test`, em um banco **separado**, `estuda_test`, para nunca alterar os dados do banco de desenvolvimento. Antes de executá-los, mantenha o serviço PostgreSQL ligado, crie o banco (`CREATE DATABASE estuda_test;`) e configure `DB_PASSWORD`. Para outro servidor ou banco de testes, use `TEST_DB_URL`, `TEST_DB_USERNAME` e `TEST_DB_PASSWORD`; a variável `DB_URL` é ignorada nos testes de propósito.

**Windows — PowerShell:**

```powershell
# Executar os testes automatizados
.\mvnw.cmd test

# Limpar e gerar o pacote da aplicação
.\mvnw.cmd clean package
```

**Linux ou macOS:**

```bash
# Executar os testes automatizados
./mvnw test

# Limpar e gerar o pacote da aplicação
./mvnw clean package
```

O teste `DatabaseConnectionTest` verifica se a conexão está ativa e confirma que o SGBD conectado é PostgreSQL. Não há banco alternativo ou banco em memória no projeto.

### Verificação manual do catálogo

1. Inicie o PostgreSQL, configure `DB_PASSWORD` e execute `.\mvnw.cmd spring-boot:run` no Windows ou `./mvnw spring-boot:run` no Linux/macOS.
2. Faça as requisições da tabela de endpoints do catálogo sem token.
3. Para que uma aula apareça, ela precisa estar com `situacao = 'PUBLICADO'` e `publicada_em` preenchida.
4. Execute as consultas na ordem: etapas, anos, disciplinas, aulas e detalhe da aula. Use os IDs retornados para montar a próxima URL.
5. Confirme que a consulta de detalhe retorna `materiais` e que os itens estão ordenados por `ordem`.
6. Verifique os cenários de erro: um ID inexistente, como `999999`, ou uma aula em rascunho deve retornar `404`.
7. Para validar automaticamente o mesmo fluxo, pare a aplicação se necessário e execute `.\mvnw.cmd test` (ou `./mvnw test`). O teste `CatalogoEducacionalControllerIntegrationTest` cobre a navegação sem login, a ocultação de rascunhos e IDs inexistentes.

## Como o backend está organizado

Um pacote por módulo, cada um com `controller`, `dto`, `service` e, quando acessa dados, `repository` e `entity`. Fluxo: **requisição HTTP → Controller → Service → Repository → PostgreSQL**.

| Módulo | Responsabilidade |
|---|---|
| `usuario` | Cadastro, login, tokens e perfis |
| `conteudo` | Catálogo: etapa → ano → disciplina → aula → materiais |
| `atividade` | Questões, correção, tentativas, progresso e ENEM |
| `personalizacao` | Questionário de preferências do estudante |
| `validacao` | Comprovação docente com documentos cifrados |
| `administracao` | Contas da equipe, login administrativo e auditoria |
| `config`, `common`, `status` | Segurança e CORS, tratamento de erros, saúde da API |

As decisões de arquitetura e o detalhamento ficam na documentação interna da equipe (vault do Obsidian).

## Regras de negócio

Regras definidas para a plataforma. Já estão implementadas as de contas e perfis (RN-001 a RN-004, RN-036), catálogo (RN-005, RN-006), validação docente (RN-012 a RN-016), questionário (RN-017 a RN-019), atividades e correção (RN-022 a RN-028), ENEM (RN-029 a RN-032) e progresso (RN-033 a RN-035). As de contribuição de professores (RN-007 a RN-011) e recomendações (RN-020, RN-021) estão nas [melhorias futuras](#melhorias-futuras).

<details>
<summary>Ver todas as regras</summary>

### Usuários, perfis e permissões

- **RN-001 — Contas individuais:** cada usuário deverá possuir uma conta individual, com seus próprios dados, email, senha e histórico.
- **RN-002 — Perfis de usuário:** a plataforma deverá distinguir estudantes e professores, disponibilizando funcionalidades de acordo com as permissões de cada perfil.
- **RN-036 — Equipe de administração:** perfil interno, sem cadastro público e invisível no site; contas nominais criadas internamente e ações registradas em auditoria.
- **RN-003 — Privacidade:** o estudante poderá consultar seu próprio histórico e progresso. Não poderá consultar nem alterar os dados privados de outro estudante.
- **RN-004 — Validação do docente:** as permissões de professor somente serão liberadas após a validação da condição docente pela equipe responsável.

### Conteúdos didáticos e contribuição dos professores

- **RN-005 — Hierarquia dos conteúdos:** os conteúdos são modelados por etapa de ensino, ano escolar, disciplina e aula. Cada ano pertence a uma etapa; disciplinas pertencem a um ano; aulas pertencem a uma disciplina.
- **RN-006 — Acesso aos conteúdos:** visitantes e estudantes terão acesso aos conteúdos publicados e disponibilizados na plataforma.
- **RN-007 — Cadastro e edição:** o professor poderá cadastrar conteúdos e editar seus rascunhos, além de enviar sugestões de novas aulas e propostas de melhoria ou correção de aulas existentes.
- **RN-008 — Avaliação de sugestões:** toda sugestão de novo conteúdo ou alteração de conteúdo compartilhado deverá ser avaliada pela equipe de desenvolvimento e manutenção da plataforma antes de ser publicada.
- **RN-009 — Incorporação das sugestões:** uma sugestão aprovada será incorporada ao conteúdo oficial; uma sugestão não aprovada não deverá alterar o material publicado.
- **RN-010 — Créditos de contribuição:** o professor que tiver uma contribuição aprovada e incorporada deverá receber crédito de autoria/colaboração junto ao conteúdo correspondente. Os créditos de contribuição deverão ser diferenciados das referências bibliográficas utilizadas na elaboração do material.
- **RN-011 — Histórico de alterações:** o histórico de alterações deverá identificar a contribuição recebida e a decisão de aprovação/rejeição, ao menos para fins de controle editorial.

### Validação do perfil de professor

- **RN-012 — Método de comprovação:** a primeira opção recomendada para comprovação será a Carteira Nacional Docente do Brasil (CNDB), com conferência de autenticidade e validade, inclusive por seu QR Code quando disponível.
- **RN-013 — Métodos alternativos:** caso o candidato não apresente CNDB, poderão ser avaliados documentos alternativos, como contrato de trabalho, termo de posse/nomeação, CTPS, contracheque, declaração da instituição de ensino ou carteira funcional digital.
- **RN-014 — Registro:** a validação da CNDB ou dos documentos alternativos será responsabilidade da equipe de desenvolvimento e manutenção da plataforma. Qualquer integrante da equipe poderá realizar a análise. A decisão deverá registrar o resultado, a data e o integrante da equipe responsável pela análise.
- **RN-015 — Proteção dos dados:** os documentos comprobatórios deverão ter acesso restrito à equipe autorizada e não poderão ser disponibilizados publicamente, nem ser expostos em respostas da API, páginas públicas ou registros de log.
- **RN-016 — Prazo da verificação:** a plataforma solicita somente o tipo do documento e de 1 a 3 arquivos. Os documentos ficam cifrados enquanto a solicitação estiver pendente e por mais 30 dias após a decisão; depois o conteúdo é apagado e fica só o registro da análise. Também são apagados na hora quando o professor cancela a solicitação.

### Questionário e personalização

- **RN-017 — Primeiro acesso:** no primeiro acesso, o estudante poderá responder a um questionário sobre escolaridade, disciplinas de interesse, metodologias preferidas e interesse em questões do ENEM.
- **RN-018 — Questionário opcional:** o questionário será opcional. O estudante poderá ignorá-lo e acessar a página inicial normalmente.
- **RN-019 — Correção sob solicitação:** as respostas somente deverão ser corrigidas após o estudante acionar a opção de verificar resposta ou finalizar a atividade correspondente. O estudante poderá preencher ou atualizar suas preferências posteriormente.
- **RN-020 — Recomendações de conteúdo:** no MVP, as recomendações serão básicas e poderão considerar preferências por vídeos, textos, atividades práticas, disciplinas e conteúdos de interesse.
- **RN-021 — Recomendações avançadas:** recomendações adaptativas avançadas, que utilizem histórico e desempenho para alterar continuamente a trilha, ficarão para versões futuras.

### Atividades, questões e correção

- **RN-022 — Aleatoriedade das questões:** as questões inseridas durante as aulas teóricas serão fixas, mantendo o mesmo conjunto de questões associado à aula. As atividades da área de prática serão selecionadas aleatoriamente a partir de um banco de questões.
- **RN-023 — Questões de ENEM:** as questões da área ENEM também serão obtidas do banco de questões, respeitando o filtro escolhido pelo estudante.
- **RN-024 — Gabarito e correção:** cada questão objetiva deverá possuir previamente cadastrada uma resposta correta/gabarito, que servirá de base para a correção.
- **RN-025 — Confirmação de resposta:** a correção somente será realizada quando o estudante acionar “Verificar resposta” ou a ação de finalizar/corrigir a atividade correspondente.
- **RN-026 — Correção:** a correção e o cálculo do resultado deverão ser realizados pela API/backend, utilizando o gabarito e a regra de correção cadastrados. O frontend não deverá definir nem enviar a nota final como fonte de verdade, e o gabarito não deverá ser exposto ao estudante antes da correção.
- **RN-027 — Repetição/registro de atividades:** o estudante poderá refazer atividades. Cada tentativa deverá ser registrada separadamente, sem apagar as tentativas anteriores. O registro deverá conter, no mínimo, o estudante, a atividade/sessão, as questões apresentadas, as respostas enviadas, a data/hora e o resultado calculado.
- **RN-028 — Formato da questão:** cada formato de questão deverá possuir tipo de resposta e regra de correção compatíveis com seu gabarito.

### Preparação para o ENEM

- **RN-029 — Provas anteriores:** o estudante poderá escolher uma prova de um ano específico para resolver.
- **RN-030 — Disciplinas:** como alternativa, o estudante poderá selecionar uma disciplina (por exemplo, Matemática) para responder questões daquela área.
- **RN-031 — Seleção por ano:** quando selecionar um ano, a plataforma deverá apresentar as questões vinculadas à prova/ano selecionado; quando selecionar uma disciplina, deverá buscar questões do banco que correspondam ao filtro escolhido.
- **RN-032 — Resultados:** o resultado da preparação para o ENEM deverá ficar registrado no histórico individual e ser identificável separadamente das atividades das aulas e da prática geral.

### Progresso e histórico

- **RN-033 — Progresso:** o progresso deverá considerar as atividades concluídas e os resultados registrados no servidor. O estudante poderá consultar seu progresso a qualquer momento após autenticar-se.
- **RN-034 — Histórico:** o histórico deverá preservar tentativas anteriores, mesmo quando o estudante refizer a mesma atividade.
- **RN-035 — Dados gerais:** a fórmula de progresso e os indicadores exibidos (por exemplo, melhor resultado, última tentativa, média ou taxa de acerto) deverão ser definidos antes de serem implementados.

</details>

## Links do projeto

- [Apresentação e planejamento do Estuda no Canva](https://www.canva.com/design/DAHYjcQQGmQ/TiOBHjucKEE0DI1pzeEboQ/edit)

---

Desenvolvido como projeto de especialização em backend.
