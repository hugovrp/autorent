# 🚗 AutoRent - Sistema de Locação de Veículos

Sistema corporativo (Jakarta EE) para gestão de uma locadora de veículos: cadastro de clientes, agências e frota, reservas, retirada e devolução de veículos, painel administrativo, API REST (com importação XML/JSON), API GraphQL e notificações assíncronas via JMS.

O sistema é dividido em **cinco projetos**:

- 🧩 **Backend EJB (`AutoRent`)** com regras de negócio, persistência (JPA/Hibernate + PostgreSQL) e mensageria JMS (produtores, agendador e consumidor MDB)
- 🌐 **Aplicação web (`AutoRentWeb`)** com telas JSF e **API REST (JAX-RS)** sob `/api`
- 🖥️ **Client Java SE (`AutoRentDesktop`)** em Swing para funcionários, acessando os EJBs remotamente
- 🧬 **API GraphQL (`AutoRentGraphQL`)** em Spring Boot (porta `9090`), consumindo os EJBs via JNDI remoto
- 📦 **Client JAR (`AutoRentClient`)** com entidades, enums, DTOs e interfaces `@Remote`, compartilhado entre os módulos

<br>

## 🌐 Tecnologias

| Item | Versão / Detalhe |
|---|---|
| **Java (EJB, Client e Web)** | 17 (conforme facets do Eclipse) |
| **Java (GraphQL)** | 21 (Spring Boot 4.1.2 + Spring for GraphQL) |
| **Java (Desktop Swing)** | Projeto configurado com compliance **25** no Eclipse (ajuste em *Properties → Java Compiler* se usar outro JDK) |
| **Jakarta EE** | 10 (EJB 4.0, JPA 3.0, Faces 4.0, JAX-RS, JSON-B, JAXB, JMS, Mail, CDI, Servlet 6.x) |
| **Servidor de aplicação** | **WildFly 27+ / 41** rodando com o perfil **`standalone-full.xml`** (necessário para JMS) |
| **Persistência** | Hibernate (provider JPA do WildFly) + `PostgreSQLDialect` |
| **Banco de dados** | PostgreSQL |
| **Web / REST** | JSF (Facelets/XHTML) + JAX-RS (RESTEasy) com importação XML e JSON |
| **Mensageria / E-mail** | Jakarta Messaging (ActiveMQ Artemis embutido no WildFly) + Jakarta Mail |
| **Clients remotos** | Desktop (Swing) e GraphQL (Spring Boot) via JNDI `remote+http` (`jboss-client.jar`) |
| **Senhas** | PBKDF2WithHmacSHA256, 120.000 iterações, sal aleatório de 16 bytes |

<br>

## 📁 Estrutura dos projetos

```
AutoRent/            → Módulo EJB (session beans, MDB, JMS, persistence.xml, ejb-jar.xml)
AutoRentClient/      → Utility project: entidades, enums, DTOs, mensagens e interfaces @Remote
AutoRentWeb/         → WAR: managed beans CDI, páginas XHTML, filtro de acesso e API REST (/api)
AutoRentDesktop/     → Aplicação Java SE (Swing) usada pelos funcionários
AutoRentGraphQL/     → Aplicação Spring Boot (porta 9090) com a API GraphQL via JNDI remoto
```

### Principais beans (EJB / MDB)

| Bean | Tipo | Responsabilidade |
|---|---|---|
| `UsuarioSB` | `@Stateful` | Login/logout e usuário autenticado |
| `OperacaoLocacaoSB` | `@Stateful` | Fluxo de nova locação (agências, veículo, período, confirmação) |
| `ClienteSB` | `@Stateless` | CRUD e pesquisa de clientes |
| `AgenciaSB` | `@Stateless` | CRUD e pesquisa de agências |
| `VeiculoSB` | `@Stateless` | CRUD, consultas e transição de status de veículos |
| `AcessorioSB` | `@Stateless` | Acessórios dos veículos |
| `LocacaoSB` | `@Stateless` | Consultas, retirada, devolução, cancelamento e verificação de atrasos |
| `ConsultaFrotaSB` | `@Stateless` | Consultas consolidadas em DTO (Desktop, REST e GraphQL) |
| `StatusFrotaSB` | `@Singleton @Startup` | Totais da frota em cache (atualizado a cada mudança de status) |
| `InteresseSB` | `@Stateless` | Cadastro e consulta de interesses por disponibilidade |
| `NotificacaoProdutorSB` | `@Stateless` | Publicação assíncrona de eventos (`VEICULO_DISPONIVEL`, `LOCACAO_EM_ATRASO`) na fila JMS |
| `VerificadorAtrasosSB` | `@Singleton @Startup` | Agendador (`@Schedule`) que verifica locações em atraso a cada 5 minutos |
| `NotificacaoConsumidorMDB` | `@MessageDriven` | Consome a fila JMS, grava histórico e aciona o envio de e-mail |
| `EmailNotificacaoSB` | `@Stateless` | Envio de e-mail via Jakarta Mail (usado exclusivamente pelo MDB) |
| `NotificacaoHistoricoSB` | `@Stateless` | Consulta ao histórico de notificações |
| `JmsConfig` | `@Singleton` | Declaração da fila JMS `java:/jms/queue/NotificacoesAutoRent` |
| `AdminPadraoSB` | `@Singleton @Startup` | Cria o administrador padrão na primeira inicialização |

