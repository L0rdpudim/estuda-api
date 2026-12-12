## Contexto geral do projeto

O projeto **Apoio Estudos API** é uma aplicação backend desenvolvida em **Java 21**, utilizando **Spring Boot 4.1.2**, responsável por oferecer serviços de autenticação, gerenciamento de usuários e consulta de conteúdos educacionais.

A aplicação utiliza uma arquitetura organizada em camadas:

```text
Requisição HTTP
      ↓
Controller
      ↓
Service
      ↓
Repository
      ↓
PostgreSQL
```

O banco de dados é versionado pelo **Flyway**, enquanto o **Spring Data JPA/Hibernate** realiza o mapeamento entre as entidades Java e as tabelas do PostgreSQL.

---

## Inicialização da aplicação

O ponto de entrada está em:

`src/main/java/br/com/estuda/apoioestudos/ApoioEstudosApiApplication.java`

Essa classe contém o método `main` e inicializa o Spring Boot por meio de:

```java
SpringApplication.run(...)
```

A configuração geral está em:

- `src/main/resources/application.properties`
- `src/main/resources/application-local.properties`
- `src/test/resources/application-test.properties`

`application.properties` concentra o que vale para todos os ambientes: nome, porta `8080`, conexão com PostgreSQL por variáveis de ambiente, `ddl-auto=validate`, `open-in-view=false` e JWT (`JWT_SECRET`, `JWT_EXPIRATION`). Os perfis só sobrescrevem o necessário:

- `local` (padrão): exibe o SQL gerado.
- `test`: banco isolado `estuda_test` e segredo JWT fixo.

O Flyway usa a configuração padrão do Spring Boot (`classpath:db/migration`).

---

## Segurança e autenticação

A configuração de segurança está em:

`src/main/java/br/com/estuda/apoioestudos/config/SecurityConfig.java`

Essa classe configura:

- API stateless.
- Autenticação por Bearer Token.
- Desativação de login por formulário e HTTP Basic.
- Proteção das rotas por perfil.
- Permissão pública para status, cadastro, login e leitura do catálogo.
- Restrição das rotas de professores e estudantes.

As principais regras são:

```text
/api/v1/status              → público
/api/v1/auth/cadastro       → público
/api/v1/auth/login          → público
GET /api/v1/catalogo/**     → público (somente aulas publicadas)
/api/v1/professores/**      → requer PROFESSOR
/api/v1/estudantes/**       → requer ESTUDANTE
```

O filtro responsável por interceptar e validar os tokens está em:

`src/main/java/br/com/estuda/apoioestudos/config/JwtAuthenticationFilter.java`

Ele:

1. Lê o header `Authorization`.
2. Verifica se ele utiliza o formato `Bearer <token>`.
3. Valida o token.
4. Obtém o ID do usuário.
5. Carrega o usuário e o perfil no banco, em uma consulta pela chave primária. Conta inexistente ou desativada recebe `401`.
6. Calcula as permissões pelo perfil **atual** (desativação e validação do professor valem na requisição seguinte) e registra a autenticação no contexto do Spring Security.

---

## Funcionamento do `JwtService`

O arquivo principal relacionado ao JWT é:

`src/main/java/br/com/estuda/apoioestudos/usuario/service/JwtService.java`

O `JwtService` é responsável por criar e validar tokens JWT.

### Geração da chave

Quando `app.jwt.secret` não está configurada, o serviço gera uma chave aleatória HS256:

```java
Jwts.SIG.HS256.key().build()
```

Quando uma chave é fornecida pela variável de ambiente `JWT_SECRET`, ela é usada após a validação de tamanho mínimo.

A chave aleatória é criada novamente a cada inicialização da aplicação. Portanto, tokens emitidos antes de um reinício deixam de ser válidos. Em ambientes persistentes, é recomendado configurar uma chave fixa e segura por variável de ambiente.

### Geração do token

O método `gerarToken` cria um token contendo apenas:

