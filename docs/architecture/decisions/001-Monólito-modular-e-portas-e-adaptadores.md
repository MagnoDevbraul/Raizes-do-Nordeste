# 001 — Monólito modular com portas e adaptadores

Contexto
O back-end do Raízes do Nordeste usa Java 21, Spring Boot e PostgreSQL. O sistema reúne funcionalidades como catálogo e segurança numa única aplicação.
Decisão
Organizar o código em pacotes por funcionalidade. Dentro de cada módulo, separar as regras de negócio, os casos de uso e os detalhes de infraestrutura. Quando um caso de uso precisar acessar o banco ou um serviço externo, ele pode depender de uma porta, implementada por um adaptador na infraestrutura.
Exemplo no projeto
No catálogo, ListarProdutosUseCase depende de ProdutoRepositoryPort. O ProdutoPersistenceAdapter implementa essa porta e consulta o PostgreSQL usando ProdutoJpaRepository. Assim, podemos testar o caso de uso com uma implementação de teste da porta.
