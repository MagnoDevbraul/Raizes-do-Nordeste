package br.com.magnodev.raizesdonordeste.catalogo.infrastructure.persistence;

import jakarta.persistence.*;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

// ************************************************************
// ENTIDADE DE PERSISTÊNCIA - PRODUTO
// ************************************************************

@Entity
@Table(name = "produto", schema = "public")
public class ProdutoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Generated(event = EventType.INSERT)
    @Column(
            name = "codigo",
            nullable = false,
            insertable = false,
            updatable = false
    )
    private Integer codigo;

    @Column(name = "nome", nullable = false, length = 120)
    private String nome;

    @Column(name = "descricao", columnDefinition = "text")
    private String descricao;

    @Column(name = "imagem_url", length = 2048)
    private String imagemUrl;

    // ************************************************************
    // CONSTRUTOR EXIGIDO PELO JPA
    // ************************************************************

    protected ProdutoJpaEntity() {
    }

    // ************************************************************
    // CONSTRUTOR PARA CADASTRO DE PRODUTO
    // ************************************************************

    public ProdutoJpaEntity(
            String nome,
            String descricao,
            String imagemUrl) {

        this.nome = nome;
        this.descricao = descricao;
        this.imagemUrl = imagemUrl;
    }

    // ************************************************************
    // ATUALIZAÇÃO DOS DADOS DO PRODUTO
    // ************************************************************

    public void atualizarDados(
            String nome,
            String descricao,
            String imagemUrl) {

        this.nome = nome;
        this.descricao = descricao;
        this.imagemUrl = imagemUrl;

        // O ID e o código do produto permanecem inalterados.
    }

    // ************************************************************
    // MÉTODOS GETTERS
    // ************************************************************

    public Long getId() {
        return id;
    }

    public Integer getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }
}