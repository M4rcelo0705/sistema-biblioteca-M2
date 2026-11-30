# Sistema de Biblioteca

Esse projeto foi desenvolvido como um trabalho da faculdade para praticar orientação a objetos, banco de dados e padrões de projeto em Java. A ideia é organizar o cadastro dos livros e dos usuários, além de controlar os empréstimos e as devoluções de uma biblioteca.

O sistema tem uma interface feita com Java Swing e também uma API REST, que permite acessar as funcionalidades por requisições HTTP.

## O que o sistema faz

- Cadastra e consulta usuários, categorias e livros.
- Gerencia as carteiras da biblioteca e o limite de empréstimos.
- Registra empréstimos e devoluções.
- Controla a quantidade de exemplares disponíveis.
- Consulta os empréstimos e identifica os que estão atrasados.
- Bloqueia novos empréstimos para usuários com pendências.

## Tecnologias utilizadas

- Java 21
- Java Swing
- PostgreSQL e JDBC
- NetBeans com Ant
- JUnit 4 para os testes
- Servidor HTTP do próprio Java para a API REST

## Organização do projeto

O código fica em `src/sistemabiblioteca` e foi separado por responsabilidade:

| Pasta | Para que serve |
| --- | --- |
| `model` | Classes como Usuario, Livro e Emprestimo. |
| `view` | Telas do sistema. |
| `control` | Recebe as ações das telas e da API. |
| `dao` | Faz as operações no banco de dados. |
| `repository` | Define as interfaces usadas pelos controllers. |
| `factory`, `strategy`, `builder` e `decorator` | Reúnem os padrões de projeto. |
| `rest` | Recebe e responde às requisições da API. |
| `util` | Conexão com o banco e funções auxiliares. |
| `app` | Classes para iniciar o sistema e alguns testes manuais. |

Os testes com JUnit ficam na pasta `test`.

## Padrões de projeto

Os padrões foram usados em partes específicas do sistema:

- **Factory:** organiza a criação da conexão com o PostgreSQL e a montagem das políticas de empréstimo.
- **Strategy:** separa as regras que decidem se o usuário pode pegar um livro emprestado.
- **Builder:** monta o objeto Emprestimo por etapas, conferindo os campos obrigatórios.
- **Decorator:** acrescenta a validação do prazo máximo de 30 dias e o registro das recusas de empréstimo.

O projeto também usa a separação em Model, View e Controller (MVC), além de DAO para o acesso ao banco.

## Como rodar

### 1. Preparar o ambiente

Instale o JDK 21, o NetBeans e o PostgreSQL. O pgAdmin pode ser usado para criar o banco e executar o script SQL.

### 2. Criar o banco

No pgAdmin, crie um banco com o nome `biblioteca_db`. Depois, abra o Query Tool desse banco, carregue o arquivo [schema_postgres.sql](schema_postgres.sql) e execute o script.

**Atenção:** o script apaga e recria as tabelas do sistema. Use um banco separado para esse projeto. O script cria a estrutura, mas não cadastra livros ou usuários de exemplo.

### 3. Abrir o projeto e configurar o driver

No NetBeans, vá em **File > Open Project** e selecione a pasta que contém `src`, `nbproject` e `build.xml`.

O arquivo original ainda tem uma referência ao conector MySQL. Em **Propriedades do projeto > Bibliotecas**, remova essa referência e adicione o arquivo `.jar` do [driver JDBC do PostgreSQL](https://jdbc.postgresql.org/download/).

Para facilitar a organização, o `.jar` pode ficar em uma pasta `lib` dentro do projeto. Confira também se a plataforma Java selecionada é o JDK 21.

### 4. Configurar a conexão

Abra `src/sistemabiblioteca/util/Conexao.java` e ajuste os dados para o PostgreSQL do seu computador:

```java
private static final String URL =
        "jdbc:postgresql://localhost:5432/biblioteca_db";
private static final String USUARIO = "postgres";
private static final String SENHA = "SUA_SENHA_LOCAL";
```

Troque `SUA_SENHA_LOCAL` pela sua senha apenas na cópia usada para executar o projeto. Caso seu PostgreSQL use outra porta ou outro usuário, altere esses campos também. Antes de publicar mudanças, retire a senha real do arquivo.

### 5. Iniciar o sistema

Execute `src/sistemabiblioteca/app/Main.java`. Essa classe abre a tela principal.

Para experimentar o fluxo, cadastre uma categoria e um livro vinculado a ela. Depois, cadastre um usuário, crie a carteira dele e registre um empréstimo com data prevista de devolução em até 30 dias. Por último, consulte o empréstimo e faça a devolução.

Os bloqueios por atraso são atualizados quando o sistema executa as operações que consultam essa situação, como a consulta de empréstimos. O projeto não tem um agendador separado para isso.

## API REST

Para iniciar a API, execute `src/sistemabiblioteca/app/MainApi.java`. Ela usa a porta `8080` por padrão.

A rota `http://localhost:8080/api/saude` pode ser aberta no navegador para conferir se o servidor iniciou. Ela não verifica a conexão com o banco.

As demais rotas exigem o cabeçalho `X-API-Key`. A chave aparece no console ao iniciar a API. Também é possível definir as variáveis de ambiente `BIBLIOTECA_API_KEY` e `PORT` antes de iniciar o programa.

Os recursos disponíveis são `/api/usuarios`, `/api/categorias`, `/api/livros`, `/api/carteiras` e `/api/emprestimos`. Para fazer essas requisições, pode ser usado o Postman.

## Testes

Existem testes de modelos, validações, padrões de projeto, controllers e API. Eles usam repositórios em memória e não precisam de um PostgreSQL em execução.

Para rodar pelo NetBeans, adicione o **JUnit 4.13.x** e o **Hamcrest** às bibliotecas de teste. Depois, clique com o botão direito no projeto e escolha **Test**. As classes `Teste...` da pasta `app` são testes manuais separados e podem acessar o banco.

## Diagramas

- [Diagrama de classes](docs/diagrama-classes.png)
- [Realizar empréstimo](docs/sd01-realizar-emprestimo.png)
- [Devolver livro](docs/sd02-devolver-livro.png)
- [Consultar empréstimos](docs/sd03-consultar-emprestimos.png)
- [PDF com os diagramas](docs/diagramas-uml.pdf)

![Diagrama de classes do sistema](docs/diagrama-classes.png)

Os diagramas anexados mostram as classes principais e os fluxos de empréstimo. A API e as outras telas podem ser consultadas no código.
