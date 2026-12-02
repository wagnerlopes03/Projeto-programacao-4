package com.br.projeto.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "bonecas")
public class BonecaColecaoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Informe o nome da boneca")
    @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres")
    private String nome;

    @NotBlank(message = "Informe a descrição")
    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    private String descricao;

    @NotNull(message = "Escolha uma categoria")
    @ManyToOne
    @JoinColumn(name = "id_categoria")
    private CategoriaModel categoria;

    private Integer ano;

    @Size(max = 1000, message = "O link da foto deve ter no máximo 1000 caracteres")
    @Column(name = "link_foto")
    private String linkFoto;

    public BonecaColecaoModel() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public CategoriaModel getCategoria() { return categoria; }
    public void setCategoria(CategoriaModel categoria) { this.categoria = categoria; }

    public Integer getAno() { return ano; }
    public void setAno(Integer ano) { this.ano = ano; }

    public String getLinkFoto() { return linkFoto; }
    public void setLinkFoto(String linkFoto) { this.linkFoto = linkFoto; }
}