package com.br.projeto.repository;

import com.br.projeto.model.ComentarioModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComentarioRepository extends JpaRepository<ComentarioModel, Integer> {
    List<ComentarioModel> findByPost_IdOrderByDataComentarioAscIdAsc(Integer postId);
}
