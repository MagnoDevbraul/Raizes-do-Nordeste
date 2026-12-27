-- ************************************************************
-- TI12 - TESTE DE INTEGRIDADE DO E-MAIL NORMALIZADO
-- ************************************************************

BEGIN;

DO $$
DECLARE
email_teste TEXT :=
        'teste-' || gen_random_uuid()::TEXT || '@example.invalid';

    indice_violado TEXT;

BEGIN

    -- ********************************************************
    -- TI12.1 - CADASTRO COM E-MAIL INÉDITO
    -- ********************************************************

INSERT INTO public.usuario (
    nome,
    email,
    senha_hash,
    perfil,
    unidade_id,
    ativo
)
VALUES (
           'Usuario de Teste',
           email_teste,
           'HASH_FICTICIO_TESTE_SQL',
           'ADMIN_CENTRAL',
           NULL,
           TRUE
       );

RAISE NOTICE 'TI12.1 - APROVADO: e-mail inédito aceito.';

    -- ********************************************************
    -- TI12.2 - DUPLICIDADE COM LETRAS MAIÚSCULAS
    -- ********************************************************

BEGIN

INSERT INTO public.usuario (
    nome,
    email,
    senha_hash,
    perfil,
    unidade_id,
    ativo
)
VALUES (
           'Usuario de Teste',
           UPPER(email_teste),
           'HASH_FICTICIO_TESTE_SQL',
           'ADMIN_CENTRAL',
           NULL,
           TRUE
       );

RAISE EXCEPTION
            'TI12.2 - REPROVADO: duplicidade aceita.';

EXCEPTION
        WHEN unique_violation THEN

            GET STACKED DIAGNOSTICS
                indice_violado = CONSTRAINT_NAME;

            IF indice_violado IS DISTINCT FROM
                'idx_usuario_email_normalizado' THEN
                RAISE;
END IF;

            RAISE NOTICE
                'TI12.2 - APROVADO: duplicidade com maiúsculas rejeitada.';

END;

    -- ********************************************************
    -- TI12.3 - DUPLICIDADE COM ESPAÇOS
    -- ********************************************************

BEGIN

INSERT INTO public.usuario (
    nome,
    email,
    senha_hash,
    perfil,
    unidade_id,
    ativo
)
VALUES (
           'Usuario de Teste',
           '  ' || email_teste || '  ',
           'HASH_FICTICIO_TESTE_SQL',
           'ADMIN_CENTRAL',
           NULL,
           TRUE
       );

RAISE EXCEPTION
            'TI12.3 - REPROVADO: duplicidade aceita.';

EXCEPTION
        WHEN unique_violation THEN

            GET STACKED DIAGNOSTICS
                indice_violado = CONSTRAINT_NAME;

            IF indice_violado IS DISTINCT FROM
                'idx_usuario_email_normalizado' THEN
                RAISE;
END IF;

            RAISE NOTICE
                'TI12.3 - APROVADO: duplicidade com espaços rejeitada.';

END;

    RAISE NOTICE 'TI12 - TODOS OS CENÁRIOS APROVADOS.';

END;
$$;

-- ************************************************************
-- DESFAZ AS INSERÇÕES REALIZADAS DURANTE OS TESTES
-- ************************************************************

ROLLBACK;