package br.com.veiculo.dto;

import java.util.List;

import br.com.veiculo.entity.Veiculo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class VeiculosJasperDTO {

    private List<Veiculo> veiculosList;
    private List<MarcaPorQtdDTO> qtdPorMarca;
    
}