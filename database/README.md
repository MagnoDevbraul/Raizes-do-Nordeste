# Raízes do Nordeste — Banco de Dados

## 1. Objetivo

Este diretório contém os scripts SQL responsáveis pela
reprodução da estrutura, carga inicial e validação da
integridade do banco de dados do projeto Raízes do Nordeste.

Seu objetivo é garantir a reprodutibilidade, portabilidade,
integridade e rastreabilidade da estrutura do banco de dados.

## 2. Tecnologias

- PostgreSQL 17.10
- SQL
- PL/pgSQL
- pgAdmin 4
- PostgreSQL Command Line Tools (psql e createdb)

## 3. Organização dos arquivos

```text
database/
├── ajustes/
│   └── 001_produto_nome_unique.sql
├── testes/
│   └── 001_testes_integridade.sql
├── 001_estrutura.sql
├── 002_dados_iniciais.sql
└── README.md
```

### 3.1 Estrutura do banco

Arquivo: `001_estrutura.sql`

Contém a estrutura exportada do PostgreSQL, incluindo:

- 20 tabelas;
- Chaves primárias;
- Chaves estrangeiras;
- Restrições de integridade;
- Restrições de unicidade;
- Índices;
- Sequências;
- Função de geração de código de cliente.

O arquivo não contém registros de clientes, usuários,
senhas, credenciais ou dados operacionais.

### 3.2 Dados iniciais

Arquivo: `002_dados_iniciais.sql`

Responsável pela inserção dos dados iniciais necessários
à demonstração do catálogo:

- Unidade Recife - Matriz (REC);
- Cuscuz Nordestino;
- Tapioca;
- Baião de Dois;
- Carne de Sol;
- Bolo de Rolo;
- Buchada de Bode.

Os produtos recebem códigos gerados pelo banco de dados,
iniciando em 100 em uma instalação nova.

Os dados possuem finalidade demonstrativa e acadêmica.

### 3.3 Ajustes estruturais

Arquivo: `ajustes/001_produto_nome_unique.sql`

Registra a criação do índice único responsável por impedir
o cadastro de produtos com nomes duplicados, desconsiderando
diferenças entre letras maiúsculas e minúsculas e espaços
no início e no final do nome.

Este ajuste já está incorporado ao arquivo
`001_estrutura.sql`.

Portanto, não deve ser executado novamente em uma
instalação realizada a partir da estrutura atual.

O arquivo é mantido para fins de histórico e rastreabilidade.

### 3.4 Testes de integridade

Arquivo: `testes/001_testes_integridade.sql`

Contém testes automatizados executados diretamente
no PostgreSQL para validar:

- TI-SQL-01: estrutura das 20 tabelas;
- TI-SQL-02: dados iniciais e caracteres acentuados;
- TI-SQL-03: rejeição de nomes duplicados;
- TI-SQL-04: rejeição de duplicidade normalizada;
- TI-SQL-05: rejeição de códigos duplicados;
- TI-SQL-06: rejeição de atualização com nome duplicado;
- TI-SQL-07: atualização mantendo o próprio nome.

Os testes são executados dentro de uma transação
encerrada com ROLLBACK, preservando os dados existentes.

## 4. Pré-requisitos

- PostgreSQL instalado e em execução;
- Ferramentas psql e createdb disponíveis;
- Cliente PostgreSQL 17.10 ou versão compatível
  com o formato do script exportado;
- Usuário com permissões suficientes;
- Codificação UTF-8.

O pgAdmin 4 pode ser utilizado para consultar
e verificar os resultados.

## 5. Configuração da codificação

Todos os scripts SQL devem ser armazenados em UTF-8.

No Windows, execute no PowerShell:

```powershell
chcp 65001

[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$env:PGCLIENTENCODING = "UTF8"
```

Essa configuração evita incompatibilidades na leitura
dos scripts e na apresentação dos caracteres acentuados.

## 6. Reprodução do banco de dados

Os comandos devem ser executados a partir da raiz
do projeto.

Os exemplos consideram PostgreSQL instalado localmente,
na porta 5432, com o usuário postgres.

A senha será solicitada durante a execução.

### 6.1 Criação do banco de validação

