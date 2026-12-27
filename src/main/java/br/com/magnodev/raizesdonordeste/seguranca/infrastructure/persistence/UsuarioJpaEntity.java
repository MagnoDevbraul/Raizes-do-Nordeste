package br.com.magnodev.raizesdonordeste.seguranca.infrastructure.persistence;

import br.com.magnodev.raizesdonordeste.seguranca.domain.PerfilUsuario;

import jakarta.persistence.*;

// ************************************************************
// ENTIDADE JPA - USUÁRIO
// ************************************************************

@Entity
@Table(name = "usuario", schema = "public")
public class UsuarioJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PerfilUsuario perfil;

    @Column(name = "unidade_id")
    private Long unidadeId;

    @Column(nullable = false)
    private boolean ativo;

    // ********************************************************
    // CONSTRUTOR EXIGIDO PELO JPA
    // ********************************************************

    protected UsuarioJpaEntity() {
    }

    // ********************************************************
    // CONSTRUTOR PARA CADASTRO DE USUÁRIO
    // ********************************************************

    public UsuarioJpaEntity(
            String nome,
            String email,
            String senhaHash,
            PerfilUsuario perfil,
            Long unidadeId,
            boolean ativo) {

        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
        this.unidadeId = unidadeId;
        this.ativo = ativo;
    }

    // ********************************************************
    // MÉTODOS DE ACESSO
    // ********************************************************

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public Long getUnidadeId() {
        return unidadeId;
    }

    public boolean isAtivo() {
        return ativo;
    }
}