<br>

## 📦 Pré-requisitos

- JDK 17+ (JDK 25 para compilar o Desktop conforme a configuração atual do projeto)
- WildFly 27 (ou outro servidor compatível com Jakarta EE 10)
- PostgreSQL 12+
- Eclipse IDE for Enterprise Java (com WTP/JBoss Tools) ou outra forma de montar o EAR

<br>

## ▶️ Como rodar localmente

### 1. Banco de dados (PostgreSQL)

O `persistence.xml` usa conexão JDBC direta (`RESOURCE_LOCAL`) com estes valores fixos:

| Propriedade | Valor |
|---|---|
| URL | `jdbc:postgresql://localhost:5432/auto-rent` |
| Usuário | `postgres` |
| Senha | `postgre` |

Crie apenas o banco vazio:

```sql
-- psql -U postgres
CREATE DATABASE "auto-rent";
```

> 💡 **Não há scripts de criação de tabelas.** O Hibernate está com `hibernate.hbm2ddl.auto=update`, então todas as tabelas e sequences (`usuario`, `agencia`, `veiculo`, `acessorio`, `locacao`, `veiculo_acessorio`, `interesse_disponibilidade` e `notificacao_historico`) são criadas/atualizadas automaticamente no deploy.
>
> Se a sua senha do `postgres` for outra, altere `AutoRent/ejbModule/META-INF/persistence.xml`.

### 2. Driver JDBC do PostgreSQL

Como o `EntityManagerFactory` é criado manualmente (`Persistence.createEntityManagerFactory("auto-rent")`), o driver `org.postgresql.Driver` precisa estar visível para a aplicação. Use **uma** das opções:

- Colocar o `postgresql-<versão>.jar` na pasta `lib` do EAR (*Deployment Assembly*), **ou**
- Instalar o driver como módulo no WildFly.

### 3. Montar o EAR

O JNDI usado pelo client Desktop espera estes nomes, então **respeite-os**:

| Item | Nome |
|---|---|
| Enterprise Application Project (EAR) | `AutoRent-EAR` |
| Módulo EJB | `AutoRent` |
| Módulo Web | `AutoRentWeb` (context-root `AutoRentWeb`) |

No Eclipse:

1. *File → New → Enterprise Application Project* com o nome `AutoRent-EAR` e o runtime **WildFly 27**.
2. Em **Java EE Module Dependencies / Deployment Assembly** do EAR, adicione os módulos `AutoRent` (EJB) e `AutoRentWeb` (WAR). O `AutoRentClient.jar` deve ficar no EAR (o `MANIFEST.MF` do EJB já referencia `Class-Path: AutoRentClient.jar`).
3. Adicione o driver do PostgreSQL ao EAR, se escolheu essa opção no passo anterior.

### 4. Deploy do EAR no WildFly (`standalone-full.xml`)

> ⚠️ **Obrigatório para JMS:** inicie o WildFly com **`standalone-full.xml`** (o `standalone.xml` padrão não inclui o subsistema ActiveMQ Artemis). No Eclipse: *Servers → duplo clique no WildFly → Configuration file → `standalone-full.xml`*.

**Pelo Eclipse:** adicione o `AutoRent-EAR` ao servidor WildFly (*Add and Remove...*) e inicie o servidor.

**Manualmente:**

