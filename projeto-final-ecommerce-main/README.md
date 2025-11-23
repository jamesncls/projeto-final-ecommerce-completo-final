# Projeto E-commerce - Concept (Microservices)

**Equipe:** Maria Eduarda, Nathan Simões e Nycollas James

## Arquitetura

O projeto segue uma arquitetura de microserviços baseada em Spring Cloud, utilizando o padrão **Arquitetura Hexagonal** para os serviços de domínio (Product, Cart, Order).

Componentes principais:
- **`discovery-service`**: Servidor Eureka para Service Discovery.
- **`auth-service`**: Serviço de autenticação e autorização (adaptado).
- **`product-service`**: Serviço de catálogo de produtos (novo).
- **`cart-service`**: Serviço de carrinho de compras (novo).
- **`order-service`**: Serviço de pedidos (novo).
- **`gateway-service`**: API Gateway (Spring Cloud Gateway) para roteamento e segurança.
- **`nginx`**: Proxy reverso para servir o frontend estático e rotear chamadas de API para o Gateway.
- **`postgres`**: Banco de dados relacional para persistência dos dados.

## Como Rodar Localmente

1.  **Configuração Inicial:**
    Crie um arquivo `.env` na raiz do projeto, copiando o conteúdo de `env.example` e ajustando as variáveis se necessário.

    ```bash
    cp env.example .env
    # Edite o .env se precisar alterar senhas ou segredos
    ```

2.  **Build e Execução:**
    Utilize o Docker Compose para construir as imagens e orquestrar todos os serviços.

    ```bash
    # Construir e subir todos os serviços
    docker-compose up --build
    ```

    O frontend estará acessível em `http://localhost:80` e o Eureka Dashboard em `http://localhost:8761`.

## Rotas Principais

Todas as rotas de API são acessadas através do `gateway-service` no prefixo `/api/`.

| Serviço | Rota | Descrição | Requer Autenticação |
| :--- | :--- | :--- | :--- |
| **Auth** | `POST /api/auth/register` | Registrar novo usuário. | Não |
| **Auth** | `POST /api/auth/login` | Realizar login e obter JWT. | Não |
| **Product** | `GET /api/products` | Listar todos os produtos. | Não |
| **Product** | `GET /api/products/{id}` | Obter detalhes de um produto. | Não |
| **Product** | `POST /api/products` | Criar novo produto. | **ROLE_ADMIN** |
| **Cart** | `POST /api/carts?userId={id}` | Criar um novo carrinho. | **ROLE_USER** |
| **Cart** | `PUT /api/carts/{id}/items` | Adicionar item ao carrinho. | **ROLE_USER** |
| **Order** | `POST /api/orders?cartId={id}` | Criar pedido a partir do carrinho. | **ROLE_USER** |
| **Order** | `GET /api/orders/user/{userId}` | Listar pedidos do usuário. | **ROLE_USER** |

## Comandos para Testes

Para testar o fluxo completo, você pode usar ferramentas como `curl` ou Postman.

1.  **Registrar Usuário:**
    ```bash
    curl -X POST http://localhost:8080/api/auth/register -H "Content-Type: application/json" -d '{"name": "Test User", "email": "user@test.com", "password": "password123"}'
    ```

2.  **Login e Obter Token:**
    ```bash
    TOKEN=$(curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"email": "user@test.com", "password": "password123"}' | jq -r '.accessToken')
    echo $TOKEN
    ```

3.  **Listar Produtos (Público):**
    ```bash
    curl http://localhost:8080/api/products
    ```

4.  **Criar Carrinho (Requer Autenticação):**
    *Assumindo que o ID do usuário é retornado no login/registro.*
    ```bash
    USER_ID="<ID_DO_USUARIO>" # Substitua pelo ID real
    CART_ID=$(curl -X POST "http://localhost:8080/api/carts?userId=$USER_ID" -H "Authorization: Bearer $TOKEN" | jq -r '.id')
    echo $CART_ID
    ```

5.  **Adicionar Item ao Carrinho (Requer Autenticação):**
    *Assumindo que o ID de um produto é `PRODUCT_ID`.*
    ```bash
    PRODUCT_ID="<ID_DO_PRODUTO>" # Substitua pelo ID real de um produto
    curl -X PUT "http://localhost:8080/api/carts/$CART_ID/items" -H "Content-Type: application/json" -H "Authorization: Bearer $TOKEN" -d '{
        "productId": "$PRODUCT_ID",
        "selectedSize": "M",
        "selectedColor": "Branco",
        "quantity": 1
    }'
    ```

6.  **Criar Pedido (Requer Autenticação):**
    ```bash
    curl -X POST "http://localhost:8080/api/orders?cartId=$CART_ID" -H "Authorization: Bearer $TOKEN"
    ```

## Diagrama de Arquitetura

(O arquivo `architecture.png` será gerado na próxima etapa)
