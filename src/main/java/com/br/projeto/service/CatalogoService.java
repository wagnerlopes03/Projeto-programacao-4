package com.br.projeto.service;

import com.br.projeto.model.BonecaColecaoModel;
import com.br.projeto.repository.BonecaRepository;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;

import java.util.List;

@Service
public class CatalogoService {

    private final BonecaRepository bonecaRepository;

    public CatalogoService(BonecaRepository bonecaRepository) {
        this.bonecaRepository = bonecaRepository;
    }

    /**
     * Aplica as regras de negócio e salva a boneca.
     * Retorna a entidade salva, ou null se houver erros em "result" (inclusive nome duplicado).
     */
    public BonecaColecaoModel salvarBoneca(BonecaColecaoModel boneca, BindingResult result) {
        // O select envia "categoria.id"; um id vazio cria uma categoria sem id, que equivale a nenhuma.
        if (!result.hasFieldErrors("categoria")
                && (boneca.getCategoria() == null || boneca.getCategoria().getId() == null)) {
            result.rejectValue("categoria", "obrigatorio", "Escolha uma categoria");
        }

        if (!result.hasFieldErrors("nome")) {
            boneca.setNome(boneca.getNome().trim());
            if (nomeJaCadastrado(boneca.getNome())) {
                result.rejectValue("nome", "duplicado", "Já existe uma boneca com esse nome");
            }
        }

        if (result.hasErrors()) {
            return null;
        }
        return bonecaRepository.save(boneca);
    }

    private boolean nomeJaCadastrado(String nome) {
        BonecaColecaoModel exemplo = new BonecaColecaoModel();
        exemplo.setNome(nome);
        return bonecaRepository.exists(Example.of(exemplo));
    }

    public List<BonecaColecaoModel> listarTodas() {
        return bonecaRepository.findAll();
    }
}
