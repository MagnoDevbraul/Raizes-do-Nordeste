# Diagrama de sequência — Listar produtos

Este diagrama mostra o caminho da requisição `GET /api/produtos`
e como a resposta volta ao consumidor da API.

```mermaid
sequenceDiagram
    participant Cliente as Consumidor da API
    participant Controller as ProdutoController
    participant Caso as ListarProdutosUseCase
    participant Adaptador as ProdutoPersistenceAdapter
    participant Banco as PostgreSQL

    Cliente->>Controller: GET /api/produtos
    Controller->>Caso: executar()
    Caso->>Adaptador: listarTodos() via ProdutoRepositoryPort
    Adaptador->>Banco: Consultar produtos em ordem de código
    Banco-->>Adaptador: Registros encontrados
    Adaptador-->>Caso: Lista de produtos
    Caso-->>Controller: Lista de produtos
    Controller-->>Cliente: HTTP 200 com lista JSON
```

Veja também o [caso de uso Listar produtos](../use-cases/Listar-produtos.md).