```powershell
& "C:\Program Files\PostgreSQL\17\bin\createdb.exe" `
    --host=localhost `
    --port=5432 `
    --username=postgres `
    --password `
    --template=template0 `
    --encoding=UTF8 `
    raizes_do_nordeste_validacao_utf8
```

### 6.2 Importação da estrutura

```powershell
& "C:\Program Files\PostgreSQL\17\bin\psql.exe" `
    --host=localhost `
    --port=5432 `
    --username=postgres `
    --password `
    --dbname=raizes_do_nordeste_validacao_utf8 `
    --no-psqlrc `
    --set=ON_ERROR_STOP=1 `
    --single-transaction `
    --file="database\001_estrutura.sql"
```

### 6.3 Inserção dos dados iniciais

```powershell
& "C:\Program Files\PostgreSQL\17\bin\psql.exe" `
    --host=localhost `
    --port=5432 `
    --username=postgres `
    --password `
    --dbname=raizes_do_nordeste_validacao_utf8 `
    --no-psqlrc `
    --set=ON_ERROR_STOP=1 `
    --file="database\002_dados_iniciais.sql"
```

A carga inicial deve ser executada uma única vez
em um banco recém-criado.

### 6.4 Execução dos testes de integridade

```powershell
& "C:\Program Files\PostgreSQL\17\bin\psql.exe" `
    --host=localhost `
    --port=5432 `
    --username=postgres `
    --password `
    --dbname=raizes_do_nordeste_validacao_utf8 `
    --no-psqlrc `
    --set=ON_ERROR_STOP=1 `
    --file="database\testes\001_testes_integridade.sql"
```

O script possui uma proteção que restringe sua execução
ao banco `raizes_do_nordeste_validacao_utf8`.

## 7. Consultas de verificação

### 7.1 Quantidade de tabelas

```sql
SELECT COUNT(*) AS total_tabelas
FROM information_schema.tables
WHERE table_schema = 'public'
  AND table_type = 'BASE TABLE';
```

Resultado esperado: 20 tabelas.

### 7.2 Produtos cadastrados

```sql
SELECT *
FROM public.produto
ORDER BY codigo;
```

Resultado esperado: 6 produtos, com códigos de 100 a 105,
em um banco recém-criado.

### 7.3 Unidades cadastradas

```sql
SELECT *
FROM public.unidade
ORDER BY id;
```

Resultado esperado: unidade Recife - Matriz,
com prefixo REC.

### 7.4 Verificação de nomes duplicados

```sql
SELECT
    LOWER(TRIM(nome)) AS nome_normalizado,
    COUNT(*) AS quantidade
FROM public.produto
GROUP BY LOWER(TRIM(nome))
HAVING COUNT(*) > 1;
```

Resultado esperado: nenhum registro.

### 7.5 Verificação da codificação

```sql
SHOW server_encoding;

SHOW client_encoding;
```

Resultado esperado: UTF8.

## 8. Segurança e boas práticas

- Não versionar senhas ou credenciais reais.
- Não publicar backups contendo dados pessoais.
- Utilizar variáveis de ambiente na aplicação.
- Executar testes em banco de dados independente.
- Realizar backups antes de alterações estruturais.
- Não executar ajustes já incorporados à estrutura.
- Não executar novamente a carga inicial em banco populado.
- Não utilizar o usuário administrativo postgres como
  usuário da aplicação em ambiente de produção.

A criação de usuários, permissões e credenciais específicas
da aplicação deve ser configurada separadamente.

## 9. Resultado da validação

A validação foi realizada em 26/12/2026, utilizando
PostgreSQL 17, em banco independente.

Resultados obtidos:

- Reprodução das 20 tabelas: aprovada;
- Inserção dos seis produtos: aprovada;
- Correção da codificação UTF-8: aprovada;
- Testes de integridade SQL: 7 de 7 aprovados;
- Falhas nos testes SQL: 0;
- Reversão das alterações com ROLLBACK: aprovada.

Os resultados demonstram a reprodução da estrutura
e a validação das regras de integridade contempladas
pelos testes implementados.

Esses testes não representam cobertura integral de todas
as regras de negócio, concorrência ou segurança do sistema.

## 10. Projeto acadêmico

Raízes do Nordeste

Curso: Análise e Desenvolvimento de Sistemas

Instituição: Centro Universitário Internacional — UNINTER

Desenvolvedor: Magno Walério Alves Ferreira