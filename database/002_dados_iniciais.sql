-- ************************************************************
-- RAÍZES DO NORDESTE
-- SCRIPT DE DADOS INICIAIS (SEED)
-- Data: 26/12/2026
-- ************************************************************

-- ************************************************************
-- CONFIGURAÇÃO DA CODIFICAÇÃO DE CARACTERES
-- ************************************************************

SET client_encoding TO 'UTF8';

BEGIN;

-- ************************************************************
-- CADASTRO DA UNIDADE MATRIZ
-- ************************************************************

INSERT INTO public.unidade (nome, prefixo)
VALUES ('Recife - Matriz', 'REC');

-- ************************************************************
-- CADASTRO INICIAL DOS PRODUTOS
-- ************************************************************

INSERT INTO public.produto (
    nome,
    descricao,
    imagem_url
)
VALUES
    (
        'Cuscuz Nordestino',
        'Cuscuz tradicional preparado com flocos de milho.',
        NULL
    ),
    (
        'Tapioca',
        'Tapioca tradicional preparada com goma de mandioca.',
        NULL
    ),
    (
        'Baião de Dois',
        'Prato típico nordestino preparado com arroz e feijão.',
        NULL
    ),
    (
        'Carne de Sol',
        'Carne bovina preparada ao estilo tradicional nordestino.',
        NULL
    ),
    (
        'Bolo de Rolo',
        'Bolo tradicional pernambucano com recheio de goiabada.',
        NULL
    ),
    (
        'Buchada de Bode',
        'Prato tradicional nordestino preparado com temperos especiais.',
        NULL
    );

-- ************************************************************
-- CONFIRMAÇÃO DA TRANSAÇÃO
-- ************************************************************

COMMIT;