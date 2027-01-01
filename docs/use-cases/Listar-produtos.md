# Caso de uso — Listar produtos

Objetivo: consultar os produtos cadastrados no catálogo.
Ator: consumidor da API.
Endpoint: GET /api/produtos.

Fluxo principal
1. O ProdutoController recebe a requisição e chama ListarProdutosUseCase.
2. O caso de uso solicita os produtos por meio de ProdutoRepositoryPort.
3. O ProdutoPersistenceAdapter consulta o PostgreSQL e retorna os produtos em ordem crescente de código.
4. O controller converte os produtos em ProdutoResponse e devolve uma lista JSON com HTTP 200 OK.
   Catálogo vazio
   A API retorna HTTP 200 OK com a lista vazia []. Esse cenário foi conferido manualmente no Postman.
   