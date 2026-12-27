-- ************************************************************
-- GARANTIA DE UNICIDADE DO E-MAIL NORMALIZADO
-- ************************************************************

CREATE UNIQUE INDEX IF NOT EXISTS idx_usuario_email_normalizado
    ON public.usuario (LOWER(BTRIM(email)));