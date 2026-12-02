package com.br.projeto.repository;

import com.br.projeto.model.ItemColecaoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemColecaoRepository extends JpaRepository<ItemColecaoModel, Integer> {

    List<ItemColecaoModel> findByUsuario_Id(Integer usuarioId);

    boolean existsByUsuario_IdAndBoneca_Id(Integer usuarioId, Integer bonecaId);
}
