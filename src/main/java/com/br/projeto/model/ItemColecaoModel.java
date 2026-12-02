package com.br.projeto.model;

import jakarta.persistence.*;

@Entity
@Table(name = "item_colecao")
public class ItemColecaoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private UsuarioModel usuario;

    @ManyToOne
    @JoinColumn(name = "id_boneca")
    private BonecaColecaoModel boneca;

    public ItemColecaoModel() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public UsuarioModel getUsuario() { return usuario; }
    public void setUsuario(UsuarioModel usuario) { this.usuario = usuario; }

    public BonecaColecaoModel getBoneca() { return boneca; }
    public void setBoneca(BonecaColecaoModel boneca) { this.boneca = boneca; }
}
