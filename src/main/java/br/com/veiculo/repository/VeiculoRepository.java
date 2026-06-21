package br.com.veiculo.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import br.com.veiculo.entity.Veiculo;

public interface VeiculoRepository extends JpaRepository<Veiculo, UUID>, JpaSpecificationExecutor<Veiculo> {

    boolean existsByPlacaIgnoreCase(String placa);

    boolean existsByPlacaIgnoreCaseAndIdNot(String placa, UUID id);

    @Query("""
            SELECT v.marca, COUNT(v)
            FROM Veiculo v
            GROUP BY v.marca
            ORDER BY v.marca
            """)
    List<Object[]> countAtivosPorMarca();
    
    List<Veiculo> findAllByOrderByMarcaAscAnoAsc();
}