- ID do usuário (`sub`).
- Emissor (`iss`) e público-alvo (`aud`) da instância.
- Data de emissão.
- Data de expiração.

Perfil, status e e-mail não vão no token: são lidos do banco a cada requisição. Assim, o token não expõe dados pessoais (o conteúdo de um JWT é legível por quem o possui), e mudanças de perfil não dependem da expiração.

### Validação do token

O método `validarToken` verifica assinatura, expiração, emissor e público-alvo do JWT e retorna o ID do usuário. Emissor e público-alvo (`app.jwt.issuer`, `app.jwt.audience`) diferem entre a instância pública e a administrativa, então um token não vale na outra. Caso o token esteja expirado, inválido ou tenha sido alterado, a validação falha.

A validade padrão é de uma hora e pode ser alterada por:

```properties
app.jwt.expiration=PT1H
```

---

## Módulo de usuários

O módulo de usuários está em:

`src/main/java/br/com/estuda/apoioestudos/usuario/`

### Entidade `Usuario`

Arquivo:

`usuario/entity/Usuario.java`

Representa a conta do usuário e armazena:

- Nome.
- E-mail.
- Hash da senha.
- Status ativo.
- Datas de criação e atualização.
- Perfil associado.

A senha nunca é armazenada diretamente. Ela é convertida para hash utilizando BCrypt.

### Entidade `PerfilUsuario`

Arquivo:

`usuario/entity/PerfilUsuario.java`

Representa os dados de autorização do usuário, como:

- Tipo do perfil.
- Estudante ou professor.
- Status de validação do professor.

### `UsuarioRepository`

Arquivo:

`usuario/repository/UsuarioRepository.java`

Responsável pelas consultas relacionadas aos usuários, como:

- Buscar por e-mail.
- Verificar se um e-mail já existe.
- Persistir novos usuários.

### `UsuarioService`

Arquivo:

`usuario/service/UsuarioService.java`

Concentra as regras de negócio para:

- Cadastro.
- Validação de senha.
- Normalização de e-mail.
- Verificação de duplicidade.
- Autenticação.
- Geração do token JWT.

### `UsuarioController`

Arquivo:

`usuario/controller/UsuarioController.java`

Disponibiliza endpoints de:

- Cadastro.
- Login.
- Consulta do usuário autenticado.

Os DTOs utilizados nesse fluxo estão em:

`usuario/dto/`

Eles representam as requisições e respostas de autenticação sem expor informações sensíveis, como o hash da senha.

---

## Módulo de conteúdos educacionais

O módulo de conteúdos está em:

`src/main/java/br/com/estuda/apoioestudos/conteudo/`

A hierarquia do catálogo é:

```text
Etapa de ensino
    └── Ano escolar
          └── Disciplina
                └── Aula
                      └── Material didático
```

### Entidades

Os arquivos principais são:

- `conteudo/entity/EntidadeCatalogo.java`
- `conteudo/entity/EtapaEnsino.java`
- `conteudo/entity/AnoEscolar.java`
- `conteudo/entity/Disciplina.java`
- `conteudo/entity/Aula.java`
- `conteudo/entity/MaterialDidatico.java`
- `conteudo/entity/TipoMaterialDidatico.java`
- `conteudo/entity/SituacaoPublicacao.java`

`EntidadeCatalogo` centraliza o ID das entidades do catálogo.

Cada entidade possui relacionamentos JPA com o nível seguinte da hierarquia. As listas são ordenadas pelo campo `ordem`.

Os materiais podem ser:

- `TEXTO`
- `VIDEO`
- `REFERENCIA`

### Repositories

Os repositórios estão em:

`conteudo/repository/`

Eles permitem consultar os dados por relacionamento:

- Etapas de ensino.
- Anos de uma etapa.
- Disciplinas de um ano.
- Aulas de uma disciplina.

### `CatalogoEducacionalService`

Arquivo:

`conteudo/service/CatalogoEducacionalService.java`

Responsável por:

- Consultar as etapas.
- Consultar os anos escolares.
- Consultar as disciplinas.
- Consultar as aulas.
- Consultar o conteúdo completo de uma aula.
- Converter entidades em DTOs.
- Verificar se os IDs informados existem.
- Retornar erro quando um recurso não é encontrado.

As consultas são realizadas com `@Transactional(readOnly = true)`.

### `CatalogoEducacionalController`

Arquivo:

`conteudo/controller/CatalogoEducacionalController.java`

Disponibiliza os endpoints:

```text
GET /api/v1/catalogo/etapas
GET /api/v1/catalogo/etapas/{etapaId}/anos
GET /api/v1/catalogo/anos/{anoId}/disciplinas
GET /api/v1/catalogo/disciplinas/{disciplinaId}/aulas
GET /api/v1/catalogo/aulas/{aulaId}
```

Essas rotas são públicas (RN-037) e aceitam apenas `GET`. Somente aulas com `situacao = PUBLICADO` são listadas; a consulta de uma aula em rascunho retorna `404`, sem revelar sua existência.

Os DTOs estão em:

`conteudo/dto/`

Eles impedem que as entidades JPA sejam expostas diretamente pela API.

---

## Módulo de administração

O módulo está em:

`src/main/java/br/com/estuda/apoioestudos/administracao/`

- **Perfil `ADMINISTRACAO`** (`TipoPerfil`): interno, sem status de validação. O cadastro público usa outro enum, `TipoCadastro` (só `ESTUDANTE` e `PROFESSOR`), então enviar `"ADMINISTRACAO"` resulta em `400`.
- **Sem acesso pela API pública:** `Usuario.podeUsarApiPublica()` recusa contas inativas e de administração, tanto no login (mesma resposta de credencial errada, sem revelar a conta) quanto no filtro JWT (`401`).
- **Instância administrativa (perfil `admin`):** `application-admin.properties` faz o processo escutar só em `127.0.0.1:8081`, com chave, emissor (`estuda-admin`) e validade (15 min) próprios. O `SecurityConfig` tem uma cadeia por instância (`cadeiaPublica` com `@Profile("!admin")`, `cadeiaAdministrativa` com `@Profile("admin")`), ambas negando por padrão. Os controllers públicos (`UsuarioController`, `CatalogoEducacionalController`) usam `@Profile("!admin")`, e o `AdministracaoController` usa `@Profile("admin")`: cada instância só carrega as próprias rotas.
- **Filtro JWT por instância:** `JwtAuthenticationFilter.publico` aceita estudantes e professores; `JwtAuthenticationFilter.administrativo`, só administração (`ROLE_ADMIN`).
- **Login da equipe (`AutenticacaoAdministrativaService`):** usa `UsuarioService.verificarCredenciais` (BCrypt em tempo constante, compartilhado com o login público), aceita só contas ativas de administração e registra `LOGIN_ADMINISTRATIVO` (com o responsável) ou `LOGIN_ADMINISTRATIVO_RECUSADO` (com o e-mail informado).
- **`AdministradorService.criar`:** valida e-mail e senha (mínimo de 12 caracteres), recusa e-mail repetido, grava a conta e registra `CONTA_ADMINISTRATIVA_CRIADA` na auditoria, na mesma transação.
- **`CriarAdministradorRunner`:** comando interno, ativo só no perfil `criar-admin`, que roda sem servidor web (`application-criar-admin.properties`), lê nome e e-mail de `ADMIN_NOME`/`ADMIN_EMAIL` e a senha do terminal (ou de `ADMIN_SENHA`), e encerra. Como não há servidor web nesse perfil, o `SecurityFilterChain` usa `@ConditionalOnWebApplication`.
- **Auditoria (`RegistroAuditoria`):** responsável (nulo quando é script), ação, alvo, detalhe e data. A entidade é `@Immutable`, o repositório só oferece inclusão e consulta, e gatilhos no banco recusam `UPDATE`, `DELETE` e `TRUNCATE`.