```bash
# 1) Exporte: botão direito no AutoRent-EAR → Export → EAR file → AutoRent-EAR.ear
# 2) Copie para a pasta de deployments
cp AutoRent-EAR.ear $WILDFLY_HOME/standalone/deployments/

# 3) Inicie o servidor com o perfil full (porta HTTP padrão 8080)
$WILDFLY_HOME/bin/standalone.sh -c standalone-full.xml   # Windows: standalone.bat -c standalone-full.xml
```

Acompanhe o log (`standalone/log/server.log`): o deploy está concluído quando aparecer o EAR como *deployed* e o `AdminPadraoSB` tiver criado o administrador (ver credenciais abaixo).

### 5. Acessar a aplicação web

```
http://localhost:8080/AutoRentWeb/
```

| Página | Quem acessa |
|---|---|
| `/index.xhtml`, `/login.xhtml`, `/cadastro.xhtml` | Público |
| `/home.xhtml`, `/veiculos.xhtml`, `/veiculo.xhtml` | Usuário logado |
| `/dashboard.xhtml`, `/reserva.xhtml`, `/minhasReservas.xhtml` | Cliente |
| `/admin/dashboard.xhtml` | Somente funcionário/administrador |

O acesso é controlado pelo `AcessoFilter` (redireciona para o login se não houver sessão e para `/home.xhtml` se um cliente tentar abrir `/admin/*`).

<br>

## 🔐 Credenciais padrão

O administrador é criado automaticamente na inicialização (`AdminPadraoSB`) caso ainda não exista:

| Campo | Valor |
|---|---|
| **Login (CPF)** | `00000000000` |
| **Senha** | `admin` |
| **E-mail** | `admin@autorent.com` |
| **Perfil** | `FUNCIONARIO` |

> ⚠️ O login do sistema é feito por **CPF** (pontuação é ignorada), não por nome de usuário.
> ⚠️ Troque a senha padrão fora do ambiente de testes.

**Cliente de teste:** não há cliente pré-cadastrado. Crie um em `http://localhost:8080/AutoRentWeb/cadastro.xhtml` (CPF com 11 dígitos, e-mail válido e senha com no mínimo 6 caracteres) ou pelo menu *Clientes* do Desktop.

**Dados iniciais:** além do administrador, o banco começa vazio. Antes de testar reservas, cadastre ao menos **uma agência** e **um veículo** pelo client Desktop (menus *Agências* e *Frota*).

<br>

## 🖥️ Como rodar o client Java SE (Desktop)

O Desktop é usado **apenas por funcionários** (clientes recebem "Acesso restrito a funcionários da locadora"). Ele se conecta ao servidor em `localhost:8080` via `remote+http` e localiza os EJBs com nomes do tipo:

```
ejb:AutoRent-EAR/AutoRent//VeiculoSB!br.autorent.sessionbeans.IVeiculo
ejb:AutoRent-EAR/AutoRent//UsuarioSB!br.autorent.sessionbeans.IUsuario?stateful
```

Host, porta, nome do EAR e do módulo estão em `AutoRentDesktop/src/br/autorent/desktop/ConexaoEJB.java`.

**Pré-requisito:** o EAR precisa estar implantado e o WildFly em execução.

**Pelo Eclipse:** importe `AutoRentDesktop`, confirme que `jar/AutoRentClient.jar` e `jar/jboss-client.jar` estão no *Build Path* e execute *Run As → Java Application* na classe `br.autorent.desktop.AutoRentDesktop`.

**Pela linha de comando:**

```bash
cd AutoRentDesktop
mkdir -p out
javac -encoding UTF-8 -cp "jar/*" -d out $(find src -name "*.java")

# Linux/macOS
java -cp "out:jar/*" br.autorent.desktop.AutoRentDesktop
# Windows (use ; no classpath)
# java -cp "out;jar/*" br.autorent.desktop.AutoRentDesktop
```

Na tela de login informe `00000000000` / `admin`. Módulos disponíveis: **Clientes**, **Agências**, **Frota** (consulta, situação e cadastro de veículos) e **Locações** (consulta, nova locação, retirada e devolução).

> Se o `AutoRentClient.jar` for alterado, gere-o novamente (exportação do projeto `AutoRentClient`) e copie para `AutoRentDesktop/jar/` e `AutoRentWeb/jar/` (e reinstale no Maven local para o `AutoRentGraphQL`).

<br>

## 🔌 API REST (`AutoRentWeb`)

