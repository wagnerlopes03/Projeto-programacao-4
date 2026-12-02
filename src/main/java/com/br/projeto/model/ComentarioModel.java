package com.br.projeto.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "comentario")
public class ComentarioModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "A resposta não pode ficar vazia")
    @Size(max = 255, message = "A resposta deve ter no máximo 255 caracteres")
    @Column(nullable = false)
    private String mensagem;

    @Column(name = "data_comentario", insertable = false, updatable = false)
    private LocalDateTime dataComentario;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private UsuarioModel usuario;

    @ManyToOne
    @JoinColumn(name = "id_post")
    private PostModel post;

    public ComentarioModel() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }

    public LocalDateTime getDataComentario() { return dataComentario; }
    public void setDataComentario(LocalDateTime dataComentario) { this.dataComentario = dataComentario; }

    public UsuarioModel getUsuario() { return usuario; }
    public void setUsuario(UsuarioModel usuario) { this.usuario = usuario; }

    public PostModel getPost() { return post; }
    public void setPost(PostModel post) { this.post = post; }
}
