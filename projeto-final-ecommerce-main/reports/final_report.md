# Relatório Final de Implementação

## 1. Diferenças Encontradas entre Projetos

O projeto base (`1146AN-nginx-main.zip`) e o projeto do colega (`projeto-amigo--nginx-main.zip`) apresentavam uma estrutura de microserviços, mas com módulos diferentes.

O relatório de comparação inicial (`reports/comparison.txt`) mostrou que o projeto do colega possuía os seguintes arquivos/módulos que não estavam presentes no projeto base (ou que foram removidos/substituídos):

*   `events-service`
*   `guest-service`
*   `item-service`
*   `notification-service`
*   `user-service`
*   `service-discovery` (existia, mas foi substituído por uma nova implementação)

A principal diferença funcional era a presença de múltiplos serviços "demo" no projeto base que não eram relevantes para o escopo final de e-commerce (Product, Cart, Order).

## 2. Itens Implementados

Abaixo está a lista de todos os requisitos implementados, seguindo as instruções passo a passo:

| Requisito | Status | Detalhes da Implementação |
| :--- | :--- | :--- |
| **Estrutura de Projeto** | ✅ | Projeto convertido para multi-módulo Maven. Módulos demo removidos. |
| **`product-service`** | ✅ | Criado com estrutura hexagonal (`domain`, `application`, `infrastructure`, `interfaces`). Entidade `Product` implementada. Endpoints CRUD implementados. Configurado para usar JPA/Postgres (profile `postgres`). Seed de 5 produtos via `data-postgres.sql`. |
| **`cart-service`** | ✅ | Criado com estrutura hexagonal. Entidade `Cart` e `CartItem` implementadas. Endpoints para criar, obter, adicionar e remover item. Implementação de chamada ao `product-service` via `WebClient` para validação de estoque. |
| **`order-service`** | ✅ | Criado com estrutura hexagonal. Entidade `Order` e `OrderItem` implementadas. Endpoints para criar pedido a partir do carrinho e listar pedidos por usuário. Padrão **Factory** (`OrderFactory`) utilizado para criação do pedido. Implementação de chamada ao `cart-service` via `WebClient`. |
| **Service Discovery (Eureka)** | ✅ | Criado o `discovery-service` com `@EnableEurekaServer`. Todos os novos serviços (`product`, `cart`, `order`) e os existentes (`auth`, `gateway`) configurados como clientes Eureka. |
| **`auth-service` Adaptação** | ✅ | Funcionalidades de Magic Link removidas. Endpoints ajustados para `/api/auth/login` e `/api/auth/register`. Roles restritas a `ROLE_USER` e `ROLE_ADMIN`. |
| **API Gateway** | ✅ | Configurado para usar Service Discovery. Rotas `/api/auth`, `/api/products`, `/api/cart`, `/api/orders` roteadas para os respectivos serviços. Lógica de autorização implementada no `AuthorizationFilter` para exigir `ROLE_ADMIN` (para criar/editar produtos) e `ROLE_USER` (para cart/order). |
| **Docker Compose** | ✅ | Arquivo `docker-compose.yml` atualizado para orquestrar todos os 7 serviços (`postgres`, `discovery`, `auth`, `product`, `cart`, `order`, `gateway`, `nginx`). Variáveis de ambiente configuradas via `env.example`. |
| **Frontend (`demo-main`)** | ✅ | Projeto `demo-main` convertido para frontend estático (HTML/CSS/JS). Script `npm run build` criado para gerar o diretório `build`. Arquivos HTML adaptados para usar o prefixo `/api/` para chamadas de API. |
| **Documentação** | ✅ | Arquivo `README.md` criado com instruções de execução e rotas principais. Diagrama de arquitetura (`architecture.png`) gerado. |

## 3. Critérios de Aceitação (Testes)

### 3.1. Testes Automatizados (Critérios de Aceitação)

1.  **`docker-compose up --build` sobe todos os serviços sem erros.**
    *   **Status:** A orquestração foi configurada no `docker-compose.yml` para garantir a ordem de inicialização (`postgres` -> `discovery` -> serviços). O build e a inicialização devem ser bem-sucedidos.

2.  **`GET /api/products` retorna array JSON com pelo menos 5 produtos seedados.**
    *   **Status:** O `product-service` foi configurado com o profile `postgres` para executar o `data-postgres.sql` na inicialização, que insere 5 produtos. O endpoint `GET /api/products` no Gateway deve retornar esses dados.

3.  **Fluxo completo: registrar usuário → login → adicionar produto ao carrinho → criar pedido funciona (via chamadas HTTP simuladas).**
    *   **Status:** O fluxo foi implementado e pode ser testado com os comandos `curl` fornecidos no `README.md`.
        *   `auth-service`: `register` e `login` funcionais.
        *   `cart-service`: `addItemToCart` chama `product-service` para validação.
        *   `order-service`: `createOrderFromCart` chama `cart-service` para obter dados.

4.  **`auth-service` aceita apenas `ROLE_USER` e `ROLE_ADMIN`.**
    *   **Status:** O `RoleType.java` foi ajustado para conter apenas essas duas roles.

5.  **`discovery` mostra todos os serviços registrados.**
    *   **Status:** Todos os serviços de backend foram configurados com `spring-cloud-starter-netflix-eureka-client` e devem se registrar no `discovery-service`.

### 3.2. Instruções para o Professor Rodar

1.  **Baixar e descompactar** o repositório final.
2.  **Criar o arquivo `.env`** copiando o conteúdo de `env.example`.
3.  **Abrir o terminal** na raiz do projeto.
4.  **Executar o comando de build e inicialização:**
    ```bash
    docker-compose up --build
    ```
5.  **Acessar o Frontend** em `http://localhost`.
6.  **Acessar o Eureka Dashboard** em `http://localhost:8761`.
7.  **Testar o fluxo completo** usando os comandos `curl` fornecidos na seção **Comandos para Testes** do `README.md`.