Exposta em `http://localhost:8080/AutoRentWeb/api` com separação em camadas (**Resource → Service REST → EJBs**, sem acesso a JPA no módulo Web) e tratamento padronizado de erros HTTP (`201`, `400`, `404`, `409`).

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/veiculos` | Cadastra veículo (`application/x-www-form-urlencoded` via `veiculo-form.html` ou `application/json`) |
| `GET` | `/veiculos` | Lista veículos (filtros opcionais: `agenciaId`, `categoria`, `status` — aceita `ALUGADO` como sinônimo de `LOCADO`) |
| `GET` | `/veiculos/{id}` | Busca veículo por ID |
| `PUT` | `/veiculos/{id}` | Atualiza dados cadastrais do veículo |
| `POST` | `/veiculos/importacao` | Importa veículos em lote via **XML** (`<frota><veiculo>...`) ou **JSON** (`{"veiculos":[...]}`), sem duplicar placas |
| `GET` | `/agencias` | Lista agências |
| `GET` | `/agencias/{id}` | Busca agência por ID |
| `GET` | `/agencias/{id}/veiculos` | Lista veículos da agência (filtros opcionais: `categoria`, `status`; alias `/agencias/{id}/veiuculos`) |
| `POST` | `/locacoes` | Registra nova locação (usa `OperacaoLocacaoSB` via lookup JNDI local) |
| `GET` | `/locacoes/{id}` | Busca locação por ID |
| `GET` | `/clientes/{id}/locacoes` | Lista locações de um cliente |
| `PATCH` | `/locacoes/{id}/retirada` | Registra retirada efetiva e marca veículo como `LOCADO` |
| `PATCH` | `/locacoes/{id}/devolucao` | Registra devolução, libera veículo e atualiza agência (corpo JSON opcional `{"agenciaDevolucaoId": ...}`) |
| `POST` | `/locacoes/verificar-atrasos` | Dispara sob demanda a verificação de locações em atraso |
| `POST` | `/interesses` | Cadastra interesse por disponibilidade em agência/categoria sem veículos disponíveis |
| `GET` | `/interesses` | Lista interesses cadastrados (filtros opcionais: `agenciaId`, `categoria`) |
| `GET` | `/notificacoes` | Consulta o histórico de notificações processadas pelo consumidor JMS (filtro opcional: `tipoEvento`) |

<br>

## 🧬 API GraphQL (`AutoRentGraphQL`)

Aplicação **Spring Boot** independente (não entra no EAR), rodando na porta **`9090`** e consumindo os EJBs do WildFly via JNDI remoto (`ConexaoEJB`), sem JPA/Hibernate.

**Como rodar:**
1. Com o `AutoRentClient.jar` atualizado, instale os jars no repositório Maven local (uma vez):
   ```bash
   mvn install:install-file -Dfile=AutoRentWeb/jar/AutoRentClient.jar -DgroupId=br.autorent -DartifactId=autorent-client -Dversion=1.0 -Dpackaging=jar
   mvn install:install-file -Dfile=AutoRentWeb/jar/jboss-client.jar -DgroupId=org.wildfly -DartifactId=jboss-client -Dversion=41.0.1 -Dpackaging=jar
   ```
2. Com o WildFly no ar, inicie `AutoRentGraphQLApplication` (ou `mvn spring-boot:run`) e abra `http://localhost:9090/graphiql`.

**Operações disponíveis:**
- **Queries:** `veiculoByPlaca(placa)`, `veiculosDisponiveis(filtro: { agenciaId, categoria })`, `locacoesAtivasCliente(clienteId)`, `dashboardFrota` (lido do cache do `StatusFrotaSB`, sem consultas redundantes).
- **Mutations:** `cadastrarVeiculo(veiculo)`, `alterarStatusVeiculo(veiculoId, status)`.

<br>

## 📨 Mensageria Assíncrona (JMS) e Bônus de E-mail

Usa **Jakarta Messaging** com a fila `java:/jms/queue/NotificacoesAutoRent` (`NotificacoesAutoRentQueue`) no Artemis embutido do WildFly:

- **Disponibilidade (`VEICULO_DISPONIVEL`):** publicado de forma assíncrona quando um veículo passa para `DISPONIVEL` (devolução, `MANUTENCAO → DISPONIVEL` ou cadastro/importação) **somente se** não havia nenhum outro disponível da mesma categoria na agência e existe pelo menos um interessado ativo.
- **Atraso na devolução (`LOCACAO_EM_ATRASO`):** publicado pelo `LocacaoSB.verificarAtrasos()` (agendado a cada 5 min no `VerificadorAtrasosSB` ou via `POST /api/locacoes/verificar-atrasos`) para locações `ATIVA` vencidas, marcando `atrasoNotificado = true` para evitar duplicidade.
- **Consumidor (`NotificacaoConsumidorMDB`):** consome a fila de forma desacoplada (sem alterar veículos ou locações), registra na tabela `notificacao_historico`, exibe no console e dispara e-mail via `EmailNotificacaoSB` (Jakarta Mail `java:jboss/mail/Default`, com fallback simulado em log quando não há SMTP ativo).

<br>

## 📊 Regras de negócio

1. **Perfis:** `CLIENTE` e `FUNCIONARIO`. O administrador padrão é funcionário.
2. **Cadastro de cliente:** nome até 120 caracteres, CPF com 11 dígitos, e-mail válido, senha mínima de 6 caracteres; CPF e e-mail são únicos.
3. **Status da locação:** `RESERVADA` → `ATIVA` → `FINALIZADA`, ou `RESERVADA` → `CANCELADA`. Cada operação exige o status anterior correto.
4. **Status do veículo:** `DISPONIVEL`, `LOCADO`, `MANUTENCAO`. A retirada marca o veículo como `LOCADO`; a devolução o marca como `DISPONIVEL`.
5. **Devolução em outra agência:** ao devolver, o veículo passa a pertencer à agência de devolução.
6. **Período:** a devolução deve ser posterior à retirada e a retirada não pode estar no passado.
7. **Conflito de reservas:** não é permitido reservar um veículo que já tenha locação `RESERVADA` ou `ATIVA` sobreposta ao período.
8. **Valor total:** número de diárias × valor da diária do veículo.
9. **Atraso:** locação `ATIVA` com data prevista de devolução anterior a hoje é exibida como atrasada.
10. **Senhas:** armazenadas com PBKDF2 + sal. Senhas legadas em texto puro são convertidas para hash no primeiro login válido.
11. **Transição de status de veículo:** `alterarStatus` permite apenas `DISPONIVEL ↔ MANUTENCAO`; alterações envolvendo `LOCADO` ocorrem somente via retirada/devolução de locação.
12. **Importação XML/JSON:** veículos novos nascem `DISPONIVEL` na agência informada; placas já existentes são ignoradas sem duplicar e erros individuais não interrompem o lote.
13. **Desacoplamento de mensageria:** falhas na publicação ou no consumidor JMS nunca interrompem as operações principais de locação/devolução/status.

<br>

## 🔎 Consultas JPQL implementadas

Todas usam `EntityManager.createQuery(...)` com parâmetros nomeados. As colunas "Como testar" indicam a tela que dispara a consulta; para as demais, use o teste Java SE descrito na seção seguinte.

### Acessórios (`AcessorioSB`)

| # | Método | JPQL | Como testar |
|---|---|---|---|
| 1 | `buscarPorDescricao(descricao)` | `select a from Acessorio a where lower(a.descricao) like lower(:descricao) order by a.descricao` | Java SE |
| 2 | `buscarPorVeiculo(veiculoId)` | `select a from Acessorio a join a.veiculos v where v.id = :id order by a.descricao` | Web: detalhes do veículo (`/veiculos.xhtml` → *Ver detalhes*) |

### Agências (`AgenciaSB`)

| # | Método | JPQL | Como testar |
|---|---|---|---|
| 3 | `buscarPorCidade(cidade)` | `select a from Agencia a where lower(a.cidade) = lower(:cidade) order by a.nome` | Java SE |
| 4 | `buscarPorNome(nome)` | `select a from Agencia a where lower(a.nome) like lower(:nome) order by a.nome` | Java SE |
| 5 | `buscarVeiculosDisponiveis(categoria)` | `select distinct a from Agencia a join a.veiculos v where v.status = :status and v.categoria = :categoria order by a.nome` | Java SE |
| 6 | `pesquisarAgencias(texto)` (sem filtro) | `select a from Agencia a order by a.nome` | Desktop: *Agências* (campo de busca vazio) |
| 7 | `pesquisarAgencias(texto)` (com filtro) | `select a from Agencia a where lower(a.nome) like :termo or lower(a.cidade) like :termo order by a.nome` | Desktop: *Agências* (digitar nome ou cidade) |
| 8 | `existe(nome, cidade)` (privado) | `select count(a) from Agencia a where lower(a.nome) = lower(:nome) and lower(a.cidade) = lower(:cidade)` | Desktop: cadastrar agência repetida |