## Módulo de atividades (questões e gabaritos)

O módulo está em:

`src/main/java/br/com/estuda/apoioestudos/atividade/`

- **Formatos (`atividade.formato`):** `DefinicaoQuestao` é uma interface selada com um record por formato: `MultiplaEscolha` (3 a 5 alternativas, uma correta), `VerdadeiroFalso` (questões de duas opções), `Tabela` (células fixas e campos `NUMERO`/`TEXTO`, com valor esperado, tolerância ou respostas aceitas por campo) e `Interativa` (`Deslizante` e `SelecaoMultipla`). Cada record valida tudo no construtor, então uma definição incoerente não é criada nem lida do banco.
- **Estrutura × gabarito:** cada componente dos records é marcado com `@JsonView` (`Estrutura` ou `Gabarito`). A `Questao` grava as duas visões em colunas JSONB separadas e só remonta a definição completa em `definicao()`, para a correção. Não existe getter do gabarito.
- **`Questao`:** criada por `deAula` (fixa e ordenada; só múltipla escolha ou verdadeiro ou falso), `dePratica` (banco sorteável) ou `doEnem` (com `ProvaEnem` e disciplina). Nasce como rascunho e tem `publicar()`, como as aulas.
- **`QuestaoResponse`:** o que o estudante vê antes de responder: id, formato, enunciado e estrutura. Sem gabarito e sem explicação.
- **Banco (V8):** restrições repetem as regras principais (formato de questão de aula, ENEM com prova, JSON como objeto) e as chaves estrangeiras não têm cascata, para não perder questões usadas em tentativas.
- **Correção (`corrigir`):** cada record de formato corrige uma `Resposta` e devolve uma `Correcao` (certo/errado por campo, gabarito a exibir, `acertos`, `total`, `correta` e `nota` com duas casas). Números aceitam vírgula ou ponto e usam a tolerância cadastrada; textos são comparados sem maiúsculas, acentos e espaços extras (`Validacao`).
- **`AtividadeService`:** questões fixas da aula publicada, sorteio de prática (`ORDER BY random()`, de 1 a 20, sem repetição) e a verificação avulsa, que é só de professores (RN-039; estudante → 403). Só conteúdo publicado; questão de aula em rascunho responde 404.
- **Tentativas (`Tentativa`, `RespostaTentativa`, `TentativaService`, `TentativaController`):** a tentativa é a sessão (RN-027). `iniciar` (só estudantes) grava as questões apresentadas em `tb_tentativa_questao` (`@ElementCollection` com `@OrderColumn`); `verificar` aceita só questões da tentativa, uma vez cada (D7; a chave única `(tentativa_id, questao_id)` garante isso no banco), e grava a resposta e a correção em JSONB; `finalizar` calcula `acertos`, `total` e `nota` (média das notas; não verificadas valem 0). A tentativa é buscada com trava (`PESSIMISTIC_WRITE`) e só pelo dono: a de outro estudante responde 404. Vínculos por ID, sem navegar por outros módulos.
- **Erros novos em `common`:** `ConflitoException` (409, ex.: questão já verificada, tentativa finalizada) e `AcaoNaoPermitidaException` (403 com motivo, ex.: professor iniciando tentativa).
- **`AtividadeController`** (`@Profile("!admin")`): `GET /api/v1/aulas/{id}/questoes`, `GET /api/v1/disciplinas/{id}/pratica` e `POST /api/v1/questoes/{id}/verificacao`, todos autenticados pela regra `anyRequest().authenticated()` da cadeia pública.
- **`RecursoNaoEncontradoException`** (em `common`, antiga `CatalogoNaoEncontradoException`): 404 do catálogo e das atividades. O catálogo oferece `exigirAulaPublicada` e `exigirDisciplina` para outros módulos, sem expor os repositories.
- As regras completas estão na documentação interna (nota "Formatos de questão e correção").

