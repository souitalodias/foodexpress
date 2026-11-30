# Guia AV2 — FoodExpress (Seminário GoF + Mini-Projeto)

## 1. O que o professor está pedindo (tradução)

- Nota única da equipe: **50% seminário + 50% mini-projeto**.
- **Seminário:** 12 min de apresentação + 4 min de sabatina. Explicar **Singleton, Factory, Composite e Strategy** *aplicados no projeto de vocês*.
- **Mini-projeto:** app que sobe com `./mvnw spring-boot:run`, mostra os 4 padrões no código, tem um fluxo completo funcionando e usa banco + MVC.
- **FoodExpress** é uma das 10 sugestões (Opção B). Pela tabela do enunciado: Singleton = taxas da plataforma; Factory = cupons; Composite = categorias/tipos de prato; Strategy = taxa de entrega por distância/modal. Foi exatamente isso que foi implementado.
- Prazos/regras: avisar o professor **qual app vão defender até a aula anterior**; entregar **slides + link do repositório até o início da aula**; todos precisam saber responder sobre **qualquer** padrão (sabatina individual).
- Integridade: o código deve ser **da equipe**. Leiam tudo, entendam, e mexam (nomes, regras, seeds). Confirmem com o professor se há restrição sobre ferramentas de apoio.

## 2. Os 4 padrões em linguagem humana

| Padrão | Em uma frase | Exemplo no FoodExpress | Sem o padrão |
|---|---|---|---|
| **Singleton** | Só existe UMA instância de uma classe e todos usam ela | `ConfiguracoesFoodExpress` (taxa base, taxa por km, frete grátis acima de R$ 120) | `new Config()` espalhado, valores copiados em vários lugares que podem divergir |
| **Factory** | Uma classe especializada decide qual objeto criar | `CupomFactory.criar("FOOD10")` devolve `CupomPercentual`; `"BEMVINDO"` devolve `CupomFixo` | `if/else` de cupom repetido no `CarrinhoService` e no `PedidoService` |
| **Composite** | Trata item simples e grupo de itens do mesmo jeito (árvore) | `Categoria` tem `subcategorias`; `GET /categorias/arvore` monta Lanches → Hambúrgueres etc. | Tabela "categoria" e "subcategoria" separadas, com limite fixo de níveis |
| **Strategy** | Vários algoritmos intercambiáveis atrás de uma interface | `StrategyFrete` com `MOTO`, `BICICLETA`, `RETIRADA`; `CalculadoraFrete` escolhe pelo nome | `if (modal.equals("MOTO")) ... else if ...` gigante dentro do Service |

Dicas de fala: comecem pelo **problema** ("tínhamos a taxa de entrega com if/else..."), depois a solução, depois o código.

## 3. Onde está cada padrão no código

| Padrão | Arquivos |
|---|---|
| Singleton | `config/ConfiguracoesFoodExpress.java` (usado por `FreteMotoStrategy` e `FreteBicicletaStrategy`) |
| Factory | `factory/CupomFactory.java`, `model/cupom/Cupom.java`, `CupomFixo.java`, `CupomPercentual.java`; usado em `CarrinhoService` e `PedidoService` |
| Composite | `model/Categoria.java` (`subcategorias`, `ehFolha()`), `service/CategoriaService.java` (método recursivo `montar`), `dto/CategoriaArvoreDTO.java` |
| Strategy | `strategy/StrategyFrete.java` (interface), `FreteMotoStrategy`, `FreteBicicletaStrategy`, `FreteRetiradaStrategy`, `CalculadoraFrete` (contexto) |

Detalhes úteis para a sabatina:
- **Singleton aqui é o do Spring**: `@Component` já cria 1 instância por container. A alternativa "clássica" (construtor privado + `getInstance()`) é pior para testes. A classe é **imutável** (só `final` + getters), então é segura entre threads.
- **Factory aqui é Simple Factory** (um `switch`), não Factory Method nem Abstract Factory.
- **Composite aqui é a variante uniforme**: a própria entidade é folha e composta (`ehFolha()`). A árvore é montada com 1 SELECT + recursão em memória (evita N+1).
- **Strategy**: o Spring injeta `Map<String, StrategyFrete>` (chave = nome do bean). Modal novo = classe nova com `@Component("NOME")`, sem tocar em `CalculadoraFrete` (princípio aberto/fechado).

## 4. Roteiro de slides (12 min)

| # | Slide | Tempo | Conteúdo |
|---|---|---|---|
| 1 | Capa + contexto | 1 min | FoodExpress, equipe, arquitetura MVC (Controller → Service → Repository → H2) |
| 2 | Singleton | 1,5 min | Problema → `ConfiguracoesFoodExpress` → onde fica → alternativa pior |
| 3 | Factory | 1,5 min | Problema → `CupomFactory` + trecho do `switch` → onde fica → alternativa pior |
| 4 | Composite | 1,5 min | Problema → `Categoria`/`arvore()` + JSON da árvore → onde fica → alternativa pior |
| 5 | Strategy | 2 min | Problema → interface + 3 implementações + `CalculadoraFrete` → onde fica → alternativa pior |
| 6 | Como os padrões se conectam | 1 min | Cupom (Factory) + modal (Strategy) + taxas (Singleton) alimentam o mesmo `total` do pedido |
| 7 | Demonstração ao vivo | 2,5 min | Insomnia (seção 5) |
| 8 | Fechamento | 1 min | Lições aprendidas e próximos passos |