### Clientes (`ClienteSB`)

| # | Método | JPQL | Como testar |
|---|---|---|---|
| 9 | `buscarPorCpf(cpf)` | `select u from Usuario u where u.cpf = :cpf and u.tipo = :tipo` | Web: `/cadastro.xhtml` com CPF já cadastrado |
| 10 | `buscarPorEmail(email)` | `select u from Usuario u where lower(u.email) = lower(:email) and u.tipo = :tipo` | Web: `/cadastro.xhtml` com e-mail já cadastrado |
| 11 | `buscarPorNome(nome)` | `select u from Usuario u where lower(u.nome) like lower(:nome) and u.tipo = :tipo order by u.nome` | Java SE |
| 12 | `buscarTodos()` | `select u from Usuario u where u.tipo = :tipo order by u.nome` | Java SE |
| 13 | `pesquisarClientes(texto)` | `select u from Usuario u where u.tipo = :tipo and (lower(u.nome) like :termo or lower(u.email) like :termo [or u.cpf like :cpf]) order by u.nome` *(trecho do CPF só entra se o texto tiver dígitos)* | Desktop: *Clientes* e *Nova locação* (busca de cliente) |
| 14 | `existe(campo, valor)` (privado) | `select count(u) from Usuario u where u.cpf = :valor` ou `... where lower(u.email) = :valor` | Desktop/Web: cadastrar CPF ou e-mail duplicado |

### Frota e locações para o Desktop (`ConsultaFrotaSB`)

| # | Método | JPQL | Como testar |
|---|---|---|---|
| 15 | `listarAgencias()` | `select a from Agencia a order by a.nome` | Desktop: *Frota* (filtro de agência) |
| 16 | `consultarFrota(agenciaId, status)` | `select v from Veiculo v join fetch v.agencia a where 1 = 1 [and a.id = :agenciaId] [and v.status = :status] order by a.nome, v.marca, v.modelo` | Desktop: *Frota* e *Nova locação* |
| 17 | `consultarFrota(...)` (devoluções previstas) | `select l.veiculo.id, l.dataPrevDevolucao from Locacao l where l.status = :status` *(status `ATIVA`)* | Desktop: *Frota* (coluna de devolução prevista) |
| 18 | `consultarLocacoes(status, agenciaId)` | `select l from Locacao l join fetch l.cliente join fetch l.veiculo join fetch l.agenciaRetirada ar join fetch l.agenciaDevolucao ad where 1 = 1 [and l.status = :status] [and (ar.id = :agenciaId or ad.id = :agenciaId)] order by l.dataPrevDevolucao, l.id` | Desktop: *Locações*, *Retirada* e *Devolução* |

### Locações (`LocacaoSB`)

| # | Método | JPQL | Como testar |
|---|---|---|---|
| 19 | `buscarPorCliente(clienteId)` | `select l from Locacao l where l.cliente.id = :id order by l.dataRetirada desc` | Java SE |
| 20 | `buscarPorClienteCompleto(clienteId)` | `select l from Locacao l join fetch l.veiculo join fetch l.agenciaRetirada join fetch l.agenciaDevolucao where l.cliente.id = :clienteId order by l.dataRetirada desc` | Web (cliente): `/dashboard.xhtml` e `/minhasReservas.xhtml` |
| 21 | `buscarPorVeiculo(veiculoId)` | `select l from Locacao l where l.veiculo.id = :id order by l.dataRetirada desc` | Java SE |
| 22 | `buscarPorAgencia(agenciaId)` | `select l from Locacao l where l.agenciaRetirada.id = :id or l.agenciaDevolucao.id = :id order by l.dataRetirada desc` | Java SE |
| 23 | `buscarPorStatus(status)` | `select l from Locacao l where l.status = :status order by l.dataRetirada desc` | Java SE |
| 24 | `buscarAtivasPorCliente(clienteId)` | `select l from Locacao l join fetch l.cliente c join fetch l.veiculo join fetch l.agenciaRetirada join fetch l.agenciaDevolucao where c.id = :clienteId and l.status = :status order by l.dataRetirada desc` | Java SE |
| 25 | `buscarPorCategoriaEStatus(categoria, status)` | `select l from Locacao l join fetch l.veiculo v join fetch l.cliente join fetch l.agenciaRetirada join fetch l.agenciaDevolucao where v.categoria = :categoria and l.status = :status order by l.dataRetirada desc` | Web (admin): `/admin/dashboard.xhtml` (reservas e locações ativas) |
| 26 | Carregamento de uma locação por id (retirada/devolução com DTO) | `select l from Locacao l join fetch l.cliente join fetch l.veiculo join fetch l.agenciaRetirada join fetch l.agenciaDevolucao where l.id = :id` | Desktop: registrar retirada ou devolução |