## Tratamento de erros

O tratamento global está em:

`src/main/java/br/com/estuda/apoioestudos/common/ApiExceptionHandler.java`

Essa classe converte exceções em respostas HTTP padronizadas, sempre no formato `{"mensagem": "..."}`. As respostas 401/403 geradas pelo Spring Security e pelo filtro JWT usam o mesmo formato, pelo método `ApiExceptionHandler.escrever`. Erros de validação informam o campo (ex.: `email: deve ser um endereço de e-mail bem formado`). `IllegalArgumentException` é reservada às validações de domínio, cujas mensagens são escritas para o usuário.

Exemplos:

```text
400 Bad Request       → dados inválidos, JSON malformado ou parâmetro de tipo errado
401 Unauthorized      → credenciais ou token inválido
403 Forbidden         → usuário sem permissão
404 Not Found         → recurso inexistente
405 Method Not Allowed → método HTTP não suportado na rota
409 Conflict          → e-mail já cadastrado
```

A exceção específica do catálogo está em:

`conteudo/service/CatalogoNaoEncontradoException.java`

Ela é usada quando uma etapa, ano, disciplina ou aula não existe.

---

## Endpoint de status

O endpoint de status é dividido em:

- `status/controller/StatusController.java`
- `status/service/StatusService.java`
- `status/dto/StatusResponse.java`

O endpoint:

```text
GET /api/v1/status
```

é público e serve para verificar se a API está funcionando.

---

## Banco de dados e migrations

As migrations estão em:

`src/main/resources/db/migration/`

Principais arquivos:

- `V1__configuracao_inicial.sql`
- `V2__usuarios.sql`
- `V3__catalogo_educacional.sql`
- `V4__situacao_publicacao_aula.sql` (estado de publicação das aulas)
- `V5__remover_tb_teste_conexao.sql` (remove a tabela usada só para validar o Flyway)
- `V6__url_material_somente_http.sql` (URLs de materiais apenas `http`/`https`, contra XSS)
- `V7__perfil_administracao_e_auditoria.sql` (perfil `ADMINISTRACAO` e auditoria administrativa imutável)
- `V8__questoes_e_gabaritos.sql` (questões de aula, prática e ENEM; estrutura e gabarito em JSONB separados)
- `V9__auditoria_sem_truncate.sql` (gatilho que recusa `TRUNCATE` na auditoria, que o gatilho por linha da V7 não pegava)
- `V10__tentativas.sql` (tentativas, questões apresentadas e respostas verificadas; gatilhos impedem alterar e apagar, exceto a finalização)

A migration `V3` cria as tabelas:

```text
tb_etapa_ensino
tb_ano_escolar
tb_disciplina
tb_aula
tb_material_didatico
```

Também são definidas:

- Chaves estrangeiras.
- Relacionamentos em cascata.
- Restrições de campos obrigatórios.
- Ordem dos itens.
- Unicidade por nível da hierarquia.
- Tipos válidos de material didático.

---

## Testes

Os testes estão em:

`src/test/java/br/com/estuda/apoioestudos/`

Os principais grupos são:

- Testes de contexto da aplicação.
- Testes de conexão com o banco.
- Testes do filtro JWT.
- Testes de usuários.
- Testes de entidades.
- Testes do repositório do catálogo.
- Testes de integração dos endpoints do catálogo.

O teste principal do catálogo é:

`conteudo/controller/CatalogoEducacionalControllerIntegrationTest.java`

Ele valida:

- Navegação pela hierarquia educacional.
- Consulta dos materiais de uma aula.
- Acesso sem login e ocultação de rascunhos.
- Respostas `404` para IDs inexistentes.

A execução da suíte é feita com:

```powershell
.\mvnw.cmd test
```

O projeto atualmente possui testes de integração que dependem de um PostgreSQL ativo e configurado.