Lições aprendidas (reais, aproveitem): no projeto-base o `PedidoService` **ignorava o cupom no total do pedido** (o carrinho mostrava desconto, o pedido não); aqui o pedido reconstrói o cupom pela Factory e aplica o desconto (`total = subtotal + frete - desconto`). Também corrigimos `PratoService.buscar` que lançava `RuntimeException` (500) em vez de 404.
Próximos passos: entidade `Restaurante`, tabela `cupons` com validade/uso único, cálculo de distância real via CEP.

## 5. Roteiro do Insomnia (demonstração)

**Preparação:** subir o app (`./mvnw spring-boot:run`), importar `foodexpress-insomnia.json` (Application → Import), selecionar o ambiente **Base Environment** (`base_url = http://localhost:8083`).

**Token:** rode `1. Login` → copie o valor de `token` da resposta → Manage Environments → cole em `token`. As rotas autenticadas usam `Bearer {{ _.token }}`.

Ordem sugerida (cada request já está numerada na coleção):

| Pasta | Request | Resultado esperado | Padrão que prova |
|---|---|---|---|
| Auth | 1. Login | 200 + `token` | — |
| Auth | 2. Carrinho sem token | 401 | segurança JWT |
| Composite | 3. Árvore de categorias | árvore com `subcategorias` aninhadas e `folha` true/false | **Composite** |
| Composite | 4. Listar pratos | 6 pratos | — |
| Factory | 5. Add 2x Margherita | subtotal 84.00 | — |
| Factory | 6. Add 1x X-Burger | subtotal 112.90 | — |
| Factory | 7. Cupom FOOD10 | `desconto` 11.29 (percentual; subtotal 112.90) | **Factory** → `CupomPercentual` |
| Factory | 8. Cupom BEMVINDO | `desconto` 10.00 (fixo) | **Factory** → `CupomFixo` |
| Factory | 9. Cupom inválido | 404 `Cupom inválido` | Factory (default) |
| Strategy | 10. Modal MOTO 3.5 km | `frete` 12.00 (5 + 2×3,5) | **Strategy** MOTO |
| Strategy | 11. Modal BICICLETA 3 km | `frete` 5.00 | Strategy BICICLETA |
| Strategy | 12. BICICLETA 8 km | 409 "só até 5 km" | regra dentro da estratégia |
| Strategy | 13. Modal RETIRADA | `frete` 0.00 | Strategy RETIRADA |
| Strategy | 14. Modal DRONE | 404 modal inválido | contexto não conhece o modal |
| Strategy | 15. Voltar para MOTO 3.5 km | `frete` 12.00 (a RETIRADA ficou salva no carrinho) | Strategy |
| Pedido | 16. Finalizar pedido | 201, `FE-0001`, CRIADO, subtotal 112.90 + frete 12.00 − desconto 10.00 (BEMVINDO, o último cupom aplicado) = **total 114.90** | Factory + Strategy juntas |
| Pedido | 17. Histórico | lista com o pedido | — |
| Pedido | 18. Detalhar pedido 1 | itens com snapshot de preço | — |
| Pedido | 19. Cancelar pedido 1 | 200 CANCELADO (estoque devolvido) | R4 |
| Pedido | 20. Cancelar de novo | 409 | R4 |

**Singleton no Insomnia:** não existe request que "mostre" um Singleton; a prova é no **console do IntelliJ** (linha `ConfiguracoesFoodExpress criada: identityHashCode=...` aparece **uma única vez** ao subir) e no teste `ConfiguracoesSingletonTest` (`isSameAs`). Mostrem o log e depois mudem de modal no Insomnia: as taxas vêm sempre da mesma instância.

**Dica de demo:** antes de gravar o vídeo de backup (até 2 min), rode a sequência inteira uma vez. O H2 é em memória: reiniciar o app zera tudo (estoque, pedidos, carrinho).

## 6. Sabatina — perguntas prováveis

- *Por que Singleton do Spring e não `getInstance()`?* Spring já garante 1 instância e injeta por construtor; fica testável e sem estado global escondido.
- *Quando o Singleton vira problema?* Se tiver estado mutável (concorrência) ou for acessado de forma estática (difícil de testar).
- *Por que Factory e não `new CupomPercentual(...)` direto?* Quem usa só conhece o código; trocar/adicionar cupom não mexe em Service.
- *Qual a diferença entre Factory e Strategy?* Factory decide **qual objeto criar**; Strategy decide **qual algoritmo executar** em tempo de uso.
- *Por que montar a árvore em memória?* 1 único SELECT; fazer 1 query por nível seria N+1.
- *Como adicionar o modal DRONE?* Criar `FreteDroneStrategy` com `@Component("DRONE")`. Nenhuma outra classe muda.
- *Onde o frete é recalculado?* No carrinho (preview) e no `finalizar` do pedido, sempre via `CalculadoraFrete`.
- *Por que o preço do item do pedido é snapshot?* Para alterações futuras de preço não mudarem pedidos antigos.
- *Qual a alternativa sem Strategy?* `if/else` por modal no Service: cresce a cada modal e quebra o aberto/fechado.

## 7. Checklist final

- [ ] Informar ao professor que a aplicação é o FoodExpress (até a aula anterior)
- [ ] App sobe limpo com `./mvnw spring-boot:run`
- [ ] Sequência do Insomnia rodada de ponta a ponta
- [ ] Slides com trechos de código reais dos 4 padrões
- [ ] Todos ensaiaram e sabem explicar qualquer padrão (sorteio mental!)
- [ ] Vídeo de backup (opcional, até 2 min)
- [ ] Slides + link do repositório enviados antes do início da aula
