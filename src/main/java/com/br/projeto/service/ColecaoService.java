package com.br.projeto.service;

import com.br.projeto.model.BonecaColecaoModel;
import com.br.projeto.model.ItemColecaoModel;
import com.br.projeto.model.UsuarioModel;
import com.br.projeto.repository.BonecaRepository;
import com.br.projeto.repository.ItemColecaoRepository;
import com.br.projeto.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ColecaoService {

    private final ItemColecaoRepository itemColecaoRepository;
    private final BonecaRepository bonecaRepository;
    private final UsuarioRepository usuarioRepository;

    public ColecaoService(ItemColecaoRepository itemColecaoRepository,
                          BonecaRepository bonecaRepository,
                          UsuarioRepository usuarioRepository) {
        this.itemColecaoRepository = itemColecaoRepository;
        this.bonecaRepository = bonecaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<ItemColecaoModel> listarPorUsuario(Integer usuarioId) {
        return itemColecaoRepository.findByUsuario_Id(usuarioId);
    }

    /**
     * Adiciona uma boneca do catálogo à coleção do usuário.
     * Lança IllegalArgumentException com a mensagem para exibir na tela quando a regra de negócio impede.
     */
    @Transactional
    public void adicionar(Integer usuarioId, Integer bonecaId) {
        if (bonecaId == null) {
            throw new IllegalArgumentException("Escolha uma boneca");
        }

        BonecaColecaoModel boneca = bonecaRepository.findById(bonecaId)
                .orElseThrow(() -> new IllegalArgumentException("Escolha uma boneca"));

        UsuarioModel usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        if (itemColecaoRepository.existsByUsuario_IdAndBoneca_Id(usuarioId, bonecaId)) {
            throw new IllegalArgumentException("Esta boneca já está na sua coleção");
        }

        ItemColecaoModel item = new ItemColecaoModel();
        item.setUsuario(usuario);
        item.setBoneca(boneca);
        itemColecaoRepository.save(item);
    }
}
