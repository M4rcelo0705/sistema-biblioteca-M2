# Padrões de projeto implementados

O sistema continua usando MVC e DAO e agora também possui Factory, Strategy,
Builder e Decorator.

## Factory

Arquivos:

- `factory/ConexaoFactory.java`
- `factory/PostgreSQLConexaoFactory.java`
- `util/Conexao.java`

A interface `ConexaoFactory` define a criação de conexões. A classe
`PostgreSQLConexaoFactory` é a implementação concreta e conhece o `DriverManager`.
A classe `Conexao` utiliza a fábrica e mantém o restante do projeto compatível.

Fluxo:

`DAO -> Conexao -> ConexaoFactory -> PostgreSQLConexaoFactory -> PostgreSQL`

## Strategy

Arquivos:

- `strategy/PoliticaEmprestimo.java`
- `strategy/PoliticaEmprestimoPadrao.java`
- `strategy/ContextoEmprestimo.java`
- `dao/EmprestimoDAO.java`

`PoliticaEmprestimo` define o contrato da estratégia. A implementação padrão
confere o status do usuário, o status da carteira, o limite de empréstimos e a
disponibilidade do livro. O `EmprestimoDAO` recebe a estratégia pelo construtor,
permitindo substituí-la sem alterar o processo de gravação no banco.

Fluxo:

`EmprestimoDAO -> PoliticaEmprestimo -> PoliticaEmprestimoPadrao`

## Builder

Arquivos:

- `builder/EmprestimoBuilder.java`
- `control/EmprestimoController.java`

O Builder monta o objeto `Emprestimo` passo a passo, valida os campos
obrigatórios e evita uma sequência extensa de setters no controller.

Exemplo:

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

## Decorator

Arquivos:

- `decorator/PoliticaEmprestimoDecorator.java`
- `decorator/PoliticaEmprestimoPrazoMaximoDecorator.java`
- `strategy/ContextoEmprestimo.java`
- `dao/EmprestimoDAO.java`

O Decorator envolve a estratégia padrão e acrescenta a regra de prazo máximo
sem modificar `PoliticaEmprestimoPadrao`. No projeto, o prazo foi configurado
em 30 dias.

Montagem utilizada pelo DAO:

```java
new PoliticaEmprestimoPrazoMaximoDecorator(
        new PoliticaEmprestimoPadrao(),
        30
);
```

Fluxo:

`EmprestimoDAO -> Decorator de prazo -> Strategy padrão`

## Resposta curta para a apresentação

> O Factory isola a criação das conexões com o PostgreSQL. O Strategy encapsula as
> regras que determinam se um empréstimo pode ser realizado. O Builder constrói
> o objeto de empréstimo passo a passo. O Decorator envolve a estratégia e
> acrescenta a validação do prazo máximo de 30 dias sem alterar a classe
> original. Esses padrões reduzem o acoplamento e facilitam a manutenção.


---

## Atualização: PostgreSQL, SOLID, REST e testes

### Banco de dados
O sistema usa PostgreSQL (`schema_postgres.sql`). A conexão é criada por
`PostgreSQLConexaoFactory` (Factory) via `Conexao`.

### Decorator (sem framework) — cadeia de políticas
`PoliticaEmprestimoFactory.criarPadrao()` monta:

`Auditoria( PrazoMaximo( Padrao ) )`

- `PoliticaEmprestimoPadrao` (Strategy): status do usuário e da carteira,
  limite e estoque.
- `PoliticaEmprestimoPrazoMaximoDecorator`: prazo máximo de 30 dias.
- `PoliticaEmprestimoAuditoriaDecorator`: registra os empréstimos
  recusados e repassa a exceção, sem alterar a decisão.

### SOLID
- **S**: `EmprestimoDAO` só faz SQL; a transação ficou em
  `ExecutorTransacao`; a montagem da política, em
  `PoliticaEmprestimoFactory`; validações repetidas, em `Validacao`.
- **O**: novas regras entram como novos decorators/estratégias, sem
  alterar as existentes.
- **L**: qualquer `PoliticaEmprestimo` (padrão ou decorator) é
  substituível.
- **I**: cada repositório expõe só as operações da sua entidade.
- **D**: controllers dependem de interfaces (`repository/*Repository`),
  recebidas por construtor. Os DAOs as implementam e os testes usam
  versões em memória.

### Calistenia de Objetos (onde foi aplicada)
Métodos curtos (o `EmprestimoDAO.realizar` caiu de ~200 para ~25 linhas),
sem `else` fora das telas, um nível de indentação nos métodos novos,
`record` para dados imutáveis (sem getters), coleções encapsuladas e
sem classes estáticas de regra de negócio.
Limitação conhecida: os models mantêm getters/setters porque os DAOs e
as telas Swing dependem deles.

### API REST (`rest/`, servidor HTTP do JDK, sem dependências)
Iniciar: `app/MainApi.java`. Variáveis: `PORT` (8080) e
`BIBLIOTECA_API_KEY` (se ausente, uma chave é gerada e exibida).
Todas as rotas exigem o cabeçalho `X-API-Key`, exceto `/api/saude`.

| Recurso | Rotas |
|---|---|
| usuarios | `GET /`, `GET /{id}`, `POST /`, `PUT /{id}`, `PATCH /{id}/status` |
| categorias | idem |
| livros | `GET /?isbn=&disponiveis=`, `GET /{id}`, `POST /`, `PUT /{id}` |
| carteiras | `GET /?usuarioId=`, `GET /{id}`, `POST /`, `PUT /{id}`, `PATCH /{id}/status` |
| emprestimos | `GET /?usuarioId=`, `GET /{id}`, `POST /`, `POST /{id}/devolucao` |

Códigos: 200, 201 (+`Location`), 400 entrada inválida, 401 sem chave,
404 não encontrado, 405 (+`Allow`), 409 conflito, 413 corpo grande,
415 mídia, 422 regra de negócio, 500 erro interno (sem vazar detalhes).

### Segurança
Senhas com PBKDF2-HMAC-SHA256 + salt (`PasswordHasher`); a senha nunca é
devolvida pela API; chave de API comparada em tempo constante; SQL sempre
parametrizado; limite de 1 MB e profundidade máxima no JSON; cabeçalhos
`X-Content-Type-Options` e `Cache-Control: no-store`.

### Testes (JUnit 4.13, pasta `test/`)
Rodam sem banco: strategy, decorators, factory, builder, modelos,
utilitários, controllers (com repositórios em memória) e a API completa
por HTTP real (`ApiRestIntegrationTest`).
No NetBeans: Propriedades do projeto > Libraries > Test Libraries >
Add Library > JUnit 4.x (e Hamcrest, se pedir); depois Run > Test Project (Alt+F6).
