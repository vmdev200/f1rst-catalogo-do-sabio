# O Catálogo do Sábio

## Como Executar
1. Tenha **Docker** e **Docker Compose** instalados.
2. Rode:
   ```bash
   docker compose up --build
   ```
3. Serviços disponíveis:
    - API: `http://localhost:8080`
      - `GET /books`
      - `GET /books/{id}`
      - `GET /books/genre/{genre}`
      - `GET /books/author/{author}`
    - Postgres: `localhost:5432`
    - Redis: `localhost:6379`
    - RedisInsight: `http://localhost:5540`

## I. Arquitetura de Solução e Arquitetura Técnica

### Arquitetura de Solução
A aplicação segue os princípios da Clean Architecture, promovendo separação de responsabilidades, baixo acoplamento e alta testabilidade. As camadas foram estruturadas da seguinte forma:

- **Domain**: Contém as entidades de negócio (`Book`) e exceções (`ResourceNotFoundException`). É o núcleo da aplicação, independente de frameworks externos.
- **Application**: Contém os casos de uso (Commands) como `FetchAllBooksCommand`, `FetchBookByIdCommand`, etc. Essa camada orquestra a lógica de negócio sem depender da infraestrutura.
- **Infrastructure**: Implementa os gateways e repositórios, como `PostgresBookRepository` (persistência no PostgreSQL) e `OpenLibraryRestGateway` (integração com API pública Open Library).
- **Resource (Interface Adapters)**: Implementa os controllers REST (`BookResource`), expondo os endpoints para os clientes da API.
- **Config**: Define configurações como cache (Redis), carregamento inicial de dados (`BookDataLoader`) e reprodutibilidade com Docker.

### Tecnologias Utilizadas
- **Linguagem**: Java 21
- **Framework**: Spring Boot
- **Banco de Dados**: PostgreSQL
- **Cache**: Redis
- **Cliente HTTP**: WebClient (integração com Open Library API)
- **Testes**: JUnit 5 + Mockito
- **Infraestrutura**: Docker e Docker Compose (para Postgres, Redis, RedisInsight e aplicação)

### Decisões de Design
- Uso da Clean Architecture para desacoplar regras de negócio da infraestrutura.
- Implementação de Commands em vez de serviços genéricos, garantindo clareza na responsabilidade de cada caso de uso. Além disso, podem carregar possíveis lógicas implementadas futuramente.
- Estratégia de cache com Redis configurada com diferentes políticas de expiração por tipo de dado (livro por id, autor, gênero ou todos).
- Uso de seed automático de dados via Open Library API, garantindo um catálogo inicial.
- Containerização via Docker para reprodutibilidade do ambiente.

---

## II. Explicação sobre o Case Desenvolvido (Plano de Implementação)

### Estrutura da API REST

- `GET /books` → Retorna todos os livros (com cache em `books:all`).
- `GET /books/{id}` → Retorna livro específico pelo ID (cache em `books:id`).
- `GET /books/genre/{genre}` → Retorna livros de um gênero (cache em `books:genre`).
- `GET /books/author/{author}` → Retorna livros de um autor (cache em `books:author`).

### Lógica de Negócio
- Ao ser iniciada, a aplicação realiza um seed de dados a partir da Open Library, com garantia de que não sejam duplicados.
- As requisições ao banco são feitas via **Commands**. Cada Command encapsula um caso de uso, garantindo isolamento de responsabilidades.
- A busca por dados aplica cache (Redis) para reduzir consultas repetitivas ao banco e melhorar performance.
- Caso o livro não seja encontrado pelo ID, a aplicação lança a exceção `ResourceNotFoundException`, retornando HTTP 404.

### Estrutura de Dados
- A entidade **Book** possui atributos:
    - `id` (Long, chave primária)
    - `title` (String)
    - `author` (String)
    - `genre` (String)

- A persistência é feita no PostgreSQL com Spring Data JPA.
- O carregamento inicial (`BookDataLoader`) popula o banco buscando livros na API Open Library a partir de uma lista de gêneros.

### Testes
Foram implementados testes unitários cobrindo:
- Controllers (BookResource) → verificando status HTTP e retorno dos dados.
- Commands → validando a lógica de cada caso de uso (ex.: `FetchAllBooksCommandTest`).

---

## III. Melhorias e Considerações Finais

### Possíveis Melhorias
- **Paginação e DTOs**: adicionar suporte a paginação em `GET /books` para grandes catálogos e DTOs para separar o modelo de domínio da representação exposta na API.
- **Funcionalidade de "Visualizados Recentemente"**: via Redis ou armazenamento por sessão de usuário.
- **Testes de mutação**: adição de testes de mutação com PIT para garantir cobertura das implementações.
- **Documentação da API**: inclusão de Swagger para facilitar uso.

### Desafios Encontrados
- A integração com a API Open Library no carregamento de dados iniciais. Um mesmo livro pode estar em mais de um gênero, portanto foi necessário garantir que não fosse adicionado mais de uma vez.
- Estruturação da aplicação em camadas respeitando a Clean Architecture, mantendo clareza entre domain, application e infrastructure.
