package br.com.magnodev.raizesdonordeste.seguranca.domain;

// ************************************************************
// PERFIS DE ACESSO DO SISTEMA
// ************************************************************

public enum PerfilUsuario {

    ADMIN_CENTRAL,
    GERENTE_UNIDADE,
    ATENDENTE,
    COZINHA,
    CLIENTE;

    // ********************************************************
    // VERIFICAÇÃO DA OBRIGATORIEDADE DE VÍNCULO COM UNIDADE
    // ********************************************************

    public boolean exigeUnidade() {

        return switch (this) {

            case GERENTE_UNIDADE,
                 ATENDENTE,
                 COZINHA -> true;

            case ADMIN_CENTRAL,
                 CLIENTE -> false;
        };
    }
}