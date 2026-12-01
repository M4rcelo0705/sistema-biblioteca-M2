# 📚 Sistema de Biblioteca

Projeto da faculdade: um sistema pra gerenciar uma biblioteca (usuários, livros, categorias, carteirinhas e empréstimos). Começou como um CRUD em Java com Swing e foi crescendo: hoje tem banco **PostgreSQL**, vários **padrões de projeto**, uma **API REST** e **testes automatizados**.

> Feito com muito café e algumas madrugadas no NetBeans ☕

---

## 📑 Sumário

- [O que o sistema faz](#-o-que-o-sistema-faz)
- [Tecnologias](#-tecnologias)
- [Como a gente organizou o projeto](#-como-a-gente-organizou-o-projeto)
- [Diagramas UML](#-diagramas-uml)
- [Padrões de projeto](#-padrões-de-projeto)
- [SOLID e Calistenia de Objetos](#-solid-e-calistenia-de-objetos)
- [Banco de dados](#-banco-de-dados)
- [Como rodar](#-como-rodar)
- [API REST](#-api-rest)
- [Testes](#-testes)
- [Segurança](#-segurança)
- [Limitações conhecidas](#-limitações-conhecidas)
- [Autores](#-autores)

---

## 🎯 O que o sistema faz

- Cadastro de **usuários**, **categorias**, **livros** e **carteiras da biblioteca**
- **Realizar empréstimo**, com as regras de negócio validadas antes de gravar
- **Devolver livro**, atualizando estoque e carteira na mesma transação
- **Consultar empréstimos**, já atualizando os bloqueios por atraso
- Duas formas de usar: a **interface desktop (Swing)** ou a **API REST**

### Regras de negócio principais

- O usuário e a carteira precisam estar ativos
- A carteira não pode ter passado do limite de empréstimos
- O livro precisa ter exemplar disponível
- O prazo máximo de um empréstimo é de **30 dias**
- Empréstimos recusados ficam registrados (auditoria)
- Devolução duas vezes do mesmo empréstimo não rola

---

## 🛠 Tecnologias

| O quê | Versão / detalhe |
|---|---|
| Java | 21 |
| Interface | Swing |
| Banco | PostgreSQL (acesso via JDBC) |
| IDE / build | NetBeans + Ant |
| API REST | `com.sun.net.httpserver` do próprio JDK (sem framework) |
| Testes | JUnit 4.13 |

---

## 🗂 Como a gente organizou o projeto

A estrutura segue **MVC + DAO**, com os padrões de projeto separados em pacotes próprios.

```
SistemaBiblioteca/
├── schema_postgres.sql          # script de criação do banco
├── PADROES_IMPLEMENTADOS.md     # anotações sobre os padrões
├── src/sistemabiblioteca/
│   ├── model/        # Usuario, Livro, Categoria, CarteiraBiblioteca, Emprestimo
│   ├── view/         # telas Swing
│   ├── control/      # controllers (regras de aplicação)
│   ├── repository/   # interfaces dos repositórios
│   ├── dao/          # implementações com SQL + ExecutorTransacao
│   ├── factory/      # ConexaoFactory e PoliticaEmprestimoFactory
│   ├── strategy/     # PoliticaEmprestimo, PoliticaEmprestimoPadrao, ContextoEmprestimo
│   ├── decorator/    # decorators de prazo máximo e auditoria
│   ├── builder/      # EmprestimoBuilder
│   ├── excecao/      # exceções do domínio
│   ├── rest/         # servidor HTTP, roteador, JSON e recursos
│   ├── util/         # Conexao, Validacao, PasswordHasher
│   └── app/          # Main (Swing), MainApi (REST) e classes de teste manual
└── test/             # testes JUnit (com repositórios em memória)
```

---

## 📐 Diagramas UML

### Diagrama de classes

Mostra as entidades do domínio, o controller, o DAO e como os padrões (Strategy, Decorator, Builder e Factory) se conectam.

![Diagrama de Classes](docs/diagramas/Diagrama_Classes_Biblioteca_Atualizado.png)

### SD01 – Realizar Empréstimo

O fluxo mais completo do sistema. O controller monta o empréstimo com o **Builder**, o DAO busca os dados da carteira e do livro e monta o contexto, e a validação passa pela cadeia de **Decorators**:

`Auditoria → PrazoMáximo → PolíticaPadrão`

Se tudo der certo, o DAO faz o `INSERT` do empréstimo e atualiza o estoque do livro e a quantidade de empréstimos da carteira. Se alguma regra falhar, a auditoria registra a recusa e o erro de negócio volta pra tela.

![SD01 - Realizar Empréstimo](docs/diagramas/SD01_Realizar_Emprestimo_Atual_Decorator.png)

### SD02 – Devolver Livro

Aqui entra o `ExecutorTransacao`: o DAO pede pra ele executar a operação dentro de uma transação. Ele trava o empréstimo com `SELECT ... FOR UPDATE`, atualiza o empréstimo, o livro e a carteira, recalcula os bloqueios e dá o commit. Também tem os casos de erro (empréstimo não encontrado e empréstimo já devolvido).

![SD02 - Devolver Livro](docs/diagramas/SD02_Devolver_Livro_Atual.png)

### SD03 – Consultar Empréstimos

Antes de listar, o sistema atualiza os bloqueios por atraso (empréstimos e usuários) e só depois faz o `SELECT` juntando empréstimo, usuário e livro.

![SD03 - Consultar Empréstimos](docs/diagramas/SD03_Consultar_Emprestimos_Atual.png)

> 📄 Os mesmos diagramas também estão reunidos em PDF: [`docs/diagramas/Diagramas_UML_Biblioteca_Atualizados.pdf`](docs/diagramas/Diagramas_UML_Biblioteca_Atualizados.pdf)

---

## 🧩 Padrões de projeto

### 🏭 Factory

- **Onde:** `ConexaoFactory`, `PostgreSQLConexaoFactory`, `Conexao` e `PoliticaEmprestimoFactory`
- **Pra quê:** isolar a criação das conexões com o banco. Só a `PostgreSQLConexaoFactory` conhece o `DriverManager`. Se um dia trocar de banco, é só criar outra fábrica.
- **Bônus:** a `PoliticaEmprestimoFactory` monta a cadeia de validação de empréstimo já pronta.

```
DAO → Conexao → ConexaoFactory → PostgreSQLConexaoFactory → PostgreSQL
```

### ♟ Strategy

- **Onde:** `PoliticaEmprestimo`, `PoliticaEmprestimoPadrao` e `ContextoEmprestimo`
- **Pra quê:** encapsular as regras que dizem se um empréstimo pode ou não acontecer (status do usuário, status da carteira, limite e estoque). O `EmprestimoDAO` recebe a política pelo construtor, então dá pra trocar sem mexer no código que grava no banco.
- O `ContextoEmprestimo` é um `record` com os dados que a política precisa pra decidir.

### 🔨 Builder

- **Onde:** `EmprestimoBuilder`
- **Pra quê:** montar o `Emprestimo` passo a passo, validando os campos obrigatórios, sem aquela fila gigante de setters no controller.

```java
Emprestimo emprestimo = new EmprestimoBuilder()
        .comUsuarioId(usuarioId)
        .comLivroId(livroId)
        .comDataEmprestimo(LocalDate.now())
        .comDataPrevistaDevolucao(dataPrevistaDevolucao)
        .comStatus("ATIVO")
        .comObservacao(observacao)
        .construir();
```

### 🎁 Decorator

- **Onde:** `PoliticaEmprestimoDecorator` (abstrata), `PoliticaEmprestimoPrazoMaximoDecorator` e `PoliticaEmprestimoAuditoriaDecorator`
- **Pra quê:** acrescentar regras novas **sem alterar** a `PoliticaEmprestimoPadrao`. A cadeia montada pela factory é:

```
Auditoria( PrazoMaximo( Padrao ) )
```

- **PrazoMáximo:** recusa se a data prevista passar de 30 dias.
- **Auditoria:** registra os empréstimos recusados e repassa a exceção, sem mudar a decisão.

---

## 🧱 SOLID e Calistenia de Objetos

**SOLID**

- **S** – `EmprestimoDAO` só cuida do SQL. A transação ficou no `ExecutorTransacao`, a montagem da política na `PoliticaEmprestimoFactory` e as validações repetidas na classe `Validacao`.
- **O** – regra nova de empréstimo = decorator ou estratégia nova, sem mexer nas que já existem.
- **L** – qualquer `PoliticaEmprestimo` (padrão ou decorator) pode ser usada no lugar de outra.
- **I** – cada repositório expõe só as operações da sua entidade.
- **D** – os controllers dependem de interfaces (`repository/*Repository`) recebidas pelo construtor. Os DAOs implementam essas interfaces e os testes usam versões em memória.

**Calistenia de Objetos** (onde conseguimos aplicar)

- Métodos curtos: o `EmprestimoDAO.realizar` caiu de ~200 linhas para ~25
- Sem `else` fora das telas
- Um nível de indentação nos métodos novos
- `record` para dados imutáveis
- Coleções encapsuladas

---

## 🗄 Banco de dados

O script `schema_postgres.sql` cria tudo. Ele foi convertido de um dump do MySQL (o projeto começou com MySQL e depois migramos pro PostgreSQL).

**Tabelas:** `usuario`, `categoria`, `livro`, `carteira_biblioteca`, `emprestimo` e a view `vw_emprestimos_atrasados`.

Algumas coisas que o próprio banco garante com `CHECK` e chaves:

- CPF, e-mail, ISBN e códigos únicos
- `quantidade_disponivel` nunca passa de `quantidade_total`
- `quantidade_emprestimos` nunca passa de `limite_emprestimos`
- Cada usuário tem no máximo uma carteira
- Status só aceita os valores definidos (ex.: `ATIVO`, `INATIVO`, `BLOQUEADO`)

> ⚠️ No PostgreSQL, os campos `UNIQUE` diferenciam maiúscula de minúscula (no MySQL não diferenciavam).

---

## ▶️ Como rodar

### Pré-requisitos

- JDK 21
- PostgreSQL
- NetBeans (o projeto é Ant)
- Driver JDBC do PostgreSQL adicionado nas bibliotecas do projeto

### Passo a passo

**1. Criar o banco**

No pgAdmin, crie o banco `biblioteca_db`, abra a Query Tool nele, carregue o `schema_postgres.sql` e execute (F5).

**2. Configurar a conexão**

Edite `src/sistemabiblioteca/util/Conexao.java` com a URL, o usuário e a senha do **seu** PostgreSQL:

```java
private static final String URL = "jdbc:postgresql://localhost:5432/biblioteca_db";
private static final String USUARIO = "postgres";
private static final String SENHA = "sua_senha_aqui";
```

**3. Adicionar o driver**

No NetBeans: botão direito no projeto → *Properties* → *Libraries* → *Add JAR/Folder* e selecione o `postgresql-xx.jar`.

> 💡 O `project.properties` ainda tem uma referência antiga ao conector do MySQL, de quando o projeto usava MySQL. Dá pra remover essa referência e deixar só o driver do PostgreSQL.

**4. Executar**

| Quero usar... | Rodar a classe |
|---|---|
| Interface desktop | `app/Main.java` |
| API REST | `app/MainApi.java` |

As classes `Teste*.java` na pasta `app/` são testes manuais que usamos durante o desenvolvimento.

---

## 🌐 API REST

Servidor HTTP leve do próprio JDK, sem Spring nem nada externo. Pra subir, rode `MainApi.java`.

**Variáveis de ambiente (opcionais):**

| Variável | O que faz | Padrão |
|---|---|---|
| `PORT` | porta HTTP | `8080` |
| `BIBLIOTECA_API_KEY` | chave exigida no cabeçalho `X-API-Key` | gerada aleatoriamente e mostrada no console |

Todas as rotas exigem o cabeçalho `X-API-Key`, **exceto** `/api/saude`.

### Rotas

Prefixo: `/api/{recurso}`

| Recurso | Rotas |
|---|---|
| `usuarios` | `GET /`, `GET /{id}`, `POST /`, `PUT /{id}`, `PATCH /{id}/status` |
| `categorias` | `GET /`, `GET /{id}`, `POST /`, `PUT /{id}`, `PATCH /{id}/status` |
| `livros` | `GET /?isbn=&disponiveis=`, `GET /{id}`, `POST /`, `PUT /{id}` |
| `carteiras` | `GET /?usuarioId=`, `GET /{id}`, `POST /`, `PUT /{id}`, `PATCH /{id}/status` |
| `emprestimos` | `GET /?usuarioId=`, `GET /{id}`, `POST /`, `POST /{id}/devolucao` |

### Exemplo rápido

```bash
# checar se a API está no ar (não precisa de chave)
curl http://localhost:8080/api/saude

# listar livros disponíveis
curl -H "X-API-Key: SUA_CHAVE" "http://localhost:8080/api/livros?disponiveis=true"

# devolver um empréstimo
curl -X POST -H "X-API-Key: SUA_CHAVE" http://localhost:8080/api/emprestimos/1/devolucao
```

### Códigos de resposta

| Código | Quando acontece |
|---|---|
| 200 / 201 | sucesso (o 201 vem com o cabeçalho `Location`) |
| 400 | entrada inválida |
| 401 | chave de API ausente ou errada |
| 404 | não encontrado |
| 405 | método não permitido (vem com `Allow`) |
| 409 | conflito (ex.: dado duplicado) |
| 413 | corpo da requisição grande demais |
| 415 | tipo de mídia não suportado |
| 422 | regra de negócio violada |
| 500 | erro interno (sem vazar detalhes) |

---

## ✅ Testes

Usamos **JUnit 4.13** e os testes rodam **sem precisar do banco**, porque os controllers são testados com repositórios em memória (pasta `test/.../fake`).

O que está coberto:

- Strategy, Decorators, Factory e Builder
- Models e utilitários (`Validacao`, `PasswordHasher`)
- Controllers
- Parte da API: roteador, JSON e tradutor de erros
- Teste de integração da API completa com servidor HTTP de verdade (`ApiRestIntegrationTest`)

**Pra rodar no NetBeans:**

1. Botão direito no projeto → *Properties* → *Libraries* → *Test Libraries* → *Add Library* → **JUnit 4.x** (e Hamcrest, se ele pedir)
2. *Run → Test Project* (`Alt+F6`)

---

## 🔐 Segurança

- Senhas com **PBKDF2-HMAC-SHA256 + salt** (`PasswordHasher`), e a senha nunca é devolvida pela API
- Chave de API comparada em **tempo constante**
- Todo SQL é **parametrizado** (nada de concatenar string)
- Limite de **1 MB** no corpo e profundidade máxima no JSON
- Cabeçalhos `X-Content-Type-Options: nosniff` e `Cache-Control: no-store`

---

## 🚧 Limitações conhecidas

Sendo sincero sobre o que ainda dá pra melhorar:

- Os **models ainda têm getters/setters**, porque os DAOs e as telas Swing dependem deles (a Calistenia de Objetos não ficou 100%).
- A **senha do banco está fixa** em `Conexao.java`. Seria melhor ler de variável de ambiente ou arquivo de configuração.
- A API REST usa uma chave única, sem usuários/perfis de acesso.

---

## 👥 Autores

| Nome | RA |
|---|---|
| Guilherme Matos Andrade da Silva | 11262401464 |
| Marcelo Augusto Ferreira Silva | 11262200985 |
