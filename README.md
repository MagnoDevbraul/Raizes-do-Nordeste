# RAÍZES DO NORDESTE

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.4-green)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-blue)
![Maven](https://img.shields.io/badge/Maven-Build-red)
![JUnit](https://img.shields.io/badge/JUnit-Testes-green)
![Status](https://img.shields.io/badge/Status-Em_desenvolvimento-yellow)

## 1. Sobre o projeto

O Raízes do Nordeste é um projeto multidisciplinar desenvolvido
no curso de Análise e Desenvolvimento de Sistemas da UNINTER,
com foco no desenvolvimento Back-end.

O projeto propõe uma solução para gerenciamento das operações
de uma rede de restaurantes especializados na culinária nordestina,
contemplando a administração central, suas unidades, os clientes
e os diferentes canais de atendimento.

## 2. Objetivos

- Centralizar o gerenciamento do catálogo de produtos.
- Controlar preços e disponibilidade por unidade.
- Gerenciar pedidos e seus respectivos estados.
- Controlar estoques e movimentações.
- Processar pagamentos por meio de um simulador.
- Implementar um programa de fidelidade.
- Garantir segurança, consistência e integridade dos dados.
- Permitir a expansão da rede sem comprometer sua manutenção.

## 3. Tecnologias

### Back-end

- Java 21
- Spring Boot 4.1.4
- Spring Data JPA
- Hibernate
- Spring Security
- Jakarta Bean Validation
- Maven

### Banco de dados

- PostgreSQL 17

### Documentação e testes

- Swagger / OpenAPI
- Spring Boot Actuator
- Postman
- JUnit 5

### Ferramentas de desenvolvimento

- IntelliJ IDEA
- pgAdmin 4
- Draw.io
- Git
- GitHub
- Trello

### Tecnologias planejadas

- JWT para autenticação e autorização
- Docker
- Docker Compose
- Angular, condicionado ao cronograma

## 4. Arquitetura do sistema

O projeto adota uma arquitetura de monólito modular,
organizada por funcionalidades e inspirada nos princípios
da arquitetura hexagonal (Ports and Adapters).

A separação de responsabilidades tem como objetivo reduzir
o acoplamento entre as regras de negócio, a infraestrutura,
a persistência e a comunicação HTTP.

Consulte a [documentação técnica do projeto](docs/README.md) para acessar a decisão de arquitetura, o caso de uso, o diagrama de sequência e o roteiro de implementação.

### Camadas

- Domain: modelos e regras de negócio.
- Application: casos de uso e portas.
- Infrastructure: adaptadores e detalhes tecnológicos.
- Web: controladores REST e objetos de transferência de dados.

## 5. Princípios de desenvolvimento

O projeto busca aplicar os princípios SOLID:

- SRP — Single Responsibility Principle.
- OCP — Open/Closed Principle.
- LSP — Liskov Substitution Principle.
- ISP — Interface Segregation Principle.
- DIP — Dependency Inversion Principle.

Também são considerados:

- Encapsulamento.
- Separação de responsabilidades.
- Baixo acoplamento.
- Alta coesão.
- Injeção de dependências por construtor.
- Validação de dados.
- Testabilidade.
- Manutenibilidade.

A aplicação desses princípios será avaliada continuamente
durante a evolução do código.

## 6. Estrutura atual do projeto

```text
src/
├── main/
│   ├── java/
│   │   └── br.com.magnodev.raizesdonordeste/
│   │       ├── catalogo/
│   │       │   ├── domain/
│   │       │   ├── application/
│   │       │   │   ├── port/
│   │       │   │   └── usecase/
│   │       │   └── infrastructure/
│   │       │       ├── persistence/
│   │       │       └── web/
│   │       │           └── dto/
│   │       ├── seguranca/
│   │       └── RaizesDoNordesteApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/
        └── br.com.magnodev.raizesdonordeste/
            └── catalogo/
                └── application/
                    └── usecase/
```

## 7. Status do desenvolvimento

### Catálogo de produtos

- [x] Listar produtos.
- [x] Buscar produto por ID.
- [x] Cadastrar produto.
- [x] Atualizar produto.
- [x] Validar os dados de entrada.
- [x] Gerar automaticamente o código do produto.
- [x] Preservar o ID e o código durante a atualização.
- [x] Implementar testes unitários.
- [x] Validar operações pelo Postman.
- [x] Validar persistência no PostgreSQL.

### Próximos módulos e etapas

- [ ] Tratamento global de exceções.
- [ ] Autenticação e autorização com JWT.
- [ ] Gerenciamento de usuários.
- [ ] Gerenciamento de unidades.
- [ ] Ofertas e preços por unidade.
- [ ] Controle de estoque.
- [ ] Gerenciamento de clientes.
- [ ] Gerenciamento de pedidos.
- [ ] Simulação de pagamentos.
- [ ] Cancelamentos e atualização de status.
- [ ] Programa de fidelidade.
- [ ] Relatórios gerenciais.
- [ ] Auditoria das operações.
- [ ] Paginação e filtros.
- [ ] Testes de integração.
- [ ] Scripts reproduzíveis do banco de dados.
- [ ] Exportação da collection Postman.
- [ ] Containerização com Docker.

## 8. Endpoints implementados

### Monitoramento

- `GET /actuator/health`
    - Verifica a saúde da aplicação.
    - Retorno esperado: HTTP 200.

### Catálogo

- `GET /api/produtos`
    - Lista os produtos cadastrados.
    - Retorno esperado: HTTP 200.

- `GET /api/produtos/{id}`
    - Consulta um produto pelo identificador.
    - Retornos esperados: HTTP 200 ou 404.

- `POST /api/produtos`
    - Cadastra um novo produto.
    - Retornos esperados: HTTP 201 ou 400.

- `PUT /api/produtos/{id}`
    - Atualiza os dados de um produto existente.
    - Retornos esperados: HTTP 200, 400 ou 404.

### Exemplo de cadastro

Método: POST

Endpoint:

```text
http://127.0.0.1:8080/api/produtos
```

Corpo da requisição:

```json
{
    "nome": "Cuscuz Nordestino",
    "descricao": "Cuscuz tradicional preparado com flocos de milho.",
    "imagemUrl": null
}
```

O ID e o código comercial são gerados automaticamente
pelo banco de dados.

## 9. Banco de dados

O projeto utiliza PostgreSQL 17, com o banco de dados:

```text
raizes_do_nordeste
```

A estrutura inicial foi modelada com 20 tabelas,
contemplando os principais domínios do sistema.

A disponibilização dos scripts de criação e dos dados
fictícios de inicialização será realizada durante
a evolução do repositório.

Atualmente, a execução depende da estrutura do banco
já criada no ambiente de desenvolvimento.

## Banco de dados

Os scripts SQL de criação da estrutura, carga inicial
e testes de integridade estão disponíveis no
diretório `database/`.

Para consultar os procedimentos de instalação,
configuração e validação, acesse a
[documentação do banco de dados](database/README.md).

## 10. Requisitos para execução

- Java 21.
- PostgreSQL 17.
- Git.
- Banco de dados configurado.
- Conexão com a internet para obtenção inicial das
  dependências pelo Maven Wrapper.

### Clonar o repositório

```bash
git clone https://github.com/MagnoDevbraul/Raizes-do-Nordeste.git
```

### Acessar o diretório

```bash
cd Raizes-do-Nordeste
```

### Configurar as variáveis de ambiente

A aplicação utiliza:

- DB_URL: endereço da conexão JDBC.
- DB_USERNAME: usuário do PostgreSQL.
- DB_PASSWORD: senha do PostgreSQL.

Valor padrão de DB_URL:

```text
jdbc:postgresql://localhost:5432/raizes_do_nordeste
```

As credenciais reais não devem ser armazenadas no
código-fonte nem publicadas no GitHub.

### Executar a aplicação no Windows

Com o banco preparado e as variáveis de ambiente
já configuradas:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

A aplicação estará disponível localmente em:

```text
http://127.0.0.1:8080
```

### Documentação da API

Endereços configurados para o Swagger e OpenAPI:

```text
http://127.0.0.1:8080/swagger-ui.html
http://127.0.0.1:8080/v3/api-docs
```

A validação completa desses recursos permanece
no cronograma de desenvolvimento.

## 11. Testes

### Testes unitários

Resultados registrados em 23/12/2026:

- ListarProdutosUseCaseTest: 2 testes.
- BuscarProdutoPorIdUseCaseTest: 2 testes.
- CadastrarProdutoUseCaseTest: 4 testes.
- AtualizarProdutoUseCaseTest: 5 testes.

```text
Tests run: 13
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

Para executar especificamente os testes unitários
do módulo Catálogo no Windows:

```powershell
.\mvnw.cmd clean "-Dtest=ListarProdutosUseCaseTest,BuscarProdutoPorIdUseCaseTest,CadastrarProdutoUseCaseTest,AtualizarProdutoUseCaseTest" test
```

### Testes HTTP realizados

- [x] Listar produtos — 200 OK.
- [x] Buscar produto existente — 200 OK.
- [x] Buscar produto inexistente — 404 Not Found.
- [x] Cadastrar produto — 201 Created.
- [x] Cadastrar produto inválido — 400 Bad Request.
- [x] Atualizar produto — 200 OK.
- [x] Atualizar produto inexistente — 404 Not Found.
- [x] Atualizar produto inválido — 400 Bad Request.

## 12. Segurança e privacidade

O projeto possui uma configuração inicial do Spring Security,
destinada ao ambiente local de desenvolvimento.

As permissões temporárias de cadastro e atualização sem
autenticação serão substituídas pela implementação de
autenticação e autorização.

Entre os controles previstos estão:

- Autenticação por JWT.
- Armazenamento seguro de senhas com hash.
- Autorização baseada em perfis.
- Isolamento das informações por unidade.
- Proteção de credenciais.
- Registro de operações sensíveis.
- Minimização da exposição de dados pessoais.

A versão atual não está preparada para uso em produção.

## 13. Containerização

A containerização está prevista para uma etapa posterior
do desenvolvimento, utilizando Docker e Docker Compose.

O objetivo será permitir a execução reproduzível da aplicação
Back-end e do banco de dados em ambientes isolados.

## 14. Versionamento

O projeto utiliza Git e GitHub para registrar sua evolução.

Repositório:

https://github.com/MagnoDevbraul/Raizes-do-Nordeste

O histórico de desenvolvimento utiliza mensagens de commit
organizadas por finalidade, seguindo convenções como:

- feat
- fix
- docs
- test
- refactor
- build
- chore

## 15. Utilização da inteligência artificial

Ferramentas de inteligência artificial são utilizadas como
apoio ao estudo, à discussão de soluções, à implementação,
à revisão de código e à organização da documentação.

Os prompts, códigos aproveitados, decisões, alterações
e evidências de validação serão registrados na documentação
acadêmica, conforme as orientações recebidas pelo acadêmico.

## 16. Autor

**Magno Walério Alves Ferreira**

- Graduando em Análise e Desenvolvimento de Sistemas.
- Área de interesse: Desenvolvimento Back-end Java.
- Instituição: Centro Universitário Internacional — UNINTER.

GitHub: https://github.com/MagnoDevbraul

---

**Raízes do Nordeste | Magno Dev**

Projeto acadêmico em desenvolvimento — 2026/2027.