### Veículos (`VeiculoSB`)

| # | Método | JPQL | Como testar |
|---|---|---|---|
| 27 | `buscarPorAgencia(agenciaId)` | `select v from Veiculo v where v.agencia.id = :valor order by v.modelo` | Java SE |
| 28 | `buscarPorStatus(status)` | `select v from Veiculo v where v.status = :valor order by v.modelo` | Java SE |
| 29 | `buscarPorCategoria(categoria)` | `select v from Veiculo v where v.categoria = :valor order by v.modelo` | Java SE |
| 30 | `buscarPorPlaca(placa)` | `select v from Veiculo v where upper(v.placa) = upper(:placa)` | Java SE |
| 31 | `buscarDisponiveis(agenciaId, categoria)` | `select v from Veiculo v where v.status = :status [and v.agencia.id = :agenciaId] [and v.categoria = :categoria] order by v.modelo` | Java SE |
| 32 | `buscarDisponiveisPorAgencia(agenciaId)` | `select v from Veiculo v join fetch v.agencia a where a.id = :agenciaId and v.status = :status order by v.modelo` | Web: `/veiculos.xhtml` e `/reserva.xhtml` (veículos da agência) |
| 33 | `buscarAlugados()` | `select v from Veiculo v join fetch v.agencia where v.status = :status order by v.modelo` | Web: `/admin/dashboard.xhtml` (veículos alugados) |

### Dashboard (`StatusFrotaSB`)

| # | Método | JPQL | Como testar |
|---|---|---|---|
| 34 | `atualizarCache()` (total) | `select count(v) from Veiculo v` | Web (admin): `/admin/dashboard.xhtml` |
| 35 | `atualizarCache()` (por status) | `select count(v) from Veiculo v where v.status = :status` *(DISPONIVEL, LOCADO, MANUTENCAO)* | Web (admin): `/admin/dashboard.xhtml` |
| 36 | `atualizarCache()` (reservas) | `select count(l) from Locacao l where l.status = :status` *(RESERVADA)* | Web (admin): `/admin/dashboard.xhtml` |
| 37 | `atualizarCache()` (disponíveis por agência) | `select a.id, count(v) from Agencia a left join a.veiculos v on v.status = :status group by a.id` | Web (admin): tabela de agências do dashboard |

### Operação de locação, autenticação e infraestrutura

| # | Onde | JPQL | Como testar |
|---|---|---|---|
| 38 | `OperacaoLocacaoSB.confirmarLocacao()` | `select count(l) from Locacao l where l.veiculo.id = :veiculoId and l.status in :status and l.dataRetirada < :devolucao and l.dataPrevDevolucao > :retirada` | Web: `/reserva.xhtml` — reserve o mesmo veículo em períodos sobrepostos; a 2ª tentativa deve ser recusada |
| 39 | `UsuarioSB.login` / `OperacaoLocacaoSB.login` | `select u from Usuario u where u.cpf = :cpf` | Web ou Desktop: tela de login |
| 40 | `AdminPadraoSB` (startup) | `select u from Usuario u where u.cpf = :cpf or u.email = :email` | Subir o servidor e conferir o `server.log` e a tabela `usuario` |
| 41 | `CrudBean.buscarTodos()` (genérica) | `select e from <Entidade> e` | Java SE (`buscarTodos()` dos beans que estendem `CrudBean`) |

<br>

## ⚠️ Observações

- O módulo EJB usa `RESOURCE_LOCAL` com credenciais JDBC no `persistence.xml` (não há *datasource* configurado no servidor).
- A pasta `jar/` do `AutoRentWeb` e do `AutoRentDesktop` contém o `AutoRentClient.jar` e o `jboss-client.jar` (cliente EJB do WildFly, ~20 MB).
- Se o servidor rodar em outro host ou porta, altere as constantes `HOST` e `PORTA` em `ConexaoEJB.java`.