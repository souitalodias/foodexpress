# FoodExpress — Backend API (AV2 • Desenvolvimento para Servidores II)

Delivery de comida: restaurantes, pratos, carrinho, cupons, modais de entrega e pedidos.
Baseado na arquitetura do Feira Viva (MVC + Service + Repository, JWT, Flyway, H2).

**Stack:** Java 21 · Spring Boot 4.1.1 · Maven · H2 · Flyway · Spring Security + JWT
**Pacote base:** `br.com.foodexpress` · **Porta:** 8083

## Como rodar

    ./mvnw spring-boot:run

| Recurso | URL |
|---|---|
| API | http://localhost:8083 |
| Swagger UI | http://localhost:8083/swagger-ui.html |
| H2 Console | http://localhost:8083/h2-console (`jdbc:h2:mem:foodexpress`, user `sa`, senha vazia) |

Cliente de teste: `maria@email.com` / `123456` (endereço id 1).

## Padrões GoF

| Padrão | Onde está | Problema que resolve |
|---|---|---|
| Singleton | `config/ConfiguracoesFoodExpress` | taxas da plataforma num único lugar, mesma instância para todos |
| Factory | `factory/CupomFactory` (+ `model/cupom/*`) | criar o cupom certo (percentual/fixo) a partir do código |
| Composite | `model/Categoria` + `CategoriaService.arvore()` | categorias dentro de categorias (Pizzas → Salgadas/Doces) |
| Strategy | `strategy/*` | taxa de entrega por modal (MOTO, BICICLETA, RETIRADA) |

## Rotas

| Grupo | Rotas |
|---|---|
| Auth | `POST /auth/login` |
| Catálogo (público) | `GET /pratos` · `GET /pratos/{id}` · `GET /categorias/arvore` |
| Carrinho | `GET /carrinho` · `POST /carrinho/itens` · `PUT/DELETE /carrinho/itens/{id}` · `POST/DELETE /carrinho/cupom` · `POST /carrinho/entrega?tipo=&distanciaKm=` |
| Pedidos | `POST /pedidos` · `GET /pedidos` · `GET /pedidos/{id}` · `POST /pedidos/{id}/cancelamento` |

Guia completo da apresentação, sabatina e roteiro do Insomnia: [`docs/GUIA-AV2.md`](docs/GUIA-AV2.md)
