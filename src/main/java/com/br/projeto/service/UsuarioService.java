package com.br.projeto.service;

import com.br.projeto.model.UsuarioModel;
import com.br.projeto.repository.BonecaRepository;
import com.br.projeto.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BonecaRepository bonecaRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, BonecaRepository bonecaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.bonecaRepository = bonecaRepository;
    }

    public boolean emailJaCadastrado(String email) {
        return email != null && usuarioRepository.existsByEmail(email.trim());
    }

    public boolean emailEmUsoPorOutroUsuario(String email, Integer idUsuario) {
        return email != null && usuarioRepository.existsByEmailAndIdNot(email.trim(), idUsuario);
    }

    public Optional<UsuarioModel> buscarPorId(Integer id) {
        return usuarioRepository.findById(id);
    }

    public UsuarioModel salvarUsuario(UsuarioModel usuario) {
        if (usuario.getBonecaFavorita() != null && usuario.getBonecaFavorita().getId() == null) {
            usuario.setBonecaFavorita(null);
        }
        return usuarioRepository.save(usuario);
    }

    /**
     * Atualiza apenas nome, e-mail e boneca favorita do usuário logado.
     * O objeto "formulario" é descartável: o usuário é carregado do banco e só esses campos são copiados,
     * então a senha (e o id) nunca vêm do formulário.
     * Retorna a entidade salva, ou null se houver erros em "result" (inclusive e-mail de outro usuário).
     */
    @Transactional
    public UsuarioModel atualizarPerfil(Integer idLogado, UsuarioModel formulario, BindingResult result) {
        if (!result.hasFieldErrors("email") && emailEmUsoPorOutroUsuario(formulario.getEmail(), idLogado)) {
            result.rejectValue("email", "duplicado", "Este e-mail já está em uso");
        }
        if (result.hasErrors()) {
            return null;
        }

        UsuarioModel usuario = usuarioRepository.findById(idLogado)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        Integer idBoneca = formulario.getBonecaFavorita() != null ? formulario.getBonecaFavorita().getId() : null;

        usuario.setNome(formulario.getNome().trim());
        usuario.setEmail(formulario.getEmail().trim());
        usuario.setBonecaFavorita(idBoneca == null ? null : bonecaRepository.findById(idBoneca).orElse(null));

        return usuarioRepository.save(usuario);
    }

    /** Posts, comentários e itens da coleção são removidos pelo ON DELETE CASCADE do banco. */
    @Transactional
    public void excluirUsuario(Integer idUsuario) {
        usuarioRepository.deleteById(idUsuario);
    }

    public Optional<UsuarioModel> autenticar(String email, String senha) {
        return usuarioRepository.findByEmailAndSenha(email, senha);
    }
}
