-- ************************************************************
-- RAÍZES DO NORDESTE
-- CONTROLE DE DUPLICIDADE DO CATÁLOGO DE PRODUTOS
-- Data: 26/12/2026
-- ************************************************************

-- Impede o cadastro e a atualização de produtos duplicados,
-- desconsiderando maiúsculas, minúsculas e espaços nas
-- extremidades do nome.

CREATE UNIQUE INDEX produto_nome_unique
    ON public.produto (LOWER(TRIM(nome)));