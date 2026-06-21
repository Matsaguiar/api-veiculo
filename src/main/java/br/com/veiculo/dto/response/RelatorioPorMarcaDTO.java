package br.com.veiculo.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Quantidade de veículos agrupados por marca")
public record RelatorioPorMarcaDTO(
        String marca,
        Long quantidade
) {}
