package br.com.veiculo.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representação de um veículo")
public record VeiculoResponseDTO(
        UUID id,
        String placa,
        String marca,
        String modelo,
        Integer ano,
        String cor,
        @Schema(description = "Preço armazenado em dolar (USD)")
        BigDecimal precoUsd,
        @Schema(description = "Preço equivalente em real (BRL) com base na cotação atual")
        BigDecimal precoBrl,
        @Schema(description = "Cotação USD/BRL utilizada na conversão")
        BigDecimal cotacaoUsdBrl,
        Boolean ativo,
        LocalDateTime dataInclusao,
        LocalDateTime dataAlteracao
) {}
