package com.example.demo.repositories;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import com.example.demo.domain.entities.Projeto;
import com.example.demo.domain.constants.Status;

import java.util.List;

@Repository
public interface ProjetoRepository extends JpaRepository<Projeto, Long>, JpaSpecificationExecutor<Projeto> {

    @Query("""
        SELECT
            p.status AS status,
            AVG(
                CASE
                    WHEN p.dataTerminoRealizado IS NOT NULL THEN
                        function('datediff', p.dataTerminoRealizado, p.dataPrevisaoTermino)
                    ELSE
                        function('datediff', CURRENT_DATE, p.dataPrevisaoTermino)
                END
            ) AS mediaDiasAtraso
        FROM Projeto p
        GROUP BY p.status
        """)
    List<MediaDiasAtrasoProjection> findMediaDiasAtrasoPorStatus();

    @Query("""
           SELECT p.status as status, COUNT(p) as quantidade
            FROM Projeto p
            GROUP BY p.status
           """)
    List<QuantidadeProjetosPorStatusProjection> findQuantidadeProjetosPorStatus();

    @Query("""
           SELECT s.id as secretariaId, s.nome as secretariaNome, COUNT(DISTINCT p.id) as quantidade
           FROM Projeto p 
           JOIN p.responsaveis r 
           JOIN r.secretaria s 
           GROUP BY s.id, s.nome 
           ORDER BY quantidade DESC
           """)
    List<ProjetosPorSecretariaProjection> findProjetosPorSecretaria();

    @Query("SELECT COUNT(p) FROM Projeto p WHERE p.status = :status")
    Long countByStatus(Status status);

    @Query("SELECT AVG(p.percentualTempoRestante) FROM Projeto p")
    Double findProgressoMedio();

    interface MediaDiasAtrasoProjection {
        Status getStatus();
        Double getMediaDiasAtraso();
    }

    interface QuantidadeProjetosPorStatusProjection {
        Status getStatus();
        Long getQuantidade();
    }

    interface ProjetosPorSecretariaProjection {
        Long getSecretariaId();
        String getSecretariaNome();
        Long getQuantidade();
    }
}
