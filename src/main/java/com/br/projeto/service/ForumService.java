package com.br.projeto.service;

import com.br.projeto.model.ComentarioModel;
import com.br.projeto.model.NoticiaModel;
import com.br.projeto.model.PostModel;
import com.br.projeto.model.UsuarioModel;
import com.br.projeto.repository.ComentarioRepository;
import com.br.projeto.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class ForumService {

    public enum Resultado {
        SUCESSO,
        NAO_ENCONTRADO,
        NAO_AUTORIZADO,
        DUPLICADO
    }

    private final PostRepository postRepository;
    private final ComentarioRepository comentarioRepository;

    public ForumService(PostRepository postRepository, ComentarioRepository comentarioRepository) {
        this.postRepository = postRepository;
        this.comentarioRepository = comentarioRepository;
    }

    public List<PostModel> listarTodos() {
        return postRepository.findAll();
    }

    public Optional<PostModel> buscarPorId(Integer id) {
        return postRepository.findById(id);
    }

    public List<ComentarioModel> listarComentarios(Integer postId) {
        return comentarioRepository.findByPost_IdOrderByDataComentarioAscIdAsc(postId);
    }

    @Transactional
    public Resultado responder(Integer postId, ComentarioModel comentario, UsuarioModel usuarioLogado) {
        Optional<PostModel> post = postRepository.findById(postId);
        if (post.isEmpty()) {
            return Resultado.NAO_ENCONTRADO;
        }
        if (usuarioLogado == null) {
            return Resultado.NAO_AUTORIZADO;
        }

        // Autor, post e id são definidos aqui, nunca pelo formulário.
        comentario.setId(null);
        comentario.setMensagem(comentario.getMensagem().trim());
        comentario.setPost(post.get());
        comentario.setUsuario(usuarioLogado);
        comentarioRepository.save(comentario);
        return Resultado.SUCESSO;
    }

    public List<PostModel> listarPorUsuario(Integer usuarioId) {
        return postRepository.findByUsuario_IdOrderByIdDesc(usuarioId);
    }

    public boolean salvarTopico(PostModel post) {
        boolean duplicado = postRepository.existsByUsuario_IdAndTopicoIgnoreCaseAndCategoria_Id(
                post.getUsuario().getId(),
                post.getTopico().trim(),
                post.getCategoria().getId()
        );

        if (duplicado) {
            return false;
        }

        postRepository.save(post);
        return true;
    }

    /** Regra de negócio: só o autor do tópico pode editá-lo ou excluí-lo. */
    public boolean ehAutor(PostModel post, UsuarioModel usuario) {
        return post != null
                && usuario != null
                && post.getUsuario() != null
                && Objects.equals(post.getUsuario().getId(), usuario.getId());
    }

    @Transactional
    public Resultado editarTopico(Integer id, PostModel dados, UsuarioModel usuarioLogado) {
        Optional<PostModel> encontrado = postRepository.findById(id);
        if (encontrado.isEmpty()) {
            return Resultado.NAO_ENCONTRADO;
        }

        PostModel existente = encontrado.get();
        if (!ehAutor(existente, usuarioLogado)) {
            return Resultado.NAO_AUTORIZADO;
        }

        boolean duplicado = postRepository.existsByUsuario_IdAndTopicoIgnoreCaseAndCategoria_IdAndIdNot(
                existente.getUsuario().getId(),
                dados.getTopico().trim(),
                dados.getCategoria().getId(),
                existente.getId()
        );
        if (duplicado) {
            return Resultado.DUPLICADO;
        }

        // Copia apenas os campos editáveis; o autor (usuario) e a data do post são preservados.
        existente.setTopico(dados.getTopico());
        existente.setDescricao(dados.getDescricao());
        existente.setCategoria(dados.getCategoria());
        postRepository.save(existente);
        return Resultado.SUCESSO;
    }

    @Transactional
    public Resultado excluirTopico(Integer id, UsuarioModel usuarioLogado) {
        Optional<PostModel> encontrado = postRepository.findById(id);
        if (encontrado.isEmpty()) {
            return Resultado.NAO_ENCONTRADO;
        }

        if (!ehAutor(encontrado.get(), usuarioLogado)) {
            return Resultado.NAO_AUTORIZADO;
        }

        postRepository.delete(encontrado.get());
        return Resultado.SUCESSO;
    }

    public List<PostModel> buscarUltimasPosts() {
        return postRepository.findTop3ByOrderByIdDesc();
    }
}
