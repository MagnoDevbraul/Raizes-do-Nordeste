-- ************************************************************
-- PROJETO: RAÍZES DO NORDESTE
-- ARQUIVO: 001_testes_integridade.sql
-- OBJETIVO: VALIDAR A INTEGRIDADE DO BANCO DE DADOS
-- SGBD: POSTGRESQL 17
-- ************************************************************

SET client_encoding TO 'UTF8';

BEGIN;

-- ************************************************************
-- PROTEÇÃO DO BANCO DE DADOS ORIGINAL
-- ************************************************************

DO $$
BEGIN

    IF current_database() <> 'raizes_do_nordeste_validacao_utf8' THEN
        RAISE EXCEPTION
            'Este script deve ser executado no banco de validação UTF8.';
END IF;

END;
$$;

-- ************************************************************
-- TI-SQL-01 - VALIDAÇÃO DA ESTRUTURA DO BANCO
-- ************************************************************

DO $$
DECLARE
total_tabelas INTEGER;
BEGIN

SELECT COUNT(*)
INTO total_tabelas
FROM information_schema.tables
WHERE table_schema = 'public'
  AND table_type = 'BASE TABLE';

IF total_tabelas <> 20 THEN
        RAISE EXCEPTION
            'TI-SQL-01 FALHOU: esperado 20 tabelas, encontrado %.',
            total_tabelas;
END IF;

    RAISE NOTICE 'TI-SQL-01 APROVADO: 20 tabelas encontradas.';

END;
$$;

-- ************************************************************
-- TI-SQL-02 - VALIDAÇÃO DOS DADOS INICIAIS
-- ************************************************************

DO $$
BEGIN

    IF (SELECT COUNT(*) FROM public.produto) <> 6 THEN
        RAISE EXCEPTION
            'TI-SQL-02 FALHOU: quantidade incorreta de produtos.';
END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM public.unidade
        WHERE prefixo = 'REC'
          AND nome = 'Recife - Matriz'
    ) THEN
        RAISE EXCEPTION
            'TI-SQL-02 FALHOU: unidade matriz não encontrada.';
END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM public.produto
        WHERE codigo = 102
          AND nome = 'Baião de Dois'
    ) THEN
        RAISE EXCEPTION
            'TI-SQL-02 FALHOU: produto ou codificação incorreta.';
END IF;

    RAISE NOTICE 'TI-SQL-02 APROVADO: dados iniciais válidos.';

END;
$$;

-- ************************************************************
-- TI-SQL-03 - REJEIÇÃO DE PRODUTO COM NOME DUPLICADO
-- ************************************************************

DO $$
DECLARE
restricao TEXT;
BEGIN

BEGIN

INSERT INTO public.produto (
    id,
    codigo,
    nome,
    descricao
)
    OVERRIDING SYSTEM VALUE
VALUES (
           900000,
           900000,
           'Cuscuz Nordestino',
           'Teste de duplicidade.'
       );

RAISE EXCEPTION
            'TI-SQL-03 FALHOU: produto duplicado foi aceito.';

EXCEPTION
        WHEN unique_violation THEN

            GET STACKED DIAGNOSTICS
                restricao = CONSTRAINT_NAME;

            IF restricao IS DISTINCT FROM 'produto_nome_unique' THEN
                RAISE;
END IF;

            RAISE NOTICE
                'TI-SQL-03 APROVADO: nome duplicado rejeitado.';

END;

END;
$$;

-- ************************************************************
-- TI-SQL-04 - DUPLICIDADE COM MAIÚSCULAS E ESPAÇOS
-- ************************************************************

DO $$
DECLARE
restricao TEXT;
BEGIN

BEGIN

INSERT INTO public.produto (
    id,
    codigo,
    nome,
    descricao
)
    OVERRIDING SYSTEM VALUE
VALUES (
           900000,
           900000,
           '   CUSCUZ NORDESTINO   ',
           'Teste de normalização do nome.'
       );

RAISE EXCEPTION
            'TI-SQL-04 FALHOU: nome duplicado foi aceito.';

EXCEPTION
        WHEN unique_violation THEN

            GET STACKED DIAGNOSTICS
                restricao = CONSTRAINT_NAME;

            IF restricao IS DISTINCT FROM 'produto_nome_unique' THEN
                RAISE;
END IF;

            RAISE NOTICE
                'TI-SQL-04 APROVADO: duplicidade normalizada rejeitada.';

END;

END;
$$;

-- ************************************************************
-- TI-SQL-05 - REJEIÇÃO DE CÓDIGO DUPLICADO
-- ************************************************************

DO $$
DECLARE
restricao TEXT;
BEGIN

BEGIN

INSERT INTO public.produto (
    id,
    codigo,
    nome,
    descricao
)
    OVERRIDING SYSTEM VALUE
VALUES (
           900000,
           100,
           'Produto temporário de teste',
           'Teste de código duplicado.'
       );

RAISE EXCEPTION
            'TI-SQL-05 FALHOU: código duplicado foi aceito.';

EXCEPTION
        WHEN unique_violation THEN

            GET STACKED DIAGNOSTICS
                restricao = CONSTRAINT_NAME;

            IF restricao IS DISTINCT FROM 'produto_codigo_key' THEN
                RAISE;
END IF;

            RAISE NOTICE
                'TI-SQL-05 APROVADO: código duplicado rejeitado.';

END;

END;
$$;

-- ************************************************************
-- TI-SQL-06 - REJEIÇÃO DE DUPLICIDADE NA ATUALIZAÇÃO
-- ************************************************************

DO $$
DECLARE
restricao TEXT;
BEGIN

BEGIN

UPDATE public.produto
SET nome = 'Cuscuz Nordestino'
WHERE codigo = 105;

RAISE EXCEPTION
            'TI-SQL-06 FALHOU: atualização duplicada foi aceita.';

EXCEPTION
        WHEN unique_violation THEN

            GET STACKED DIAGNOSTICS
                restricao = CONSTRAINT_NAME;

            IF restricao IS DISTINCT FROM 'produto_nome_unique' THEN
                RAISE;
END IF;

            RAISE NOTICE
                'TI-SQL-06 APROVADO: atualização duplicada rejeitada.';

END;

END;
$$;

-- ************************************************************
-- TI-SQL-07 - ATUALIZAÇÃO VÁLIDA MANTENDO O PRÓPRIO NOME
-- ************************************************************

DO $$
BEGIN

UPDATE public.produto
SET nome = 'Buchada de Bode',
    descricao = 'Descrição temporária para teste.'
WHERE codigo = 105;

IF NOT FOUND THEN
        RAISE EXCEPTION
            'TI-SQL-07 FALHOU: produto não encontrado.';
END IF;

    RAISE NOTICE
        'TI-SQL-07 APROVADO: atualização válida permitida.';

END;
$$;

-- ************************************************************
-- REVERSÃO DAS ALTERAÇÕES REALIZADAS NOS TESTES
-- ************************************************************

ROLLBACK;

-- ************************************************************
-- FIM DO SCRIPT
-- ************************************************************